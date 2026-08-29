package com.example.banglagan.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import com.example.banglagan.ui.navigation.AppDestinations

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanglaGanTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    showSearchIcon: Boolean,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "পেছনে যান")
                }
            }
        },
        actions = {
            if (showSearchIcon) {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Filled.Search, contentDescription = "সার্চ করুন")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
        )
    )
}

@Composable
fun BanglaGanBottomBar(
    currentRoute: String?,
    navController: NavHostController
) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "হোম") },
            label = { Text("হোম") },
            selected = currentRoute == AppDestinations.HOME_ROUTE,
            onClick = {
                navController.navigate(AppDestinations.HOME_ROUTE) {
                    popUpTo(AppDestinations.HOME_ROUTE) { inclusive = true }
                    launchSingleTop = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.List, contentDescription = "সব গান") },
            label = { Text("সব গান") },
            selected = currentRoute == AppDestinations.SONG_LIST_ROUTE,
            onClick = {
                navController.navigate(AppDestinations.SONG_LIST_ROUTE) {
                    popUpTo(AppDestinations.HOME_ROUTE) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Favorite, contentDescription = "পছন্দের গান") },
            label = { Text("পছন্দের") },
            selected = currentRoute == AppDestinations.FAVORITES_ROUTE,
            onClick = {
                navController.navigate(AppDestinations.FAVORITES_ROUTE) {
                    popUpTo(AppDestinations.HOME_ROUTE) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Add, contentDescription = "যোগ করুন") },
            label = { Text("যোগ করুন") },
            selected = currentRoute == AppDestinations.ADD_SONG_ROUTE,
            onClick = {
                navController.navigate(AppDestinations.ADD_SONG_ROUTE) {
                    popUpTo(AppDestinations.HOME_ROUTE) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }
}
