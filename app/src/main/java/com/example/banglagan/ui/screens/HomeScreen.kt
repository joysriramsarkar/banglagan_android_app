package com.example.banglagan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.banglagan.ui.components.*
import com.example.banglagan.ui.navigation.AppDestinations
import com.example.banglagan.ui.song.SongViewModel

@Composable
fun HomeScreen(
    onNavigateToSearch: (String, String) -> Unit,
    onNavigateToArtistList: () -> Unit,
    onNavigateToLyricistList: () -> Unit,
    onNavigateToComposerList: () -> Unit,
    onNavigateToEraList: () -> Unit,
    onNavigateToGenreList: () -> Unit,
    onNavigateToAddSong: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    songViewModel: SongViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val uiState by songViewModel.songUiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)
                    )
                )
            )
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "স্বাগতম!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "বাংলা গানের ভুবনে আপনাকে স্বাগতম",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        Text(
            "এক নজরে ডেটাবেস",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )
        StatsSection(uiState = uiState, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "ক্যাটাগরি",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )

        val categoryItems = listOf(
            CategoryHomeItem("গান", Icons.Filled.MusicNote, onClick = { onNavigateToSearch("", "song") }),
            CategoryHomeItem("শিল্পী", Icons.Filled.Person, onClick = { onNavigateToArtistList() }),
            CategoryHomeItem("গীতিকার", Icons.Filled.EditNote, onClick = { onNavigateToLyricistList() }),
            CategoryHomeItem("সুরকার", Icons.Filled.LibraryMusic, onClick = { onNavigateToComposerList() }),
            CategoryHomeItem("যুগ", Icons.Filled.AccessTime, onClick = { onNavigateToEraList() }),
            CategoryHomeItem("ধরণ", Icons.Filled.Category, onClick = { onNavigateToGenreList() })
        )

        // Fix Nested Scrolling Anti-pattern: Using non-lazy 2-column Grid layout with Row/Column
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            categoryItems.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        CategoryHomeButton(
                            label = item.label,
                            icon = item.icon,
                            onClick = item.onClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "শর্টকাট",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                label = "সব গান",
                icon = Icons.Filled.List,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate(AppDestinations.SONG_LIST_ROUTE) }
            )
            QuickActionCard(
                label = "পছন্দের গান",
                icon = Icons.Filled.Favorite,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate(AppDestinations.FAVORITES_ROUTE) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                label = "নতুন গান",
                icon = Icons.Filled.Add,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToAddSong() }
            )
            QuickActionCard(
                label = "পরিসংখ্যান",
                icon = Icons.Filled.Analytics,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToStatistics() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
