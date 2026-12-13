package com.example.banglagan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.banglagan.ui.components.BanglaCard
import com.example.banglagan.ui.components.IconTile
import com.example.banglagan.ui.components.SectionHeader
import com.example.banglagan.ui.components.rememberAmberTint
import com.example.banglagan.ui.components.rememberEmeraldTint
import com.example.banglagan.ui.components.rememberRoseTint
import com.example.banglagan.ui.song.SongUiState
import com.example.banglagan.ui.song.SongViewModel
import com.example.banglagan.utils.toBanglaString

/**
 * Statistics with real per-name counts computed from the loaded songs
 * (the old screen listed names without numbers). Rows are tappable
 * into the category song lists. No nested top bar (MainActivity owns it).
 */
@Composable
fun StatisticsScreen(
    songViewModel: SongViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onArtistClick: ((String) -> Unit)? = null,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null
) {
    val uiState by songViewModel.songUiState.collectAsState()

    val topArtists = remember(uiState.allSongs) {
        uiState.allSongs.mapNotNull { it.artistName?.takeIf { n -> n.isNotBlank() } }
            .groupingBy { it }.eachCount().entries
            .sortedByDescending { it.value }.take(10)
    }
    val eraCounts = remember(uiState.allSongs) {
        uiState.allSongs.mapNotNull { it.era?.takeIf { n -> n.isNotBlank() } }
            .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
    }
    val genreCounts = remember(uiState.allSongs) {
        uiState.allSongs.mapNotNull { it.genre?.takeIf { n -> n.isNotBlank() } }
            .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(icon = Icons.Filled.Analytics, size = 52.dp, corner = 16.dp, iconSize = 26.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        "সংগ্রহের পরিসংখ্যান",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "ডেটাবেসের গান, শিল্পী ও ধারার হিসাব",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { StatsOverviewCard(uiState = uiState) }

        if (topArtists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "শীর্ষ ১০ জন শিল্পী",
                    subtitle = "সবচেয়ে বেশি গান সংযুক্ত শিল্পীবৃন্দ",
                    icon = Icons.Filled.Person,
                    iconTint = rememberAmberTint(),
                    showDivider = false
                )
            }
            val maxArtist = topArtists.maxOf { it.value }.coerceAtLeast(1)
            itemsIndexed(topArtists, key = { _, e -> e.key }) { index, entry ->
                CountRow(
                    icon = Icons.Filled.Person,
                    name = entry.key,
                    count = entry.value,
                    maxCount = maxArtist,
                    rank = index + 1,
                    tint = if (index == 0) rememberAmberTint() else MaterialTheme.colorScheme.primary,
                    onClick = onArtistClick?.let { { it(entry.key) } }
                )
            }
        }

        if (eraCounts.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "যুগভিত্তিক বিভাজন",
                    subtitle = "কোন যুগের কয়টি গান আছে",
                    icon = Icons.Filled.AccessTime,
                    showDivider = false
                )
            }
            val maxEra = eraCounts.maxOf { it.value }.coerceAtLeast(1)
            items(eraCounts, key = { "era-${it.key}" }) { entry ->
                CountRow(
                    icon = Icons.Filled.AccessTime,
                    name = entry.key,
                    count = entry.value,
                    maxCount = maxEra,
                    tint = rememberAmberTint(),
                    onClick = onEraClick?.let { { it(entry.key) } }
                )
            }
        }

        if (genreCounts.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "ধরণভিত্তিক বিভাজন",
                    subtitle = "ঘরানা অনুযায়ী গানের সংখ্যা",
                    icon = Icons.Filled.Category,
                    showDivider = false
                )
            }
            val maxGenre = genreCounts.maxOf { it.value }.coerceAtLeast(1)
            items(genreCounts, key = { "genre-${it.key}" }) { entry ->
                CountRow(
                    icon = Icons.Filled.Category,
                    name = entry.key,
                    count = entry.value,
                    maxCount = maxGenre,
                    tint = rememberEmeraldTint(),
                    onClick = onGenreClick?.let { { it(entry.key) } }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun CountRow(
    icon: ImageVector,
    name: String,
    count: Int,
    maxCount: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    rank: Int? = null,
    onClick: (() -> Unit)? = null
) {
    BanglaCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (rank != null) {
                    val rankBg = when (rank) {
                        1 -> MaterialTheme.colorScheme.tertiaryContainer
                        2, 3 -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val rankText = when (rank) {
                        1 -> rememberAmberTint()
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(rankBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            rank.toBanglaString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = rankText
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                } else {
                    IconTile(icon = icon, tint = tint, size = 42.dp, corner = 12.dp, iconSize = 21.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "${count.toBanglaString()}টি গান",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            val fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.04f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(RoundedCornerShape(50))
                        .background(tint.copy(alpha = 0.85f))
                )
            }
        }
    }
}

@Composable
fun StatsOverviewCard(uiState: SongUiState) {
    BanglaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                "সংগ্রহের সারসংক্ষেপ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem("মোট গান", uiState.totalSongs, Icons.Filled.MusicNote, MaterialTheme.colorScheme.primary)
                StatItem("মোট শিল্পী", uiState.totalArtists, Icons.Filled.Person, rememberAmberTint())
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem("মোট গীতিকার", uiState.totalLyricists, Icons.Filled.EditNote, rememberEmeraldTint())
                StatItem("মোট সুরকার", uiState.totalComposers, Icons.Filled.LibraryMusic, rememberRoseTint())
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem("মোট যুগ", uiState.totalEras, Icons.Filled.AccessTime, rememberAmberTint())
                StatItem("মোট ধরণ", uiState.totalGenres, Icons.Filled.Category, rememberEmeraldTint())
            }
        }
    }
}

@Composable
fun StatItem(
    label: String,
    count: Int,
    icon: ImageVector? = null,
    tint: Color? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (icon != null) {
            IconTile(icon = icon, tint = tint, size = 44.dp, corner = 13.dp, iconSize = 22.dp)
            Spacer(modifier = Modifier.height(8.dp))
        }
        Text(
            text = count.toBanglaString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = tint ?: MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
