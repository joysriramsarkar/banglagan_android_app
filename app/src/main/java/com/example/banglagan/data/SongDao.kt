package com.example.banglagan.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    // সব গান পাওয়ার জন্য (গানের নাম অনুযায়ী সাজানো)
    @Query("SELECT * FROM songs ORDER BY song_title ASC")
    fun getAllSongs(): Flow<List<Song>>

    // একটি নির্দিষ্ট গান তার আইডি দিয়ে পাওয়ার জন্য
    @Query("SELECT * FROM songs WHERE id = :songId")
    fun getSongById(songId: Int): Flow<Song?>

    // সার্ভার থেকে সিঙ্ক করা গানগুলো (external_id আছে) — পুনঃসিঙ্কে মেলানোর জন্য
    @Query("SELECT * FROM songs WHERE external_id IS NOT NULL")
    suspend fun getSyncedSongs(): List<Song>

    // সিঙ্কের জন্য হালকা projection: পুরো লিরিক্স টেক্সট লোড না করে মেলানো যায়
    @Query(
        "SELECT id AS id, external_id AS externalId, is_favorite AS isFavorite, " +
            "artist_name AS artistName, audio_url AS audioUrl, video_url AS videoUrl, " +
            "LENGTH(COALESCE(lyrics, '')) AS lyricsLength, notes AS notes " +
            "FROM songs WHERE external_id IS NOT NULL"
    )
    suspend fun getSyncedSongRefs(): List<SyncedSongRef>

    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getSongByIdOnce(songId: Int): Song?

    // Batch update (একটি transaction-এ সব row) — sync-এ per-row loop এর বদলে
    @Update
    suspend fun updateSongs(songs: List<Song>)

    // একটি নতুন গান যোগ করার জন্য
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: Song)

    // একাধিক গান একসাথে যোগ করার জন্য
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSongs(songs: List<Song>)

    // একটি বিদ্যমান গান আপডেট করার জন্য
    @Update
    suspend fun updateSong(song: Song)

    // একটি গান ডিলিট করার জন্য
    @Delete
    suspend fun deleteSong(song: Song)

    // গান সার্চ করার জন্য (গীতিকার, সুরকার, সাল ও গানের কথার লাইন সহ)
    @Query("SELECT * FROM songs WHERE " +
            "LOWER(song_title) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(artist_name) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(album_name) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(lyricist_name) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(composer_name) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(genre) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(era) LIKE '%' || LOWER(:query) || '%' OR " +
            "CAST(release_year AS TEXT) LIKE '%' || :query || '%' OR " +
            "LOWER(lyrics) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(notes) LIKE '%' || LOWER(:query) || '%' " +
            "ORDER BY song_title ASC")
    fun searchSongs(query: String): Flow<List<Song>>

    // প্রিয় গানগুলো পাওয়ার জন্য
    @Query("SELECT * FROM songs WHERE is_favorite = 1 ORDER BY song_title ASC")
    fun getFavoriteSongs(): Flow<List<Song>>

    // শিল্পী অনুযায়ী গান ফিল্টার করার জন্য
    @Query("SELECT * FROM songs WHERE LOWER(artist_name) = LOWER(:artistName) ORDER BY song_title ASC")
    fun getSongsByArtist(artistName: String): Flow<List<Song>>

    // গীতিকার অনুযায়ী গান ফিল্টার করার জন্য
    @Query("SELECT * FROM songs WHERE LOWER(lyricist_name) = LOWER(:lyricistName) ORDER BY song_title ASC")
    fun getSongsByLyricist(lyricistName: String): Flow<List<Song>>

    // সুরকার অনুযায়ী গান ফিল্টার করার জন্য
    @Query("SELECT * FROM songs WHERE LOWER(composer_name) = LOWER(:composerName) ORDER BY song_title ASC")
    fun getSongsByComposer(composerName: String): Flow<List<Song>>

    // গানের ধরণ (Genre) অনুযায়ী ফিল্টার করার জন্য
    @Query("SELECT * FROM songs WHERE LOWER(genre) = LOWER(:genreName) ORDER BY song_title ASC")
    fun getSongsByGenre(genreName: String): Flow<List<Song>>

    // গানের যুগ (Era) অনুযায়ী ফিল্টার করার জন্য
    @Query("SELECT * FROM songs WHERE LOWER(era) = LOWER(:eraName) ORDER BY song_title ASC")
    fun getSongsByEra(eraName: String): Flow<List<Song>>

    // মোট গানের সংখ্যা পাওয়ার জন্য
    @Query("SELECT COUNT(*) FROM songs")
    fun getSongCount(): Flow<Int>

    // মোট স্বতন্ত্র শিল্পীর সংখ্যা পাওয়ার জন্য
    @Query("SELECT COUNT(DISTINCT artist_name) FROM songs WHERE artist_name IS NOT NULL AND artist_name != ''")
    fun getArtistCount(): Flow<Int>

    // মোট স্বতন্ত্র গীতিকারের সংখ্যা পাওয়ার জন্য
    @Query("SELECT COUNT(DISTINCT lyricist_name) FROM songs WHERE lyricist_name IS NOT NULL AND lyricist_name != ''")
    fun getLyricistCount(): Flow<Int>

    // মোট স্বতন্ত্র সুরকারের সংখ্যা পাওয়ার জন্য
    @Query("SELECT COUNT(DISTINCT composer_name) FROM songs WHERE composer_name IS NOT NULL AND composer_name != ''")
    fun getComposerCount(): Flow<Int>

    // সব স্বতন্ত্র শিল্পীর নাম পাওয়ার জন্য (সাজানো)
    @Query("SELECT DISTINCT artist_name FROM songs WHERE artist_name IS NOT NULL AND artist_name != '' ORDER BY artist_name ASC")
    fun getAllArtists(): Flow<List<String>>

    // সব স্বতন্ত্র গীতিকারের নাম পাওয়ার জন্য (সাজানো)
    @Query("SELECT DISTINCT lyricist_name FROM songs WHERE lyricist_name IS NOT NULL AND lyricist_name != '' ORDER BY lyricist_name ASC")
    fun getAllLyricists(): Flow<List<String>>

    // সব স্বতন্ত্র সুরকারের নাম পাওয়ার জন্য (সাজানো)
    @Query("SELECT DISTINCT composer_name FROM songs WHERE composer_name IS NOT NULL AND composer_name != '' ORDER BY composer_name ASC")
    fun getAllComposers(): Flow<List<String>>

    // সব স্বতন্ত্র গানের ধরণ পাওয়ার জন্য (সাজানো)
    @Query("SELECT DISTINCT genre FROM songs WHERE genre IS NOT NULL AND genre != '' ORDER BY genre ASC")
    fun getAllGenres(): Flow<List<String>>

    // সব স্বতন্ত্র গানের যুগ পাওয়ার জন্য (সাজানো)
    @Query("SELECT DISTINCT era FROM songs WHERE era IS NOT NULL AND era != '' ORDER BY era ASC")
    fun getAllEras(): Flow<List<String>>

    @Query("SELECT COUNT(DISTINCT era) FROM songs WHERE era IS NOT NULL AND era != ''")
    fun getEraCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT genre) FROM songs WHERE genre IS NOT NULL AND genre != ''")
    fun getGenreCount(): Flow<Int>

    // শীর্ষ ১০ জন শিল্পী (গানের সংখ্যা অনুযায়ী)
    @Query("SELECT artist_name FROM songs WHERE artist_name IS NOT NULL AND artist_name != '' GROUP BY artist_name ORDER BY COUNT(*) DESC LIMIT 10")
    fun getTopArtists(): Flow<List<String>>

}

/** Sync-মেলানোর জন্য হালকা তথ্য — লিরিক্সের পুরো টেক্সট ছাড়াই। */
data class SyncedSongRef(
    val id: Int,
    val externalId: String,
    val isFavorite: Boolean,
    val artistName: String?,
    val audioUrl: String?,
    val videoUrl: String?,
    val lyricsLength: Int,
    val notes: String?
)