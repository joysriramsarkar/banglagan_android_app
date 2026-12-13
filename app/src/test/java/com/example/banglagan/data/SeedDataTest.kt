package com.example.banglagan.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

/** Minimal in-memory SongDao that only tracks what seeding touches. */
private class TrackingSongDao(
    initial: List<Song> = emptyList()
) : SongDao {
    val stored: MutableList<Song> = initial.toMutableList()
    var insertAllCalls = 0

    override fun getAllSongs(): Flow<List<Song>> = flowOf(stored.toList())
    override fun getSongById(songId: Int): Flow<Song?> =
        flowOf(stored.firstOrNull { it.id == songId })
    override suspend fun getSyncedSongs(): List<Song> = stored.filter { it.externalId != null }
    override suspend fun getSyncedSongRefs(): List<SyncedSongRef> = emptyList()
    override suspend fun getSongByIdOnce(songId: Int): Song? =
        stored.firstOrNull { it.id == songId }
    override suspend fun updateSongs(songs: List<Song>) {}
    override suspend fun insertSong(song: Song) { stored += song }
    override suspend fun insertAllSongs(songs: List<Song>) {
        insertAllCalls++
        stored += songs
    }
    override suspend fun updateSong(song: Song) {}
    override suspend fun deleteSong(song: Song) { stored -= song }
    override fun searchSongs(query: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getFavoriteSongs(): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByArtist(artistName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByLyricist(lyricistName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByComposer(composerName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByGenre(genreName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByEra(eraName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongCount(): Flow<Int> = flowOf(stored.size)
    override fun getArtistCount(): Flow<Int> = flowOf(0)
    override fun getLyricistCount(): Flow<Int> = flowOf(0)
    override fun getComposerCount(): Flow<Int> = flowOf(0)
    override fun getAllArtists(): Flow<List<String>> = flowOf(emptyList())
    override fun getAllLyricists(): Flow<List<String>> = flowOf(emptyList())
    override fun getAllComposers(): Flow<List<String>> = flowOf(emptyList())
    override fun getAllGenres(): Flow<List<String>> = flowOf(emptyList())
    override fun getAllEras(): Flow<List<String>> = flowOf(emptyList())
    override fun getEraCount(): Flow<Int> = flowOf(0)
    override fun getGenreCount(): Flow<Int> = flowOf(0)
    override fun getTopArtists(): Flow<List<String>> = flowOf(emptyList())
}

class SeedDataTest {

    @Test
    fun `empty database gets seeded exactly once`() = runBlocking {
        val dao = TrackingSongDao()
        ensureSeedData(dao)
        assertEquals(SeedSongs.songs.size, dao.stored.size)
        assertEquals(1, dao.insertAllCalls)

        // Second run (app restart) must be a no-op.
        ensureSeedData(dao)
        assertEquals(SeedSongs.songs.size, dao.stored.size)
        assertEquals(1, dao.insertAllCalls)
    }

    @Test
    fun `non-empty database is left untouched`() = runBlocking {
        val existing = Song(id = 1, title = "আগের গান")
        val dao = TrackingSongDao(initial = listOf(existing))
        ensureSeedData(dao)
        assertEquals(listOf(existing), dao.stored)
        assertEquals(0, dao.insertAllCalls)
    }
}
