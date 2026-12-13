package com.example.banglagan.ui.preview

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.banglagan.data.Song
import com.example.banglagan.data.SongDao
import com.example.banglagan.data.SongRepository
import com.example.banglagan.ui.components.CategoryHomeButton
import com.example.banglagan.ui.components.SongItem
import com.example.banglagan.ui.components.StatsSection
import com.example.banglagan.ui.screens.HomeScreen
import com.example.banglagan.ui.screens.SearchScreen
import com.example.banglagan.ui.screens.SongDetailScreen
import com.example.banglagan.ui.song.SongUiState
import com.example.banglagan.ui.song.SongViewModel
import com.example.banglagan.ui.theme.BanglaGanTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeSongDao : SongDao {
    override fun getAllSongs(): Flow<List<Song>> = flowOf(listOf(
        Song(id = 1, title = "আমার সোনার বাংলা", artistName = "রবীন্দ্রনাথ ঠাকুর", era = "আধুনিক", genre = "রবীন্দ্রসঙ্গীত", isFavorite = true, albumName = "গীতবিতান", lyricist = "রবীন্দ্রনাথ ঠাকুর", composer = "রবীন্দ্রনাথ ঠাকুর", lyrics = "আমার সোনার বাংলা, আমি তোমায় ভালোবাসি...", releaseYear = 1905, notes = "জাতীয় সঙ্গীত", audioUrl = null, videoUrl = null),
        Song(id = 2, title = "কফি হাউসের সেই আড্ডাটা", artistName = "মান্না দে", genre = "আধুনিক বাংলা", albumName = "কফি হাউস", lyricist = "গৌরীপ্রসন্ন মজুমদার", composer = "সুপর্ণকান্তি ঘোষ", era = "১৯৮৩", lyrics = "...", releaseYear = 1983, notes = "জনপ্রিয় গান", isFavorite = false, audioUrl = null, videoUrl = null)
    ))
    override fun getFavoriteSongs(): Flow<List<Song>> = flowOf(listOf(
        Song(id = 1, title = "আমার সোনার বাংলা", artistName = "রবীন্দ্রনাথ ঠাকুর", era = "আধুনিক", genre = "রবীন্দ্রসঙ্গীত", isFavorite = true, albumName = "গীতবিতান", lyricist = "রবীন্দ্রনাথ ঠাকুর", composer = "রবীন্দ্রনাথ ঠাকুর", lyrics = "...", releaseYear = 1905, notes = "জাতীয় সঙ্গীত", audioUrl = null, videoUrl = null)
    ))
    override fun getSongById(songId: Int): Flow<Song?> = flowOf(
        Song(id = songId, title = "কফি হাউসের সেই আড্ডাটা ($songId)", artistName = "মান্না দে", albumName = "Single", lyricist = "গৌরীপ্রসন্ন মজুমদার", composer = "সুপর্ণকান্তি ঘোষ", era = "আধুনিক", genre = "আধুনিক বাংলা", lyrics = "কফি হাউসের সেই আড্ডাটা আজ আর নেই...", isFavorite = true, releaseYear = 1983, notes = "একটি কালজয়ী গান", audioUrl = null, videoUrl = null)
    )
    override suspend fun getSyncedSongs(): List<Song> = emptyList()
    override suspend fun getSyncedSongRefs(): List<com.example.banglagan.data.SyncedSongRef> =
        emptyList()
    override suspend fun getSongByIdOnce(songId: Int): Song? = null
    override suspend fun updateSongs(songs: List<Song>) {}
    override suspend fun insertSong(song: Song) {}
    override suspend fun insertAllSongs(songs: List<Song>) {}
    override suspend fun updateSong(song: Song) {}
    override suspend fun deleteSong(song: Song) {}
    override fun searchSongs(query: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByArtist(artistName: String): Flow<List<Song>> = flowOf(
        listOf(
            Song(id = 3, title = "গান ১ শিল্পী $artistName", artistName = artistName, albumName = "", lyricist = "", composer = "", era = "", genre = "", lyrics = "", isFavorite = false, releaseYear = null, notes = null, audioUrl = null, videoUrl = null),
            Song(id = 4, title = "গান ২ শিল্পী $artistName", artistName = artistName, albumName = "", lyricist = "", composer = "", era = "", genre = "", lyrics = "", isFavorite = false, releaseYear = null, notes = null, audioUrl = null, videoUrl = null)
        )
    )
    override fun getSongsByGenre(genreName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongCount(): Flow<Int> = flowOf(869)
    override fun getArtistCount(): Flow<Int> = flowOf(29)
    override fun getLyricistCount(): Flow<Int> = flowOf(990)
    override fun getComposerCount(): Flow<Int> = flowOf(67)
    override fun getAllArtists(): Flow<List<String>> = flowOf(listOf("রবীন্দ্রনাথ ঠাকুর", "মান্না দে", "কাজী নজরুল ইসলাম"))
    override fun getTopArtists(): Flow<List<String>> = flowOf(listOf("রবীন্দ্রনাথ ঠাকুর", "মান্না দে", "কাজী নজরুল ইসলাম"))
    override fun getSongsByLyricist(lyricistName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByComposer(composerName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getSongsByEra(eraName: String): Flow<List<Song>> = flowOf(emptyList())
    override fun getAllLyricists(): Flow<List<String>> = flowOf(listOf("গীতিকার ১", "গীতিকার ২"))
    override fun getAllComposers(): Flow<List<String>> = flowOf(listOf("সুরকার ১", "সুরকার ২"))
    override fun getAllGenres(): Flow<List<String>> = flowOf(listOf("রবীন্দ্রসঙ্গীত", "নজরুলগীতি", "আধুনিক"))
    override fun getAllEras(): Flow<List<String>> = flowOf(listOf("প্রাচীন", "মধ্যযুগ", "আধুনিক"))
    override fun getEraCount(): Flow<Int> = flowOf(3)
    override fun getGenreCount(): Flow<Int> = flowOf(3)
}

@Preview(showBackground = true, name = "Song Item Preview")
@Composable
fun SongItemPreview() {
    BanglaGanTheme {
        SongItem(
            song = Song(
                id = 1,
                title = "আমার সোনার বাংলা",
                artistName = "রবীন্দ্রনাথ ঠাকুর",
                era = "আধুনিক",
                genre = "রবীন্দ্রসঙ্গীত",
                isFavorite = true,
                albumName = "গীতবিতান",
                lyricist = "রবীন্দ্রনাথ ঠাকুর",
                composer = "রবীন্দ্রনাথ ঠাকুর",
                lyrics = "আমার সোনার বাংলা, আমি তোমায় ভালোবাসি...",
                releaseYear = 1905,
                notes = "জাতীয় সঙ্গীত",
                audioUrl = null,
                videoUrl = null
            ),
            onFavoriteToggle = {},
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Home Screen Preview")
@Composable
fun HomeScreenPreview() {
    BanglaGanTheme {
        val dummyViewModel = SongViewModel(SongRepository(FakeSongDao()))
        HomeScreen(
            onNavigateToSearch = { _, _ -> },
            onNavigateToArtistList = {},
            onNavigateToLyricistList = {},
            onNavigateToComposerList = {},
            onNavigateToEraList = {},
            onNavigateToGenreList = {},
            onNavigateToAddSong = {},
            onNavigateToStatistics = {},
            songViewModel = dummyViewModel,
            navController = rememberNavController()
        )
    }
}

@Preview(showBackground = true, name = "Song Detail Preview")
@Composable
fun SongDetailScreenPreview() {
    BanglaGanTheme {
        val previewSong = Song(
            id = 1,
            title = "কফি হাউসের সেই আড্ডাটা",
            artistName = "মান্না দে",
            albumName = "Single",
            lyricist = "গৌরীপ্রসন্ন মজুমদার",
            composer = "সুপর্ণকান্তি ঘোষ",
            era = "আধুনিক",
            genre = "আধুনিক বাংলা",
            lyrics = "কফি হাউসের সেই আড্ডাটা আজ আর নেই,\nকোথায় হারিয়ে গেল সোনালী বিকেলগুলো সেই...",
            isFavorite = true,
            releaseYear = 1983,
            notes = "একটি কালজয়ী গান",
            audioUrl = null,
            videoUrl = null
        )
        val dummyViewModel = SongViewModel(SongRepository(FakeSongDao()))
        SongDetailScreen(
            song = previewSong,
            songViewModel = dummyViewModel,
            onArtistNameClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Stats Section Preview")
@Composable
fun StatsSectionPreview() {
    BanglaGanTheme {
        StatsSection(
            uiState = SongUiState(
                totalSongs = 869,
                totalArtists = 29,
                totalLyricists = 990,
                totalComposers = 67
            )
        )
    }
}

@Preview(showBackground = true, name = "Category Button Preview")
@Composable
fun CategoryButtonPreview() {
    BanglaGanTheme {
        CategoryHomeButton(
            label = "শিল্পী",
            icon = Icons.Filled.Person,
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Search Screen Preview")
@Composable
fun SearchScreenPreview() {
    BanglaGanTheme {
        SearchScreen(
            searchQuery = "রবীন্দ্রনাথ",
            onSearchQueryChange = {},
            searchResults = listOf(
                Song(
                    id = 1,
                    title = "আমার সোনার বাংলা",
                    artistName = "রবীন্দ্রনাথ ঠাকুর",
                    era = "আধুনিক",
                    genre = "রবীন্দ্রসঙ্গীত"
                )
            ),
            onSongClick = {},
            onFavoriteToggle = {}
        )
    }
}
