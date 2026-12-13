package com.example.banglagan.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.banglagan.data.Song
import com.example.banglagan.ui.theme.BanglaRose
import com.example.banglagan.utils.toBanglaString

/**
 * Web song-card mirror (`song-card.tsx` / home featured works):
 * beige bordered card, bold title + year pill, credit lines with small
 * icons, and a footer row "বিস্তারিত ও লিরিক্স →".
 */
@Composable
fun SongItem(
    song: Song,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (song.releaseYear != null && song.releaseYear > 0) {
                    PillBadge(
                        text = song.releaseYear.toBanglaString(),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (song.isFavorite) Icons.Filled.Favorite
                        else Icons.Filled.FavoriteBorder,
                        contentDescription = if (song.isFavorite) "পছন্দ থেকে সরান" else "পছন্দ করুন",
                        tint = if (song.isFavorite) BanglaRose
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.padding(start = 26.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Synced songs may not carry a performer yet (filled on detail
                // enrichment) — lyricist/composer lines below still identify it.
                val artistText = song.artistName?.takeIf { it.isNotBlank() }
                if (artistText != null) {
                    CreditLine(icon = Icons.Filled.Person, text = artistText)
                } else if (song.lyricist.isNullOrBlank() && song.composer.isNullOrBlank()) {
                    CreditLine(icon = Icons.Filled.Person, text = "অজানা শিল্পী")
                }
                if (!song.lyricist.isNullOrBlank()) {
                    CreditLine(icon = Icons.Filled.EditNote, text = song.lyricist)
                }
                if (!song.composer.isNullOrBlank()) {
                    CreditLine(icon = Icons.Filled.LibraryMusic, text = song.composer)
                }
            }

            if (!song.era.isNullOrEmpty() || !song.genre.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.padding(start = 26.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val eraValue = song.era?.takeIf { it.isNotEmpty() }
                    if (eraValue != null) {
                        PillBadge(
                            text = eraValue,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onEraClick?.let { cb -> { cb(eraValue) } }
                        )
                    }
                    val genreValue = song.genre?.takeIf { it.isNotEmpty() }
                    if (genreValue != null) {
                        PillBadge(
                            text = genreValue,
                            tint = BanglaAmberTextOrPrimary(),
                            onClick = onGenreClick?.let { cb -> { cb(genreValue) } }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "বিস্তারিত ও লিরিক্স",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun BanglaAmberTextOrPrimary() =
    if (MaterialTheme.colorScheme.background == androidx.compose.ui.graphics.Color.White)
        com.example.banglagan.ui.theme.BanglaAmberText
    else
        MaterialTheme.colorScheme.tertiary

@Composable
private fun CreditLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
