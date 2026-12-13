package com.example.banglagan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.banglagan.ui.components.EmptyState
import com.example.banglagan.ui.components.IconTile
import com.example.banglagan.ui.components.LoadingScreen
import com.example.banglagan.ui.components.PillBadge
import com.example.banglagan.ui.song.SongViewModel
import com.example.banglagan.utils.toBanglaString

private fun categoryIcon(type: String): ImageVector = when (type) {
    "artist" -> Icons.Filled.Person
    "lyricist" -> Icons.Filled.EditNote
    "composer" -> Icons.Filled.LibraryMusic
    "era" -> Icons.Filled.AccessTime
    "genre" -> Icons.Filled.Category
    else -> Icons.Filled.MusicNote
}

private fun categorySubtitle(type: String): String = when (type) {
    "artist" -> "এই শিল্পীর সব গান"
    "lyricist" -> "এই গীতিকারের লেখা সব গান"
    "composer" -> "এই সুরকারের সুরারোপিত সব গান"
    "era" -> "এই যুগের সব গান"
    "genre" -> "এই ধারার সব গান"
    else -> "সব গান"
}

/**
 * Songs filtered by artist / lyricist / composer / era / genre.
 * Header mirrors the web list pages (tile icon + name + count badge);
 * the screen-level top bar is owned by MainActivity.
 */
@Composable
fun SongsByCategoryScreen(
    categoryType: String,
    categoryName: String,
    songViewModel: SongViewModel,
    onSongClick: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null
) {
    val songs by songViewModel.songsBySelectedCategory.collectAsState()
    var isLoading by remember(categoryType, categoryName) { mutableStateOf(true) }

    LaunchedEffect(categoryType, categoryName) {
        isLoading = true
        songViewModel.loadSongsForCategory(categoryType, categoryName)
        isLoading = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(
                icon = categoryIcon(categoryType),
                size = 52.dp,
                corner = 16.dp,
                iconSize = 26.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = categorySubtitle(categoryType),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isLoading) {
                PillBadge(text = "${songs.size.toBanglaString()}টি গান")
            }
        }

        if (isLoading) {
            LoadingScreen(modifier = Modifier.fillMaxSize())
        } else if (songs.isEmpty()) {
            EmptyState(
                title = "“$categoryName” বিভাগে কোনো গান পাওয়া যায়নি।",
                subMessage = "অন্য নাম বেছে দেখুন অথবা নতুন গান যোগ করুন।",
                icon = categoryIcon(categoryType),
                modifier = Modifier.fillMaxSize()
            )
        } else {
            SongList(
                songs = songs,
                onSongClick = onSongClick,
                onFavoriteToggle = { song -> songViewModel.toggleFavoriteStatus(song) },
                onEraClick = onEraClick,
                onGenreClick = onGenreClick,
                showCountHeader = false
            )
        }
    }
}
