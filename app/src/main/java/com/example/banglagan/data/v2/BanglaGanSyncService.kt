package com.example.banglagan.data.v2

import com.example.banglagan.data.Song
import com.example.banglagan.data.SongDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Service to synchronize Gandatabase V2 canonical data into local Room database
 */
class BanglaGanSyncService(private val songDao: SongDao) {

    /**
     * Converts a V2 WorkDto into a Room Song entity for local caching
     */
    fun mapWorkToSong(work: WorkDto): Song {
        return Song(
            id = 0,
            title = work.title_bn,
            artistName = work.composer_name ?: work.lyricist_name ?: "বিভিন্ন শিল্পী",
            albumName = null,
            lyricist = work.lyricist_name,
            composer = work.composer_name,
            era = if (work.year != null && work.year < 1947) "ঐতিহাসিক/স্বর্ণযুগ" else "আধুনিক",
            genre = work.genre.firstOrNull() ?: "বাংলা গান",
            releaseYear = work.year,
            lyrics = work.lyrics_preview,
            isFavorite = false,
            audioUrl = null,
            videoUrl = null,
            notes = "Gandatabase V2 ID: ${work.id}"
        )
    }

    /**
     * Bulk inserts migrated V2 works into Room
     */
    suspend fun syncWorks(works: List<WorkDto>) = withContext(Dispatchers.IO) {
        val songEntities = works.map { mapWorkToSong(it) }
        songDao.insertAllSongs(songEntities)
    }
}
