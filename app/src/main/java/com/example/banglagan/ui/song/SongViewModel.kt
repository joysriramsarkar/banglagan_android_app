package com.example.banglagan.ui.song

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.banglagan.BuildConfig
import com.example.banglagan.data.Song
import com.example.banglagan.data.SongRepository
import com.example.banglagan.data.v2.BanglaGanApiClient
import com.example.banglagan.data.v2.BanglaGanSyncService
import com.example.banglagan.data.v2.SyncResult
import kotlinx.coroutines.CancellationException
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

/** Server-sync UI state (Web API backed by Neon -> local Room cache). */
sealed interface SyncUiState {
    data object Idle : SyncUiState
    data class Running(val fetched: Int = 0, val total: Int = 0) : SyncUiState
    data class Success(val result: SyncResult, val fetchedAt: Long) : SyncUiState
    data class Error(val message: String) : SyncUiState
}

/**
 * Server base URL resolution: user override from prefs wins, otherwise the
 * build-time default (BuildConfig.API_BASE_URL, default vercel deployment).
 */
fun resolveApiBaseUrl(context: Context): String {
    val prefs = context.getSharedPreferences("banglagan_prefs", Context.MODE_PRIVATE)
    val override = prefs.getString("api_base_url", null)?.trim()?.trimEnd('/')
    if (!override.isNullOrEmpty()) return override
    return BuildConfig.API_BASE_URL.trim().trimEnd('/')
}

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

    /**
     * In-memory Bengali-aware search over the full local catalogue:
     * NFC/digit normalization on both sides, token-AND semantics,
     * relevance scoring and typo tolerance (see SearchNormalizer).
     * The catalogue is small (a few thousand rows), so this stays fast
     * while fixing LIKE-based matching's normalization blind spots.
     */
    val searchResults: StateFlow<List<Song>> = combine(
        _currentSearchQuery.debounce(300).distinctUntilChanged(),
        repository.allSongs
    ) { query, songs ->
        if (query.isBlank()) emptyList()
        else com.example.banglagan.utils.SearchNormalizer.searchSongs(songs, query)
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

    //region Server sync (Web API/Neon -> Room cache)

    private val syncService = BanglaGanSyncService(repository)
    private val enrichedWorkIds = mutableSetOf<String>()

    private val _syncState = MutableStateFlow<SyncUiState>(SyncUiState.Idle)
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    /** Manual sync from the home screen. Safe to call repeatedly. */
    fun syncFromServer(context: Context) {
        if (_syncState.value is SyncUiState.Running) return
        val appContext = context.applicationContext
        viewModelScope.launch {
            _syncState.value = SyncUiState.Running()
            try {
                val baseUrl = resolveApiBaseUrl(appContext)
                if (baseUrl.isBlank()) {
                    _syncState.value = SyncUiState.Error(
                        "সার্ভারের ঠিকানা সেট করা হয়নি। নিচের ঘরে ঠিকানা দিয়ে আবার চেষ্টা করুন।"
                    )
                    return@launch
                }
                // Release builds only talk HTTPS (cleartext is debug-only,
                // for local dev servers — see src/debug/AndroidManifest.xml).
                if (!BuildConfig.DEBUG && baseUrl.startsWith("http://", ignoreCase = true)) {
                    _syncState.value = SyncUiState.Error(
                        "Release বিল্ডে শুধু HTTPS সার্ভার ব্যবহার করা যাবে। সার্ভারের ঠিকানা পরীক্ষা করুন।"
                    )
                    return@launch
                }
                val client = BanglaGanApiClient(baseUrl)
                val works = client.fetchAllWorks { fetched, total ->
                    _syncState.value = SyncUiState.Running(fetched = fetched, total = total)
                }
                val result = syncService.syncWorks(works)
                val now = System.currentTimeMillis()
                appContext.getSharedPreferences("banglagan_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putLong("last_sync_at", now)
                    .putString(
                        "last_sync_summary",
                        "নতুন ${result.inserted}টি, আপডেট ${result.updated}টি"
                    )
                    .apply()
                _syncState.value = SyncUiState.Success(result = result, fetchedAt = now)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SongViewModel", "Server sync failed", e)
                _syncState.value = SyncUiState.Error(
                    "সিঙ্ক করা যায়নি — ইন্টারনেট সংযোগ ও সার্ভারের ঠিকানা পরীক্ষা করুন। (${e.message ?: "ত্রুটি"})"
                )
            }
        }
    }

    /** On launch: sync if never synced or the last sync is older than a day. */
    fun maybeAutoSync(context: Context) {
        if (_syncState.value is SyncUiState.Running) return
        val prefs = context.applicationContext
            .getSharedPreferences("banglagan_prefs", Context.MODE_PRIVATE)
        val lastSyncAt = prefs.getLong("last_sync_at", 0L)
        val dayMs = 24L * 60L * 60L * 1000L
        if (lastSyncAt <= 0L || System.currentTimeMillis() - lastSyncAt > dayMs) {
            syncFromServer(context)
        }
    }

    /**
     * Lazily enrich one synced song with singer names, official links and
     * full lyrics (public-domain only) from the work detail endpoint.
     * Fails silently offline and can be retried on the next open.
     */
    fun enrichSong(context: Context, song: Song) {
        val externalId = song.externalId?.takeIf { it.isNotBlank() } ?: return
        if (!enrichedWorkIds.add(externalId)) return
        val appContext = context.applicationContext
        viewModelScope.launch {
            try {
                val baseUrl = resolveApiBaseUrl(appContext)
                if (baseUrl.isBlank()) {
                    enrichedWorkIds.remove(externalId)
                    return@launch
                }
                val enriched = BanglaGanApiClient(baseUrl).fetchWorkDetail(externalId)
                    ?: run {
                        enrichedWorkIds.remove(externalId)
                        return@launch
                    }
                val current = repository.getSongById(song.id).firstOrNull() ?: song
                syncService.applyEnrichment(current, enriched)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                enrichedWorkIds.remove(externalId)
            }
        }
    }

    //endregion

    fun loadSongsForCategory(categoryType: String, categoryName: String) {
        _selectedCategoryType.value = categoryType
        _selectedCategoryName.value = categoryName
    }
}

/**
 * Back-compat wrapper: full normalization (NFC, Bengali digits, case,
 * punctuation) now lives in [com.example.banglagan.utils.SearchNormalizer].
 * Bengali digits typed in search ("১৯০৫") match the stored year (1905).
 */
fun normalizeSearchToken(token: String): String =
    com.example.banglagan.utils.SearchNormalizer.normalize(token)

class SongViewModelFactory(private val repository: SongRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SongViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SongViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
