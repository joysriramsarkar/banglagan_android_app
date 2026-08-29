package com.example.banglagan.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.banglagan.data.Song
import com.example.banglagan.ui.components.EmptySongListScreen
import com.example.banglagan.ui.components.LoadingScreen
import com.example.banglagan.ui.components.SongItem
import com.example.banglagan.ui.song.SongUiState

@Composable
fun SongListScreen(
    uiState: SongUiState,
    onSongClick: (Int) -> Unit,
    onFavoriteToggle: (Song) -> Unit,
    modifier: Modifier = Modifier,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null
) {
    if (uiState.isLoading && uiState.allSongs.isEmpty()) {
        LoadingScreen(modifier = modifier.fillMaxSize())
    } else if (uiState.allSongs.isEmpty() && !uiState.isLoading) {
        EmptySongListScreen(modifier = modifier.fillMaxSize())
    } else {
        SongList(
            songs = uiState.allSongs,
            onSongClick = onSongClick,
            onFavoriteToggle = onFavoriteToggle,
            modifier = modifier,
            onEraClick = onEraClick,
            onGenreClick = onGenreClick
        )
    }
}

@Composable
fun SongList(
    songs: List<Song>,
    onSongClick: (Int) -> Unit,
    onFavoriteToggle: (Song) -> Unit,
    modifier: Modifier = Modifier,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = songs, key = { song -> song.id }) { song ->
            SongItem(
                song = song,
                onFavoriteToggle = { onFavoriteToggle(song) },
                onClick = { onSongClick(song.id) },
                onEraClick = onEraClick,
                onGenreClick = onGenreClick
            )
        }
    }
}
