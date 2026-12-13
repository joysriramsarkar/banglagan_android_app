package com.example.banglagan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.banglagan.ui.components.BanglaCard
import com.example.banglagan.ui.components.EmptyState
import com.example.banglagan.ui.components.IconTile
import com.example.banglagan.ui.components.PillBadge
import com.example.banglagan.utils.toBanglaString
import kotlinx.coroutines.flow.StateFlow

/**
 * Name-list page (artists / lyricists / composers / eras / genres) mirroring
 * the web artists page cards. Functional additions: in-list filtering
 * (essential for ~1k names) and per-name song counts when supplied.
 * The screen-level top bar comes from MainActivity, so no nested Scaffold.
 */
@Composable
fun GenericListScreen(
    title: String,
    itemsFlow: StateFlow<List<String>>,
    onItemClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    counts: Map<String, Int> = emptyMap(),
    icon: ImageVector? = null
) {
    val items by itemsFlow.collectAsState()
    var filterQuery by remember { mutableStateOf("") }

    val listIcon = icon ?: when {
        title.contains("গীতিকার") -> Icons.Filled.EditNote
        title.contains("সুরকার") -> Icons.Filled.LibraryMusic
        title.contains("যুগ") -> Icons.Filled.AccessTime
        title.contains("ধরণ") || title.contains("ঘরানা") -> Icons.Filled.Category
        else -> Icons.Filled.Person
    }
    val roleLabel = when {
        title.contains("গীতিকার") -> "গীতিকার"
        title.contains("সুরকার") -> "সুরকার"
        title.contains("যুগ") -> "যুগ"
        title.contains("ধরণ") || title.contains("ঘরানা") -> "সংগীত ধারা"
        else -> "শিল্পী"
    }

    val filteredItems = remember(items, filterQuery) {
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) items else items.filter { it.lowercase().contains(q) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = filterQuery,
            onValueChange = { filterQuery = it },
            placeholder = { Text("নাম দিয়ে ফিল্টার করুন...") },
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
                    contentDescription = "ফিল্টার করুন",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (filterQuery.isNotEmpty()) {
                    IconButton(onClick = { filterQuery = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "মুছে ফেলুন")
                    }
                }
            },
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (filterQuery.isBlank()) "মোট ${items.size.toBanglaString()}টি"
                else "${filteredItems.size.toBanglaString()}টি দেখানো হচ্ছে (মোট ${items.size.toBanglaString()}টি)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            PillBadge(text = roleLabel)
        }

        if (items.isEmpty()) {
            EmptyState(
                title = "কোনো $title পাওয়া যায়নি।",
                subMessage = "ডেটাবেসে গান যোগ করলে এখানে নাম দেখা যাবে।",
                icon = listIcon,
                modifier = Modifier.fillMaxSize()
            )
        } else if (filteredItems.isEmpty()) {
            EmptyState(
                title = "“${filterQuery.trim()}” নামে কেউ পাওয়া যায়নি",
                subMessage = "অন্য বানান দিয়ে চেষ্টা করুন অথবা ফিল্টার মুছে ফেলুন।",
                icon = Icons.Filled.SearchOff,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredItems, key = { it }) { item ->
                    val count = counts[item]
                    BanglaCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onItemClick(item) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconTile(icon = listIcon, size = 48.dp)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (count != null) "${count.toBanglaString()}টি গান সংযুক্ত"
                                    else roleLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            if (count != null) {
                                PillBadge(text = "${count.toBanglaString()}টি")
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
