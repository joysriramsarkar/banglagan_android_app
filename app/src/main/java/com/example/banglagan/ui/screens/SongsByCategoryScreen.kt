package com.example.banglagan.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.example.banglagan.data.Song
import com.example.banglagan.ui.components.LoadingScreen
import com.example.banglagan.ui.song.SongViewModel

@OptIn(ExperimentalMaterial3Api::class)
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
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(categoryType, categoryName) {
        isLoading = true
        songViewModel.loadSongsForCategory(categoryType, categoryName)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = categoryName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        if (isLoading) {
            LoadingScreen(modifier = Modifier.padding(paddingValues))
        } else if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("$categoryName ক্যাটেগরিতে কোনো গান পাওয়া যায়নি।")
            }
        } else {
            SongList(
                songs = songs,
                onSongClick = onSongClick,
                onFavoriteToggle = { song -> songViewModel.toggleFavoriteStatus(song) },
                modifier = Modifier.padding(paddingValues),
                onEraClick = onEraClick,
                onGenreClick = onGenreClick
            )
        }
    }
}
