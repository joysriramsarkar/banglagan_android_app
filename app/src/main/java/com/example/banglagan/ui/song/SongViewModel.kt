package com.example.banglagan.ui.song

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.banglagan.data.Song
import com.example.banglagan.data.SongRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SongUiState(
    val allSongs: List<Song> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val totalSongs: Int = 0,
    val totalArtists: Int = 0,
    val totalLyricists: Int = 0,
    val totalComposers: Int = 0,
    val totalEras: Int = 0,
    val totalGenres: Int = 0
)

data class SongStats(
    val songCount: Int = 0,
    val artistCount: Int = 0,
    val lyricistCount: Int = 0,
    val composerCount: Int = 0,
    val eraCount: Int = 0,
    val genreCount: Int = 0
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SongViewModel(private val repository: SongRepository) : ViewModel() {

    // Type-safe combining for statistics counts
    private val statsFlow: Flow<SongStats> = combine(
        repository.songCount,
        repository.artistCount,
        repository.lyricistCount,
        repository.composerCount,
        combine(repository.eraCount, repository.genreCount) { era, genre -> Pair(era, genre) }
    ) { songCount, artistCount, lyricistCount, composerCount, (eraCount, genreCount) ->
        SongStats(
            songCount = songCount,
            artistCount = artistCount,
            lyricistCount = lyricistCount,
            composerCount = composerCount,
            eraCount = eraCount,
            genreCount = genreCount
        )
    }

    // Type-safe song UI state without any unsafe type casting
    val songUiState: StateFlow<SongUiState> = combine(
        repository.allSongs,
        statsFlow
    ) { songs, stats ->
        SongUiState(
            allSongs = songs,
            isLoading = false,
            totalSongs = stats.songCount,
            totalArtists = stats.artistCount,
            totalLyricists = stats.lyricistCount,
            totalComposers = stats.composerCount,
            totalEras = stats.eraCount,
            totalGenres = stats.genreCount
        )
    }
        .onStart { emit(SongUiState(isLoading = true)) }
        .catch { exception ->
            emit(SongUiState(isLoading = false, errorMessage = exception.message))
            Log.e("SongViewModel", "Error in songUiState flow: ${exception.message}", exception)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SongUiState(isLoading = true)
        )

    val favoriteSongs: StateFlow<List<Song>> = repository.favoriteSongs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val artists: StateFlow<List<String>> = repository.getAllArtists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val topArtists: StateFlow<List<String>> = repository.getTopArtists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val lyricists: StateFlow<List<String>> = repository.getAllLyricists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val composers: StateFlow<List<String>> = repository.getAllComposers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val eras: StateFlow<List<String>> = repository.getAllEras()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val genres: StateFlow<List<String>> = repository.getAllGenres()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _currentSearchQuery = MutableStateFlow("")
    val currentSearchQuery: StateFlow<String> = _currentSearchQuery.asStateFlow()

    val searchResults: StateFlow<List<Song>> = _currentSearchQuery
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.searchSongs(query)
            }
        }
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _selectedCategoryType = MutableStateFlow<String?>(null)
    private val _selectedCategoryName = MutableStateFlow<String?>(null)

    val songsBySelectedCategory: StateFlow<List<Song>> =
        combine(_selectedCategoryType, _selectedCategoryName) { type, name -> Pair(type, name) }
            .flatMapLatest { (type, name) ->
                if (type != null && name != null) {
                    when (type) {
                        "artist" -> repository.getSongsByArtist(name)
                        "lyricist" -> repository.getSongsByLyricist(name)
                        "composer" -> repository.getSongsByComposer(name)
                        "era" -> repository.getSongsByEra(name)
                        "genre" -> repository.getSongsByGenre(name)
                        else -> flowOf(emptyList())
                    }
                } else {
                    flowOf(emptyList())
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addSong(
        title: String,
        artistName: String?,
        albumName: String?,
        lyricist: String?,
        composer: String?,
        era: String?,
        genre: String?,
        releaseYear: Int?,
        lyrics: String?,
        notes: String?,
        audioUrl: String?,
        videoUrl: String?,
        isFavorite: Boolean = false
    ) {
        val newSong = Song(
            title = title,
            artistName = artistName,
            albumName = albumName,
            lyricist = lyricist,
            composer = composer,
            era = era,
            genre = genre,
            releaseYear = releaseYear,
            lyrics = lyrics,
            notes = notes,
            audioUrl = audioUrl,
            videoUrl = videoUrl,
            isFavorite = isFavorite
        )
        viewModelScope.launch {
            repository.insertSong(newSong)
        }
    }

    fun toggleFavoriteStatus(song: Song) {
        val updatedSong = song.copy(isFavorite = !song.isFavorite)
        viewModelScope.launch {
            repository.updateSong(updatedSong)
        }
    }

    fun deleteSong(song: Song) {
        viewModelScope.launch {
            repository.deleteSong(song)
        }
    }

    suspend fun getSongById(songId: Int): Song? {
        return repository.getSongById(songId).firstOrNull()
    }

    fun searchSongs(query: String) {
        _currentSearchQuery.value = query
    }

    fun loadSongsForCategory(categoryType: String, categoryName: String) {
        _selectedCategoryType.value = categoryType
        _selectedCategoryName.value = categoryName
    }
}

class SongViewModelFactory(private val repository: SongRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SongViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SongViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
