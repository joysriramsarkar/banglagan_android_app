package com.example.banglagan.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.banglagan.data.Song
import com.example.banglagan.ui.components.EmptySongListScreen
import com.example.banglagan.ui.components.LoadingScreen
import com.example.banglagan.ui.components.SongItem
import com.example.banglagan.ui.song.SongUiState
import com.example.banglagan.utils.toBanglaString

/** Sort orders offered above every song list (functional UX addition). */
enum class SongSort(val label: String) {
    TITLE("নাম অনুযায়ী"),
    YEAR_ASC("সাল: পুরনো আগে"),
    YEAR_DESC("সাল: নতুন আগে"),
    ARTIST("শিল্পী অনুযায়ী")
}

fun sortSongs(songs: List<Song>, sort: SongSort): List<Song> = when (sort) {
    SongSort.TITLE -> songs.sortedBy { it.title }
    SongSort.YEAR_ASC -> songs.sortedWith(
        compareBy<Song> { it.releaseYear ?: Int.MAX_VALUE }.thenBy { it.title }
    )
    SongSort.YEAR_DESC -> songs.sortedWith(
        compareByDescending<Song> { it.releaseYear ?: Int.MIN_VALUE }.thenBy { it.title }
    )
    SongSort.ARTIST -> songs.sortedWith(
        compareBy<Song> { it.artistName?.lowercase() ?: "\uFFFF" }.thenBy { it.title }
    )
}

@Composable
fun SongListScreen(
    uiState: SongUiState,
    onSongClick: (Int) -> Unit,
    onFavoriteToggle: (Song) -> Unit,
    modifier: Modifier = Modifier,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null,
    emptyMessage: String = "কোনো গান পাওয়া যায়নি।",
    emptySubMessage: String = "কিছু গান যোগ করুন অথবা ডাটাবেস সিঙ্ক করুন!"
) {
    if (uiState.isLoading && uiState.allSongs.isEmpty()) {
        LoadingScreen(modifier = modifier.fillMaxSize())
    } else if (uiState.allSongs.isEmpty() && !uiState.isLoading) {
        EmptySongListScreen(
            message = emptyMessage,
            subMessage = emptySubMessage,
            modifier = modifier.fillMaxSize()
        )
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
    onGenreClick: ((String) -> Unit)? = null,
    showSortControls: Boolean = true,
    showCountHeader: Boolean = true
) {
    var sort by remember { mutableStateOf(SongSort.TITLE) }
    val visibleSongs = remember(songs, sort) { sortSongs(songs, sort) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showCountHeader || showSortControls) {
            item(key = "list-header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (showCountHeader) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মোট ${visibleSongs.size.toBanglaString()}টি গান",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (visibleSongs.isNotEmpty()) {
                                Text(
                                    text = "সাজানোর জন্য চিপ বেছে নিন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                    if (showSortControls) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SongSort.values()) { option ->
                                val selected = sort == option
                                FilterChip(
                                    selected = selected,
                                    onClick = { sort = option },
                                    label = {
                                        Text(
                                            option.label,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    leadingIcon = if (selected) {
                                        {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                                        selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        itemsIndexed(items = visibleSongs, key = { _, song -> song.id }) { _, song ->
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
