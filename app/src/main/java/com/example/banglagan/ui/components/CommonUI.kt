package com.example.banglagan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.banglagan.ui.theme.BanglaRoseText

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconTile(
            icon = Icons.Filled.MusicNote,
            size = 72.dp,
            corner = 20.dp,
            iconSize = 34.dp
        )
        Spacer(modifier = Modifier.height(20.dp))
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "লোড হচ্ছে...",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EmptySongListScreen(
    message: String = "কোনো গান পাওয়া যায়নি।",
    subMessage: String = "কিছু গান যোগ করুন অথবা ডাটাবেস সিঙ্ক করুন!",
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.MusicNote
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconTile(icon = icon, size = 80.dp, corner = 24.dp, iconSize = 38.dp)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    subMessage: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.SearchOff,
    tint: Color? = null
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconTile(
            icon = icon,
            tint = tint,
            size = 72.dp,
            corner = 20.dp,
            iconSize = 34.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (!subMessage.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorScreen(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconTile(
            icon = Icons.Filled.ErrorOutline,
            tint = BanglaRoseText,
            size = 72.dp,
            corner = 20.dp,
            iconSize = 34.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "একটি সমস্যা হয়েছে",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Credit tile from the web song page: tinted icon box on the left,
 * small muted label above a semibold value. Optionally clickable
 * (used for artist / lyricist / composer credits).
 */
@Composable
fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: (() -> Unit)? = null
) {
    if (!value.isNullOrEmpty()) {
        val tileTint = tint ?: MaterialTheme.colorScheme.primary
        var rowModifier = modifier.clip(RoundedCornerShape(14.dp))
        if (onClick != null) {
            rowModifier = rowModifier.clickable { onClick() }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = rowModifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    RoundedCornerShape(14.dp)
                )
                .padding(12.dp)
        ) {
            IconTile(
                icon = icon,
                tint = tileTint,
                size = 42.dp,
                corner = 12.dp,
                iconSize = 21.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (onClick != null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )
            }
        }
    }
}
