package com.example.banglagan

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.banglagan.ui.components.BanglaGanBottomBar
import com.example.banglagan.ui.components.BanglaGanTopAppBar
import com.example.banglagan.ui.components.ErrorScreen
import com.example.banglagan.ui.navigation.AppDestinations
import com.example.banglagan.ui.navigation.AppNavHost
import com.example.banglagan.ui.song.SongViewModel
import com.example.banglagan.ui.song.SongViewModelFactory
import com.example.banglagan.ui.theme.BanglaGanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val appContext = LocalContext.current
            val prefs = remember(appContext) {
                appContext.getSharedPreferences("banglagan_prefs", Context.MODE_PRIVATE)
            }
            // 0 = follow system, 1 = light, 2 = dark — persisted across launches.
            var themeMode by remember { mutableIntStateOf(prefs.getInt("theme_mode", 0)) }
            val darkTheme = when (themeMode) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }
            BanglaGanTheme(darkTheme = darkTheme) {
                val application = LocalContext.current.applicationContext as? BanglaGanApplication
                if (application != null) {
                    val songViewModel: SongViewModel = viewModel(
                        factory = SongViewModelFactory(application.repository)
                    )
                    // Neon-backed web API sync (auto if stale > 24h). Silent offline.
                    LaunchedEffect(songViewModel) {
                        songViewModel.maybeAutoSync(appContext)
                    }
                    BanglaGanApp(
                        songViewModel = songViewModel,
                        themeMode = themeMode,
                        onThemeToggle = {
                            val next = (themeMode + 1) % 3
                            themeMode = next
                            prefs.edit().putInt("theme_mode", next).apply()
                        }
                    )
                } else {
                    ErrorScreen("Application context is not BanglaGanApplication.")
                }
            }
        }
    }
}

@Composable
fun BanglaGanApp(
    songViewModel: SongViewModel,
    themeMode: Int = 0,
    onThemeToggle: () -> Unit = {}
) {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    Scaffold(
        topBar = {
            val title = when {
                currentRoute == AppDestinations.HOME_ROUTE -> "বাংলা গান"
                currentRoute == AppDestinations.SONG_LIST_ROUTE -> "সব গান"
                currentRoute == AppDestinations.FAVORITES_ROUTE -> "পছন্দের গান"
                currentRoute == AppDestinations.ADD_SONG_ROUTE -> "নতুন গান যোগ করুন"
                currentRoute == AppDestinations.STATISTICS_ROUTE -> "পরিসংখ্যান"
                currentRoute == AppDestinations.SEARCH_ROUTE_PATTERN -> "গান খুঁজুন"
                currentRoute == AppDestinations.ARTIST_LIST_ROUTE -> "শিল্পীর তালিকা"
                currentRoute == AppDestinations.LYRICIST_LIST_ROUTE -> "গীতিকারের তালিকা"
                currentRoute == AppDestinations.COMPOSER_LIST_ROUTE -> "সুরকারের তালিকা"
                currentRoute == AppDestinations.ERA_LIST_ROUTE -> "যুগের তালিকা"
                currentRoute == AppDestinations.GENRE_LIST_ROUTE -> "ধরনের তালিকা"
                currentRoute?.startsWith(AppDestinations.SONGS_BY_CATEGORY_ROUTE_BASE) == true -> {
                    val categoryNameArg = currentBackStack?.arguments?.getString(AppDestinations.SONGS_BY_CATEGORY_ARG_NAME)
                    AppDestinations.decodeArg(categoryNameArg).ifEmpty { "গান" }
                }
                currentRoute?.startsWith(AppDestinations.SONG_DETAIL_ROUTE_BASE) == true -> "গানের বিবরণ"
                else -> "বাংলা গান"
            }
            BanglaGanTopAppBar(
                title = title,
                canNavigateBack = navController.previousBackStackEntry != null && currentRoute != AppDestinations.HOME_ROUTE,
                navigateUp = { navController.navigateUp() },
                showSearchIcon = !(currentRoute?.startsWith(AppDestinations.SONG_DETAIL_ROUTE_BASE) == true ||
                        currentRoute == AppDestinations.SEARCH_ROUTE_PATTERN ||
                        currentRoute == AppDestinations.ADD_SONG_ROUTE ||
                        currentRoute == AppDestinations.STATISTICS_ROUTE),
                onSearchClick = {
                    songViewModel.searchSongs("")
                    navController.navigate(AppDestinations.searchRoute())
                },
                themeMode = themeMode,
                onThemeToggle = onThemeToggle
            )
        },
        bottomBar = {
            BanglaGanBottomBar(
                currentRoute = currentRoute,
                navController = navController
            )
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            songViewModel = songViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}