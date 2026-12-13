package com.example.banglagan.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.banglagan.data.Song
import com.example.banglagan.ui.components.EmptyState
import com.example.banglagan.ui.components.IconTile
import com.example.banglagan.ui.song.normalizeSearchToken
import com.example.banglagan.utils.toBanglaString

/** Which field the results are narrowed to (functional filter chips). */
enum class SearchField(val label: String) {
    ALL("সবক্ষেত্র"),
    TITLE("গানের নাম"),
    ARTIST("শিল্পী"),
    LYRICIST("গীতিকার"),
    COMPOSER("সুরকার")
}

private fun songMatchesField(song: Song, query: String, field: SearchField): Boolean {
    if (field == SearchField.ALL) return true
    val value = when (field) {
        SearchField.TITLE -> song.title
        SearchField.ARTIST -> song.artistName
        SearchField.LYRICIST -> song.lyricist
        SearchField.COMPOSER -> song.composer
        SearchField.ALL -> null
    } ?: return false
    val haystack = com.example.banglagan.utils.SearchNormalizer.normalize(value)
    return query.trim().lowercase().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .all { token -> haystack.contains(normalizeSearchToken(token)) }
}

private val POPULAR_SEARCHES = listOf(
    "আমার সোনার বাংলা", "একলা চলো রে", "রবীন্দ্রনাথ ঠাকুর",
    "কাজী নজরুল ইসলাম", "হেমন্ত মুখোপাধ্যায়"
)

/**
 * Search mirrors the web search page: header with tile icon and result
 * count, plus Android-functional extras — field filter chips and
 * persisted recent searches (saved on IME search / opening a result).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchResults: List<Song>,
    onSongClick: (Int) -> Unit,
    onFavoriteToggle: (Song) -> Unit,
    modifier: Modifier = Modifier,
    onEraClick: ((String) -> Unit)? = null,
    onGenreClick: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val prefs = remember {
        context.getSharedPreferences("banglagan_prefs", Context.MODE_PRIVATE)
    }
    var recentSearches by remember {
        mutableStateOf(
            prefs.getString("recent_searches", "")
                ?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        )
    }
    var searchField by remember { mutableStateOf(SearchField.ALL) }

    fun saveRecent(raw: String) {
        val query = raw.trim()
        if (query.length < 2) return
        val updated = (listOf(query) + recentSearches.filterNot {
            it.equals(query, ignoreCase = true)
        }).take(8)
        recentSearches = updated
        prefs.edit().putString("recent_searches", updated.joinToString("\n")).apply()
    }

    val filteredResults = remember(searchResults, searchQuery, searchField) {
        searchResults.filter { songMatchesField(it, searchQuery, searchField) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header (web search page)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon = Icons.Filled.Search, size = 52.dp, corner = 16.dp, iconSize = 26.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (searchQuery.isNotBlank()) "“${searchQuery.trim()}”-এর অনুসন্ধান ফলাফল"
                    else "গান ও শিল্পী অনুসন্ধান",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "গানের নাম, শিল্পী, গীতিকার, সুরকার, সাল বা গানের কথার লাইন দিয়ে খুঁজুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("গান, শিল্পী, গীতিকার, সুরকার খুঁজুন...") },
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
                    Icons.Filled.Search,
                    contentDescription = "খুঁজুন",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "মুছে ফেলুন")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    saveRecent(searchQuery)
                    focusManager.clearFocus()
                }
            )
        )

        // Field filter chips
        if (searchQuery.isNotBlank()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SearchField.values()) { field ->
                    val selected = searchField == field
                    FilterChip(
                        selected = selected,
                        onClick = { searchField = field },
                        label = {
                            Text(
                                field.label,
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
                        )
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when {
                searchQuery.isBlank() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        if (recentSearches.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "সাম্প্রতিক অনুসন্ধান",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    TextButton(onClick = {
                                        recentSearches = emptyList()
                                        prefs.edit().remove("recent_searches").apply()
                                    }) {
                                        Text("মুছে ফেলুন", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                // Wrap recents as rows of pills
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    recentSearches.chunked(2).forEach { chunk ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            chunk.forEach { recent ->
                                                Surface(
                                                    onClick = { onSearchQueryChange(recent) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                                    border = androidx.compose.foundation.BorderStroke(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                                    ),
                                                    modifier = Modifier.weight(1f, fill = false)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Filled.History,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            recent,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = com.example.banglagan.ui.theme.BanglaAmberText,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "জনপ্রিয় অনুসন্ধান",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                POPULAR_SEARCHES.chunked(2).forEach { chunk ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        chunk.forEach { popular ->
                                            Surface(
                                                onClick = { onSearchQueryChange(popular) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                                ),
                                                modifier = Modifier.weight(1f, fill = false)
                                            ) {
                                                Text(
                                                    popular,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        EmptyState(
                            title = "খুঁজতে উপরে লিখুন",
                            subMessage = "উদাহরণ: “একলা চলো রে”, “রবীন্দ্রনাথ”, “হেমন্ত”। একাধিক শব্দ লিখলে সব শব্দ মেলানো গান পাওয়া যাবে।",
                            icon = Icons.Filled.Search,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                searchQuery.isNotBlank() && searchResults.isEmpty() -> {
                    EmptyState(
                        title = "“${searchQuery.trim()}” এর জন্য কোনো ফলাফল পাওয়া যায়নি",
                        subMessage = "বানান পরীক্ষা করুন অথবা অন্য শব্দ ব্যবহার করুন — যেমন গানের নামের বদলে শিল্পীর নাম।",
                        icon = Icons.Filled.SearchOff,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                searchQuery.isNotBlank() && filteredResults.isEmpty() -> {
                    EmptyState(
                        title = "“${searchField.label}” ক্ষেত্রে কোনো ফলাফল নেই",
                        subMessage = "“সবক্ষেত্র” ফিল্টার বেছে নিলে সব ফলাফল দেখতে পাবেন।",
                        icon = Icons.Filled.SearchOff,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = com.example.banglagan.ui.theme.BanglaAmberText,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "মোট ${filteredResults.size.toBanglaString()}টি ফলাফল পাওয়া গেছে",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SongList(
                            songs = filteredResults,
                            onSongClick = { songId ->
                                saveRecent(searchQuery)
                                onSongClick(songId)
                            },
                            onFavoriteToggle = onFavoriteToggle,
                            onEraClick = onEraClick,
                            onGenreClick = onGenreClick,
                            showSortControls = false,
                            showCountHeader = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
