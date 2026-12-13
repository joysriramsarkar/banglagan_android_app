package com.example.banglagan.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.banglagan.data.Song
import com.example.banglagan.ui.components.LoadingScreen
import com.example.banglagan.ui.screens.*
import com.example.banglagan.ui.song.SongUiState
import com.example.banglagan.ui.song.SongViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    songViewModel: SongViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppDestinations.HOME_ROUTE,
        modifier = modifier
    ) {
        composable(AppDestinations.HOME_ROUTE) {
            HomeScreen(
                onNavigateToSearch = { query, type ->
                    songViewModel.searchSongs(query)
                    navController.navigate(AppDestinations.searchRoute(query, type))
                },
                onNavigateToArtistList = { navController.navigate(AppDestinations.ARTIST_LIST_ROUTE) },
                onNavigateToLyricistList = { navController.navigate(AppDestinations.LYRICIST_LIST_ROUTE) },
                onNavigateToComposerList = { navController.navigate(AppDestinations.COMPOSER_LIST_ROUTE) },
                onNavigateToEraList = { navController.navigate(AppDestinations.ERA_LIST_ROUTE) },
                onNavigateToGenreList = { navController.navigate(AppDestinations.GENRE_LIST_ROUTE) },
                onNavigateToAddSong = { navController.navigate(AppDestinations.ADD_SONG_ROUTE) },
                onNavigateToStatistics = { navController.navigate(AppDestinations.STATISTICS_ROUTE) },
                songViewModel = songViewModel,
                navController = navController
            )
        }

        composable(AppDestinations.ADD_SONG_ROUTE) {
            AddSongScreen(
                songViewModel = songViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppDestinations.STATISTICS_ROUTE) {
            StatisticsScreen(
                songViewModel = songViewModel,
                onNavigateBack = { navController.popBackStack() },
                onArtistClick = { artistName ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("artist", artistName))
                },
                onEraClick = { era ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("era", era))
                },
                onGenreClick = { genre ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("genre", genre))
                }
            )
        }

        composable(AppDestinations.SONG_LIST_ROUTE) {
            val songUiState by songViewModel.songUiState.collectAsState()
            SongListScreen(
                uiState = songUiState,
                onSongClick = { songId -> navController.navigate(AppDestinations.songDetailRoute(songId)) },
                onFavoriteToggle = { song -> songViewModel.toggleFavoriteStatus(song) },
                onEraClick = { era -> navController.navigate(AppDestinations.songsByCategoryRoute("era", era)) },
                onGenreClick = { genre -> navController.navigate(AppDestinations.songsByCategoryRoute("genre", genre)) }
            )
        }

        composable(
            route = AppDestinations.SONG_DETAIL_ROUTE_PATTERN,
            arguments = listOf(navArgument(AppDestinations.SONG_DETAIL_ARG_SONG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val songId = backStackEntry.arguments?.getInt(AppDestinations.SONG_DETAIL_ARG_SONG_ID)
            var songDetailFromVM by remember { mutableStateOf<Song?>(null) }
            var isLoadingSongDetail by remember { mutableStateOf(true) }

            LaunchedEffect(songId) {
                isLoadingSongDetail = true
                songDetailFromVM = songId?.let { songViewModel.getSongById(it) }
                isLoadingSongDetail = false
            }

            // React to the live song list so favourite toggles / edits in the
            // detail page reflect immediately instead of a stale snapshot.
            val allSongsState by songViewModel.songUiState.collectAsState()
            val currentSong = allSongsState.allSongs.firstOrNull { it.id == songId }
                ?: songDetailFromVM

            if (isLoadingSongDetail && currentSong == null && songId != null) {
                LoadingScreen()
            } else if (currentSong != null) {
                SongDetailScreen(
                    song = currentSong,
                    songViewModel = songViewModel,
                    onArtistNameClick = { artistName ->
                        navController.navigate(AppDestinations.songsByCategoryRoute("artist", artistName.trim()))
                    },
                    onLyricistClick = { lyricistName ->
                        navController.navigate(AppDestinations.songsByCategoryRoute("lyricist", lyricistName.trim()))
                    },
                    onComposerClick = { composerName ->
                        navController.navigate(AppDestinations.songsByCategoryRoute("composer", composerName.trim()))
                    },
                    onEraClick = { era ->
                        navController.navigate(AppDestinations.songsByCategoryRoute("era", era.trim()))
                    },
                    onGenreClick = { genre ->
                        navController.navigate(AppDestinations.songsByCategoryRoute("genre", genre.trim()))
                    },
                    onRelatedSongClick = { relatedId ->
                        navController.navigate(AppDestinations.songDetailRoute(relatedId))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("গান পাওয়া যায়নি অথবা অবৈধ আইডি।")
                }
            }
        }

        composable(AppDestinations.FAVORITES_ROUTE) {
            val favoriteSongsState by songViewModel.favoriteSongs.collectAsState()
            SongListScreen(
                uiState = SongUiState(allSongs = favoriteSongsState, isLoading = false),
                onSongClick = { songId -> navController.navigate(AppDestinations.songDetailRoute(songId)) },
                onFavoriteToggle = { song -> songViewModel.toggleFavoriteStatus(song) },
                onEraClick = { era -> navController.navigate(AppDestinations.songsByCategoryRoute("era", era)) },
                onGenreClick = { genre -> navController.navigate(AppDestinations.songsByCategoryRoute("genre", genre)) },
                emptyMessage = "কোনো পছন্দের গান নেই।",
                emptySubMessage = "গানের পাশের হার্ট আইকনে চাপ দিলে এখানে জমা হবে।"
            )
        }

        composable(
            route = AppDestinations.SEARCH_ROUTE_PATTERN,
            arguments = listOf(
                navArgument(AppDestinations.SEARCH_ARG_QUERY) { type = NavType.StringType; defaultValue = "" },
                navArgument(AppDestinations.SEARCH_ARG_TYPE) { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val queryArg = backStackEntry.arguments?.getString(AppDestinations.SEARCH_ARG_QUERY) ?: ""
            val decodedQuery = AppDestinations.decodeArg(queryArg)

            LaunchedEffect(decodedQuery) {
                if (decodedQuery.isNotEmpty() && songViewModel.currentSearchQuery.value != decodedQuery) {
                    songViewModel.searchSongs(decodedQuery)
                }
            }

            val searchQuery by songViewModel.currentSearchQuery.collectAsState()
            val searchResults by songViewModel.searchResults.collectAsState()

            SearchScreen(
                searchQuery = searchQuery,
                onSearchQueryChange = { newQuery -> songViewModel.searchSongs(newQuery) },
                searchResults = searchResults,
                onSongClick = { songId -> navController.navigate(AppDestinations.songDetailRoute(songId)) },
                onFavoriteToggle = { song -> songViewModel.toggleFavoriteStatus(song) },
                onEraClick = { era -> navController.navigate(AppDestinations.songsByCategoryRoute("era", era)) },
                onGenreClick = { genre -> navController.navigate(AppDestinations.songsByCategoryRoute("genre", genre)) }
            )
        }

        composable(AppDestinations.ARTIST_LIST_ROUTE) {
            val allSongsForCounts by songViewModel.songUiState.collectAsState()
            val counts = remember(allSongsForCounts.allSongs) {
                allSongsForCounts.allSongs.mapNotNull { it.artistName?.takeIf { n -> n.isNotBlank() } }
                    .groupingBy { it }.eachCount()
            }
            GenericListScreen(
                title = "শিল্পীর তালিকা",
                itemsFlow = songViewModel.artists,
                onItemClick = { artistName ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("artist", artistName))
                },
                onBack = { navController.popBackStack() },
                counts = counts
            )
        }

        composable(AppDestinations.LYRICIST_LIST_ROUTE) {
            val allSongsForCounts by songViewModel.songUiState.collectAsState()
            val counts = remember(allSongsForCounts.allSongs) {
                allSongsForCounts.allSongs.mapNotNull { it.lyricist?.takeIf { n -> n.isNotBlank() } }
                    .groupingBy { it }.eachCount()
            }
            GenericListScreen(
                title = "গীতিকারের তালিকা",
                itemsFlow = songViewModel.lyricists,
                onItemClick = { lyricistName ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("lyricist", lyricistName))
                },
                onBack = { navController.popBackStack() },
                counts = counts
            )
        }

        composable(AppDestinations.COMPOSER_LIST_ROUTE) {
            val allSongsForCounts by songViewModel.songUiState.collectAsState()
            val counts = remember(allSongsForCounts.allSongs) {
                allSongsForCounts.allSongs.mapNotNull { it.composer?.takeIf { n -> n.isNotBlank() } }
                    .groupingBy { it }.eachCount()
            }
            GenericListScreen(
                title = "সুরকারের তালিকা",
                itemsFlow = songViewModel.composers,
                onItemClick = { composerName ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("composer", composerName))
                },
                onBack = { navController.popBackStack() },
                counts = counts
            )
        }

        composable(AppDestinations.ERA_LIST_ROUTE) {
            val allSongsForCounts by songViewModel.songUiState.collectAsState()
            val counts = remember(allSongsForCounts.allSongs) {
                allSongsForCounts.allSongs.mapNotNull { it.era?.takeIf { n -> n.isNotBlank() } }
                    .groupingBy { it }.eachCount()
            }
            GenericListScreen(
                title = "যুগের তালিকা",
                itemsFlow = songViewModel.eras,
                onItemClick = { eraName ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("era", eraName))
                },
                onBack = { navController.popBackStack() },
                counts = counts
            )
        }

        composable(AppDestinations.GENRE_LIST_ROUTE) {
            val allSongsForCounts by songViewModel.songUiState.collectAsState()
            val counts = remember(allSongsForCounts.allSongs) {
                allSongsForCounts.allSongs.mapNotNull { it.genre?.takeIf { n -> n.isNotBlank() } }
                    .groupingBy { it }.eachCount()
            }
            GenericListScreen(
                title = "ধরনের তালিকা",
                itemsFlow = songViewModel.genres,
                onItemClick = { genreName ->
                    navController.navigate(AppDestinations.songsByCategoryRoute("genre", genreName))
                },
                onBack = { navController.popBackStack() },
                counts = counts
            )
        }

        composable(
            route = AppDestinations.SONGS_BY_CATEGORY_ROUTE_PATTERN,
            arguments = listOf(
                navArgument(AppDestinations.SONGS_BY_CATEGORY_ARG_TYPE) { type = NavType.StringType },
                navArgument(AppDestinations.SONGS_BY_CATEGORY_ARG_NAME) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val categoryType = backStackEntry.arguments?.getString(AppDestinations.SONGS_BY_CATEGORY_ARG_TYPE) ?: ""
            val encodedCategoryName = backStackEntry.arguments?.getString(AppDestinations.SONGS_BY_CATEGORY_ARG_NAME) ?: ""
            val categoryName = AppDestinations.decodeArg(encodedCategoryName)

            SongsByCategoryScreen(
                categoryType = categoryType,
                categoryName = categoryName,
                songViewModel = songViewModel,
                onSongClick = { songId -> navController.navigate(AppDestinations.songDetailRoute(songId)) },
                onBack = { navController.popBackStack() },
                onEraClick = { era -> navController.navigate(AppDestinations.songsByCategoryRoute("era", era)) },
                onGenreClick = { genre -> navController.navigate(AppDestinations.songsByCategoryRoute("genre", genre)) }
            )
        }
    }
}
