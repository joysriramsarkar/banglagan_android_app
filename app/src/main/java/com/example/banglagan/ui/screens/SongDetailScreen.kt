package com.example.banglagan.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglagan.data.Song
import com.example.banglagan.ui.components.*
import com.example.banglagan.ui.song.SongViewModel
import com.example.banglagan.ui.theme.BanglaAmberText
import com.example.banglagan.ui.theme.BanglaEmeraldText
import com.example.banglagan.ui.theme.BanglaRoseText
import com.example.banglagan.utils.toBanglaString

private data class Credit(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val onClick: (() -> Unit)? = null
)

/**
 * Song page mirrors the web detail (`song/[slug]/page.tsx`): gradient hero,
 * credit tiles, serif lyrics panel — plus functional actions the web gets
 * from the browser: share, copy lyrics, font-size control, audio/video
 * links, related songs and delete (backed by the existing ViewModel).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongDetailScreen(
    song: Song,
    songViewModel: SongViewModel,
    onArtistNameClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onLyricistClick: ((String) -> Unit)? = null,
    onComposerClick: ((String) -> Unit)? = null,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null,
    onRelatedSongClick: ((Int) -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val prefs = remember {
        context.getSharedPreferences("banglagan_prefs", Context.MODE_PRIVATE)
    }
    var lyricsScale by remember(song.id) {
        mutableFloatStateOf(prefs.getFloat("lyrics_scale", 1f).coerceIn(0.85f, 1.45f))
    }
    var showDeleteDialog by remember(song.id) { mutableStateOf(false) }

    val uiState by songViewModel.songUiState.collectAsState()

    // Synced songs: lazily fetch singer names, links and full public lyrics.
    LaunchedEffect(song.id, song.externalId) {
        if (!song.externalId.isNullOrBlank()) {
            songViewModel.enrichSong(context, song)
        }
    }

    val relatedSongs = remember(song, uiState.allSongs) {
        val scored = uiState.allSongs.filter { it.id != song.id }.mapNotNull { other ->
            var score = 0
            if (!song.artistName.isNullOrBlank() &&
                other.artistName.equals(song.artistName, ignoreCase = true)
            ) score++
            if (!song.genre.isNullOrBlank() && other.genre.equals(song.genre, ignoreCase = true)) score++
            if (!song.lyricist.isNullOrBlank() &&
                other.lyricist.equals(song.lyricist, ignoreCase = true)
            ) score++
            if (!song.composer.isNullOrBlank() &&
                other.composer.equals(song.composer, ignoreCase = true)
            ) score++
            if (!song.era.isNullOrBlank() && other.era.equals(song.era, ignoreCase = true)) score++
            if (score > 0) other to score else null
        }
        scored.sortedByDescending { it.second }.map { it.first }.take(6)
    }

    fun shareSong() {
        val text = buildString {
            appendLine(song.title)
            if (!song.artistName.isNullOrBlank()) appendLine("শিল্পী: ${song.artistName}")
            if (!song.lyricist.isNullOrBlank()) appendLine("গীতিকার: ${song.lyricist}")
            if (!song.composer.isNullOrBlank()) appendLine("সুরকার: ${song.composer}")
            if (song.releaseYear != null && song.releaseYear > 0) {
                appendLine("প্রকাশকাল: ${song.releaseYear.toBanglaString()}")
            }
            if (!song.lyrics.isNullOrBlank()) {
                appendLine()
                append(song.lyrics)
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, song.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "গান শেয়ার করুন"))
    }

    fun openExternal(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())))
        } catch (e: Exception) {
            Toast.makeText(context, "লিংকটি খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("গানটি মুছে ফেলবেন?") },
            text = {
                Text(
                    "“${song.title}” ডেটাবেস থেকে স্থায়ীভাবে মুছে যাবে। এই কাজটি পূর্বাবস্থায় ফেরানো যাবে না।"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        songViewModel.deleteSong(song)
                        Toast.makeText(context, "গান মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
                        onNavigateBack?.invoke()
                    }
                ) {
                    Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("বাতিল") }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ---------- Hero ----------
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                MaterialTheme.colorScheme.secondaryContainer
                            ),
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(800f, 600f)
                        )
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconTile(
                            icon = Icons.Filled.MusicNote,
                            size = 54.dp,
                            corner = 16.dp,
                            iconSize = 27.dp,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (!song.genre.isNullOrBlank()) {
                            PillBadge(
                                text = song.genre,
                                tint = BanglaAmberText,
                                onClick = song.genre?.let { g -> onGenreClick?.let { { it(g) } } }
                            )
                        }
                        if (!song.era.isNullOrBlank()) {
                            PillBadge(
                                text = song.era,
                                onClick = song.era?.let { e -> onEraClick?.let { { it(e) } } }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = {
                                    songViewModel.toggleFavoriteStatus(song)
                                    Toast.makeText(
                                        context,
                                        if (song.isFavorite) "পছন্দের তালিকা থেকে সরানো হয়েছে"
                                        else "পছন্দের তালিকায় যোগ করা হয়েছে",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Icon(
                                    imageVector = if (song.isFavorite) Icons.Filled.Favorite
                                    else Icons.Filled.FavoriteBorder,
                                    contentDescription = "ফেভারিট",
                                    tint = if (song.isFavorite) BanglaRoseText
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Before enrichment, synced songs have no performer yet —
                    // fall back to lyricist/composer credits instead of "unknown".
                    val heroArtist = song.artistName?.takeIf { it.isNotBlank() }
                    val heroFallback = listOfNotNull(
                        song.lyricist?.takeIf { it.isNotBlank() }?.let { "গীতিকার: $it" },
                        song.composer?.takeIf { it.isNotBlank() }?.let { "সুরকার: $it" }
                    ).joinToString(" • ").ifEmpty { "অজানা শিল্পী" }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = heroArtist != null) {
                                heroArtist?.let { onArtistNameClick(it.trim()) }
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (heroArtist != null) Icons.Filled.Person else Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = if (heroArtist != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = heroArtist ?: heroFallback,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (heroArtist != null) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (heroArtist != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = if (heroArtist != null)
                                TextDecoration.Underline else null
                        )
                    }

                    // Rights / verification badges (mirrors web song page)
                    val status = song.copyrightStatus?.lowercase()
                    if (status != null || song.verificationStatus == "verified") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when (status) {
                                null -> Unit
                                "public", "expired" -> PillBadge(
                                    text = "উন্মুক্ত লিরিক্স (Public Domain)",
                                    tint = BanglaEmeraldText
                                )
                                "restricted", "pending_review" -> PillBadge(
                                    text = "কপিরাইট সংরক্ষিত — প্রিভিউ",
                                    tint = BanglaAmberText
                                )
                                else -> PillBadge(text = "কপিরাইট: $status")
                            }
                            if (song.verificationStatus == "verified") {
                                PillBadge(text = "যাচাইকৃত তথ্য")
                            }
                        }
                    }
                }
            }
        }

        // ---------- Credits grid ----------
        val credits = listOfNotNull(
            song.artistName?.takeIf { it.isNotBlank() }?.let {
                Credit(Icons.Filled.Person, "শিল্পী", it) { onArtistNameClick(it.trim()) }
            },
            song.lyricist?.takeIf { it.isNotBlank() }?.let { value ->
                Credit(
                    Icons.Filled.EditNote, "গীতিকার", value,
                    onLyricistClick?.let { cb -> { cb(value.trim()) } }
                )
            },
            song.composer?.takeIf { it.isNotBlank() }?.let { value ->
                Credit(
                    Icons.Filled.LibraryMusic, "সুরকার", value,
                    onComposerClick?.let { cb -> { cb(value.trim()) } }
                )
            },
            song.albumName?.takeIf { it.isNotBlank() }?.let {
                Credit(Icons.Filled.Album, "অ্যালবাম", it)
            },
            song.era?.takeIf { it.isNotBlank() }?.let { value ->
                Credit(
                    Icons.Filled.AccessTime, "যুগ", value,
                    onEraClick?.let { cb -> { cb(value.trim()) } }
                )
            },
            song.genre?.takeIf { it.isNotBlank() }?.let { value ->
                Credit(
                    Icons.Filled.Category, "ধরণ", value,
                    onGenreClick?.let { cb -> { cb(value.trim()) } }
                )
            },
            if (song.releaseYear != null && song.releaseYear > 0) {
                Credit(
                    Icons.Filled.CalendarToday,
                    "রচনাকাল / প্রকাশ",
                    "${song.releaseYear.toBanglaString()} খ্রিষ্টাব্দ"
                )
            } else null
        )
        if (credits.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "মূল তথ্য",
                    subtitle = "গীতিকার, সুরকার ও প্রকাশকাল",
                    showDivider = false
                )
            }
            items(credits.chunked(2)) { rowCredits ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowCredits.forEach { credit ->
                        DetailRow(
                            icon = credit.icon,
                            label = credit.label,
                            value = credit.value,
                            onClick = credit.onClick.takeIf {
                                (credit.label == "শিল্পী" || credit.label == "গীতিকার" ||
                                    credit.label == "সুরকার" || credit.label == "যুগ" ||
                                    credit.label == "ধরণ") && it != null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowCredits.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // ---------- Actions: share / copy / font size / media links ----------
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { shareSong() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(7.dp))
                        Text("শেয়ার করুন", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = {
                            if (!song.lyrics.isNullOrBlank()) {
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(song.lyrics))
                                Toast.makeText(context, "গানের কথা কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "কপি করার মতো গানের কথা নেই", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(7.dp))
                        Text("কথা কপি করুন", fontWeight = FontWeight.SemiBold)
                    }
                }

                if (!song.audioUrl.isNullOrBlank() || !song.videoUrl.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!song.audioUrl.isNullOrBlank()) {
                            Button(
                                onClick = { openExternal(song.audioUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Audiotrack, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(7.dp))
                                Text("অডিও শুনুন", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (!song.videoUrl.isNullOrBlank()) {
                            Button(
                                onClick = { openExternal(song.videoUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                                Spacer(modifier = Modifier.width(7.dp))
                                Text("ভিডিও দেখুন", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.TextFields,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "লিরিক্সের অক্ষরের আকার",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                lyricsScale = (lyricsScale - 0.1f).coerceAtLeast(0.85f)
                                prefs.edit().putFloat("lyrics_scale", lyricsScale).apply()
                            },
                            modifier = Modifier.size(36.dp),
                            enabled = lyricsScale > 0.85f
                        ) {
                            Text("অ−", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = "${(lyricsScale * 100).toInt().toBanglaString()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = {
                                lyricsScale = (lyricsScale + 0.1f).coerceAtMost(1.45f)
                                prefs.edit().putFloat("lyrics_scale", lyricsScale).apply()
                            },
                            modifier = Modifier.size(36.dp),
                            enabled = lyricsScale < 1.45f
                        ) {
                            Text("অ+", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // ---------- Lyrics ----------
        item {
            SectionHeader(
                title = "গানের কথা (Lyrics)",
                icon = Icons.Filled.AutoAwesome,
                iconTint = BanglaAmberText,
                showDivider = false
            )
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(20.dp)
            ) {
                if (!song.lyrics.isNullOrBlank()) {
                    Text(
                        text = song.lyrics.trim(),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = (16f * lyricsScale).sp,
                            lineHeight = (28f * lyricsScale).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                    )
                } else {
                    Text(
                        text = "এই গানের পূর্ণাঙ্গ কথা এখনো সংযুক্ত করা হয়নি।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- Notes ----------
        if (!song.notes.isNullOrBlank()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = BanglaAmberText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            "বিশেষ তথ্য",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            song.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // ---------- Related songs ----------
        if (relatedSongs.isNotEmpty() && onRelatedSongClick != null) {
            item {
                SectionHeader(
                    title = "সম্পর্কিত গান",
                    subtitle = "একই শিল্পী, ধরণ বা যুগের অন্য গান",
                    icon = Icons.Filled.MusicNote,
                    showDivider = false
                )
            }
            items(relatedSongs, key = { it.id }) { related ->
                SongItem(
                    song = related,
                    onFavoriteToggle = { songViewModel.toggleFavoriteStatus(related) },
                    onClick = { onRelatedSongClick.invoke(related.id) },
                    onEraClick = onEraClick,
                    onGenreClick = onGenreClick
                )
            }
        }

        // ---------- Delete ----------
        item {
            TextButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    tint = BanglaRoseText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "গানটি ডেটাবেস থেকে মুছে ফেলুন",
                    color = BanglaRoseText,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
