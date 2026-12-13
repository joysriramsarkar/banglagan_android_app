package com.example.banglagan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.banglagan.ui.navigation.AppDestinations
import com.example.banglagan.ui.theme.BanglaAmberText

/**
 * Web-header mirror (`components/layout/header.tsx`): white/blurred bar with a
 * hairline beneath, logo tile + gradient brand lockup, and soft actions.
 * [themeMode]: 0 = system, 1 = light, 2 = dark (see MainActivity).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanglaGanTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    showSearchIcon: Boolean,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    themeMode: Int = 0,
    onThemeToggle: () -> Unit = {}
) {
    val showBrand = !canNavigateBack && title == "বাংলা গান"
    Column(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                if (showBrand) {
                    Column {
                        GradientText(text = "বাংলা গান", fontSizeSp = 20f)
                        Text(
                            text = "সংগীত জ্ঞানভাণ্ডার",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            navigationIcon = {
                if (canNavigateBack) {
                    IconButton(onClick = navigateUp) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "পেছনে যান",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else if (showBrand) {
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = "বাংলা গান লোগো",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            },
            actions = {
                IconButton(onClick = onThemeToggle) {
                    Icon(
                        imageVector = when (themeMode) {
                            1 -> Icons.Filled.DarkMode
                            2 -> Icons.Filled.LightMode
                            else -> Icons.Filled.BrightnessAuto
                        },
                        contentDescription = when (themeMode) {
                            1 -> "ডার্ক থিমে যান"
                            2 -> "লাইট থিমে যান"
                            else -> "থিম পরিবর্তন করুন"
                        },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (showSearchIcon) {
                    IconButton(onClick = onSearchClick) {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = "সার্চ করুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                scrolledContainerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            )
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    }
}

@Composable
fun BanglaGanBottomBar(
    currentRoute: String?,
    navController: NavHostController
) {
    val isSongsFamily = currentRoute == AppDestinations.SONG_LIST_ROUTE ||
        currentRoute?.startsWith(AppDestinations.SONG_DETAIL_ROUTE_BASE) == true ||
        currentRoute?.startsWith(AppDestinations.SONGS_BY_CATEGORY_ROUTE_BASE) == true

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            NavigationBarItem(
                icon = { Icon(Icons.Filled.Home, contentDescription = "হোম") },
                label = { Text("হোম", fontWeight = FontWeight.SemiBold) },
                selected = currentRoute == AppDestinations.HOME_ROUTE,
                colors = itemColors,
                onClick = {
                    navController.navigate(AppDestinations.HOME_ROUTE) {
                        popUpTo(AppDestinations.HOME_ROUTE) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Filled.List, contentDescription = "সব গান") },
                label = { Text("সব গান", fontWeight = FontWeight.SemiBold) },
                selected = isSongsFamily,
                colors = itemColors,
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
                label = { Text("পছন্দের", fontWeight = FontWeight.SemiBold) },
                selected = currentRoute == AppDestinations.FAVORITES_ROUTE,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BanglaAmberText,
                    selectedTextColor = BanglaAmberText,
                    indicatorColor = MaterialTheme.colorScheme.tertiaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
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
                label = { Text("যোগ করুন", fontWeight = FontWeight.SemiBold) },
                selected = currentRoute == AppDestinations.ADD_SONG_ROUTE,
                colors = itemColors,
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
}
