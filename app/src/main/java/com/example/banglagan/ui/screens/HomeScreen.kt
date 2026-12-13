package com.example.banglagan.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.banglagan.data.Song
import com.example.banglagan.ui.components.*
import com.example.banglagan.ui.navigation.AppDestinations
import com.example.banglagan.ui.song.SongViewModel
import com.example.banglagan.ui.song.SyncUiState
import com.example.banglagan.ui.song.resolveApiBaseUrl
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import com.example.banglagan.ui.theme.BanglaAmberText
import com.example.banglagan.ui.theme.BanglaRose
import com.example.banglagan.utils.toBanglaString

/**
 * Home mirrors the web landing page (`banglagan/src/app/page.tsx`):
 * gradient hero with quick searches, live stats, category grid,
 * featured works, prominent creators and a contribution banner.
 * Daily-pick and top creators are functional additions on top.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
    val topArtists by songViewModel.topArtists.collectAsState()

    val dailySong: Song? = remember(uiState.allSongs) {
        if (uiState.allSongs.isEmpty()) null
        else {
            val day = (System.currentTimeMillis() / 86_400_000L).toInt()
            uiState.allSongs[((day % uiState.allSongs.size) + uiState.allSongs.size) % uiState.allSongs.size]
        }
    }
    val featuredSongs = remember(uiState.allSongs, dailySong) {
        uiState.allSongs.filter { it.id != dailySong?.id }.take(5)
    }
    val artistSongCounts = remember(uiState.allSongs) {
        uiState.allSongs.mapNotNull { it.artistName?.takeIf { n -> n.isNotBlank() } }
            .groupingBy { it }.eachCount()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // ---------- Hero (web: gradient panel, pill badge, gradient title) ----------
        HeroSection(
            onBrowseSongs = { navController.navigate(AppDestinations.SONG_LIST_ROUTE) },
            onStatistics = onNavigateToStatistics,
            onContribute = onNavigateToAddSong,
            onQuickSearch = { query -> onNavigateToSearch(query, "") }
        )

        // ---------- Live statistics ----------
        SectionHeader(
            title = "এক নজরে ডেটাবেস",
            subtitle = "সংগৃহীত প্রামাণ্য তথ্যের সারসংক্ষেপ"
        )
        StatsSection(uiState = uiState, modifier = Modifier.fillMaxWidth())

        // ---------- Server sync (Neon via web API) ----------
        SectionHeader(
            title = "সার্ভার থেকে সিঙ্ক",
            subtitle = "ওয়েবের Neon ডেটাবেসের প্রামাণ্য গান লোকাল ক্যাশে আনুন",
            icon = Icons.Filled.CloudSync
        )
        ServerSyncCard(songViewModel = songViewModel)

        // ---------- Daily pick ----------
        if (dailySong != null) {
            DailySongBanner(
                song = dailySong,
                onClick = { navController.navigate(AppDestinations.songDetailRoute(dailySong.id)) },
                onFavoriteToggle = { songViewModel.toggleFavoriteStatus(dailySong) }
            )
        }

        // ---------- Categories ----------
        SectionHeader(
            title = "ক্যাটাগরি",
            subtitle = "শিল্পী, গীতিকার, সুরকার থেকে যুগ ও ঘরানা পর্যন্ত"
        )
        val amber = rememberAmberTint()
        val emerald = rememberEmeraldTint()
        val rose = rememberRoseTint()
        val primary = MaterialTheme.colorScheme.primary
        val categoryItems = listOf(
            CategoryHomeItem("গান", Icons.Filled.MusicNote, subtitle = "সকল প্রামাণ্য গানের তালিকা", tint = primary,
                onClick = { onNavigateToSearch("", "song") }),
            CategoryHomeItem("শিল্পী", Icons.Filled.Person, subtitle = "কণ্ঠশিল্পী ও স্রষ্টা প্রোফাইল", tint = amber,
                onClick = { onNavigateToArtistList() }),
            CategoryHomeItem("গীতিকার", Icons.Filled.EditNote, subtitle = "শব্দের কারিগরগণ", tint = emerald,
                onClick = { onNavigateToLyricistList() }),
            CategoryHomeItem("সুরকার", Icons.Filled.LibraryMusic, subtitle = "সুরের স্রষ্টাগণ", tint = rose,
                onClick = { onNavigateToComposerList() }),
            CategoryHomeItem("যুগ", Icons.Filled.AccessTime, subtitle = "কালানুক্রমিক বিভাজন", tint = amber,
                onClick = { onNavigateToEraList() }),
            CategoryHomeItem("ধরণ", Icons.Filled.Category, subtitle = "ঘরানা ও পর্যায়", tint = emerald,
                onClick = { onNavigateToGenreList() })
        )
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
                            subtitle = item.subtitle,
                            tint = item.tint,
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

        // ---------- Featured works ----------
        if (featuredSongs.isNotEmpty()) {
            SectionHeader(
                title = "উল্লেখযোগ্য বাংলা গান",
                subtitle = "ডেটাবেস থেকে নির্বাচিত অমর সৃষ্টিসমূহ",
                icon = Icons.Filled.MusicNote,
                actionText = "সব গান দেখুন",
                onAction = { navController.navigate(AppDestinations.SONG_LIST_ROUTE) }
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                featuredSongs.forEach { song ->
                    SongItem(
                        song = song,
                        onFavoriteToggle = { songViewModel.toggleFavoriteStatus(song) },
                        onClick = { navController.navigate(AppDestinations.songDetailRoute(song.id)) },
                        onEraClick = { era ->
                            navController.navigate(AppDestinations.songsByCategoryRoute("era", era))
                        },
                        onGenreClick = { genre ->
                            navController.navigate(AppDestinations.songsByCategoryRoute("genre", genre))
                        }
                    )
                }
            }
        }

        // ---------- Prominent creators ----------
        val creators = topArtists.take(8)
        if (creators.isNotEmpty()) {
            SectionHeader(
                title = "বাংলা সংগীতের দিকপালগণ",
                subtitle = "সবচেয়ে বেশি গান সংযুক্ত শিল্পীবৃন্দ",
                icon = Icons.Filled.Person,
                actionText = "সকল শিল্পী",
                onAction = onNavigateToArtistList
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                creators.chunked(2).forEach { rowArtists ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowArtists.forEach { artist ->
                            BanglaCard(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    navController.navigate(
                                        AppDestinations.songsByCategoryRoute("artist", artist)
                                    )
                                },
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    IconTile(
                                        icon = Icons.Filled.Person,
                                        size = 56.dp,
                                        corner = 16.dp,
                                        iconSize = 27.dp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = artist,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    val count = artistSongCounts[artist]
                                    Text(
                                        text = if (count != null) "${count.toBanglaString()}টি গান" else "শিল্পী",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (rowArtists.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // ---------- Shortcuts ----------
        SectionHeader(title = "শর্টকাট", showDivider = false)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                label = "সব গান",
                icon = Icons.Filled.List,
                tint = primary,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate(AppDestinations.SONG_LIST_ROUTE) }
            )
            QuickActionCard(
                label = "পছন্দের গান",
                icon = Icons.Filled.Favorite,
                tint = rose,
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
                tint = amber,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToAddSong() }
            )
            QuickActionCard(
                label = "পরিসংখ্যান",
                icon = Icons.Filled.Analytics,
                tint = emerald,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToStatistics() }
            )
        }

        // ---------- Contribution banner (web callout) ----------
        ContributeBanner(onContribute = onNavigateToAddSong)

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSection(
    onBrowseSongs: () -> Unit,
    onStatistics: () -> Unit,
    onContribute: () -> Unit,
    onQuickSearch: (String) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val amberText = rememberAmberTint()
    val rotation by rememberInfiniteTransition(label = "sparkle")
        .animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sparkle-rotation"
        )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.0f),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)
                    ),
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(900f, 700f)
                )
            )
            .border(1.dp, primary.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
            .padding(horizontal = 22.dp, vertical = 28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pill badge
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.10f))
                    .border(1.dp, primary.copy(alpha = 0.28f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = amberText,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = rotation }
                )
                Text(
                    text = "উন্মুক্ত বাংলা সংগীত বিশ্বকোষ ও নলেজ গ্রাফ",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = primary,
                    textAlign = TextAlign.Center
                )
            }

            GradientTitleText(
                plain = "বাংলা সংগীতের পূর্ণাঙ্গ ",
                highlighted = "জ্ঞানভাণ্ডার",
                textAlign = TextAlign.Center
            )

            Text(
                text = "গীতবিতান, নজরুল-গীতি ও লোকধারা থেকে সমকালীন মেলোডি — প্রতিটি গানের সুরকার, গীতিকার ও প্রামাণ্য ইতিহাস অন্বেষণ করুন।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onBrowseSongs,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("সকল গান ব্রাউজ করুন", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onStatistics,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, MaterialTheme.colorScheme.outline
                    )
                ) {
                    Icon(Icons.Filled.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("পরিসংখ্যান", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onContribute,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null, tint = amberText, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("তথ্য যোগ করুন", fontWeight = FontWeight.SemiBold)
                }
            }

            // Popular quick searches (functional: opens search with the query)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "জনপ্রিয় অনুসন্ধান",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3
                ) {
                    val prompts = listOf(
                        "আমার সোনার বাংলা", "একলা চলো রে", "রবীন্দ্রনাথ ঠাকুর",
                        "কাজী নজরুল ইসলাম", "হেমন্ত মুখোপাধ্যায়"
                    )
                    prompts.forEach { query ->
                        Surface(
                            onClick = { onQuickSearch(query) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = query,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailySongBanner(song: Song, onClick: () -> Unit, onFavoriteToggle: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                    )
                )
            )
            .border(1.dp, primary.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(
                icon = Icons.Filled.PlayCircle,
                size = 56.dp,
                corner = 16.dp,
                iconSize = 28.dp,
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "আজকের গান",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = BanglaAmberText
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = song.artistName?.takeIf { it.isNotBlank() }
                        ?: song.lyricist?.takeIf { it.isNotBlank() }?.let { "গীতিকার: $it" }
                        ?: song.composer?.takeIf { it.isNotBlank() }?.let { "সুরকার: $it" }
                        ?: "অজানা শিল্পী",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (song.isFavorite) "পছন্দ থেকে সরান" else "পছন্দ করুন",
                    tint = if (song.isFavorite) BanglaRose else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ContributeBanner(onContribute: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        BanglaRose.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                RoundedCornerShape(24.dp)
            )
            .padding(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = rememberAmberTint(),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "কমিউনিটি অবদান",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = rememberAmberTint()
                )
            }
            Text(
                text = "আপনার সংগ্রহে কি কোনো বাংলা গানের বিরল তথ্য আছে?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "কোনো গানের গীতিকার, সুরকার, সঠিক প্রকাশকাল বা নির্ভুল কথা যোগ করে বাংলা গানের এই উন্মুক্ত ডিজিটাল সংরক্ষণাগারকে আরও সমৃদ্ধ করতে সাহায্য করুন।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onContribute,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("তথ্য যোগ করুন", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Neon sync card: the web API (server-side Neon) is the source of truth;
 * works are cached into Room so the app keeps working offline.
 * The base URL is editable for self-hosted / local-dev servers.
 */
@Composable
private fun ServerSyncCard(songViewModel: SongViewModel) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("banglagan_prefs", android.content.Context.MODE_PRIVATE)
    }
    var baseUrlText by remember {
        mutableStateOf(prefs.getString("api_base_url", null) ?: resolveApiBaseUrl(context))
    }
    var lastSyncAt by remember { mutableLongStateOf(prefs.getLong("last_sync_at", 0L)) }
    var lastSummary by remember { mutableStateOf(prefs.getString("last_sync_summary", null)) }
    val syncState by songViewModel.syncState.collectAsState()
    val dateFormat = remember {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale("bn"))
    }

    LaunchedEffect(syncState) {
        if (syncState is SyncUiState.Success) {
            lastSyncAt = prefs.getLong("last_sync_at", 0L)
            lastSummary = prefs.getString("last_sync_summary", null)
        }
    }

    fun normalizedBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed
        else "https://$trimmed"
    }

    fun saveAndSync() {
        val normalized = normalizedBaseUrl(baseUrlText)
        if (normalized.isEmpty()) {
            prefs.edit().remove("api_base_url").apply()
            baseUrlText = resolveApiBaseUrl(context)
        } else {
            prefs.edit().putString("api_base_url", normalized).apply()
            baseUrlText = normalized
        }
        songViewModel.syncFromServer(context)
    }

    val emerald = rememberEmeraldTint()
    BanglaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = Icons.Filled.CloudSync,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 48.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    when (val state = syncState) {
                        is SyncUiState.Running -> {
                            Text(
                                "সিঙ্ক চলছে...",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (state.total > 0)
                                    "${state.fetched.toBanglaString()} / ${state.total.toBanglaString()}টি গান আনা হচ্ছে"
                                else "সার্ভার থেকে গান আনা হচ্ছে...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        is SyncUiState.Success -> {
                            Text(
                                "সিঙ্ক সম্পন্ন",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = emerald
                            )
                            Text(
                                "নতুন ${state.result.inserted.toBanglaString()}টি • আপডেট ${state.result.updated.toBanglaString()}টি গান",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        is SyncUiState.Error -> {
                            Text(
                                "সিঙ্ক হয়নি",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        SyncUiState.Idle -> {
                            Text(
                                if (lastSyncAt > 0L) "শেষ সিঙ্ক সম্পন্ন" else "এখনো সিঙ্ক করা হয়নি",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (lastSyncAt > 0L) {
                                    val whenText = dateFormat.format(Date(lastSyncAt))
                                    if (!lastSummary.isNullOrBlank()) "$whenText • $lastSummary"
                                    else whenText
                                } else "সার্ভারের প্রামাণ্য গানগুলো অফলাইন ক্যাশে আসবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            val runningState = syncState as? SyncUiState.Running
            if (runningState != null && runningState.total > 0) {
                LinearProgressIndicator(
                    progress = { runningState.fetched.toFloat() / runningState.total.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            OutlinedTextField(
                value = baseUrlText,
                onValueChange = { baseUrlText = it },
                label = { Text("সার্ভারের ঠিকানা") },
                supportingText = {
                    Text("ডিফল্ট: banglagan.vercel.app — Neon সার্ভার ওয়েব API-র পেছনে থাকে।")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                leadingIcon = {
                    Icon(
                        Icons.Filled.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )

            Button(
                onClick = { saveAndSync() },
                enabled = runningState == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (runningState != null) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text("সিঙ্ক হচ্ছে...", fontWeight = FontWeight.SemiBold)
                } else {
                    Icon(
                        Icons.Filled.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("এখনই সিঙ্ক করুন", fontWeight = FontWeight.SemiBold)
                }
            }

            Text(
                "আপনার নিজে যোগ করা গান ও পছন্দের তালিকা সিঙ্কে মুছবে না।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
