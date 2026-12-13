package com.example.banglagan.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.banglagan.ui.song.SongUiState
import com.example.banglagan.ui.theme.BanglaAmberText
import com.example.banglagan.ui.theme.BanglaEmeraldText
import com.example.banglagan.ui.theme.BanglaRoseText
import com.example.banglagan.utils.toBanglaString

data class CategoryHomeItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val subtitle: String = "",
    val tint: Color? = null
)

/** Dark-mode friendly versions of the web stat tile colours. */
@Composable
fun rememberAmberTint(): Color =
    if (isSystemInDarkTheme()) Color(0xFFFBBF24) else BanglaAmberText

@Composable
fun rememberEmeraldTint(): Color =
    if (isSystemInDarkTheme()) Color(0xFF34D399) else BanglaEmeraldText

@Composable
fun rememberRoseTint(): Color =
    if (isSystemInDarkTheme()) Color(0xFFFB7185) else BanglaRoseText

/** Web live-statistics cards: tinted icon tile + big Bengali numeral + label. */
@Composable
fun StatsSection(uiState: SongUiState, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                StatsCard(
                    label = "মোট গান",
                    count = uiState.totalSongs,
                    icon = Icons.Filled.MusicNote,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StatsCard(
                    label = "মোট শিল্পী",
                    count = uiState.totalArtists,
                    icon = Icons.Filled.Person,
                    tint = rememberAmberTint()
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                StatsCard(
                    label = "মোট গীতিকার",
                    count = uiState.totalLyricists,
                    icon = Icons.Filled.EditNote,
                    tint = rememberEmeraldTint()
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                StatsCard(
                    label = "মোট সুরকার",
                    count = uiState.totalComposers,
                    icon = Icons.Filled.LibraryMusic,
                    tint = rememberRoseTint()
                )
            }
        }
    }
}

@Composable
fun StatsCard(
    label: String,
    count: Int,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color? = null,
    subtitle: String? = null
) {
    BanglaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                IconTile(icon = icon, tint = tint, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = count.toBanglaString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    tint: Color? = null
) {
    BanglaCard(
        modifier = modifier.height(80.dp),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconTile(
                icon = icon,
                tint = tint,
                size = 42.dp,
                corner = 12.dp,
                iconSize = 21.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

/** Web genre/category card: icon tile, bold name, muted description, footer link. */
@Composable
fun CategoryHomeButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    tint: Color? = null
) {
    val tileTint = tint ?: MaterialTheme.colorScheme.primary
    BanglaCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                IconTile(icon = icon, tint = tileTint, size = 46.dp, iconSize = 23.dp)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "অন্বেষণ করুন",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = tileTint
            )
        }
    }
}
