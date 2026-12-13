package com.example.banglagan.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.banglagan.ui.components.IconTile
import com.example.banglagan.ui.components.rememberAmberTint
import com.example.banglagan.ui.song.normalizeSearchToken
import com.example.banglagan.ui.song.SongViewModel

/**
 * Add-song form: grouped sections, duplicate warning, Bengali-digit year
 * handling (১৯০৫ -> 1905), success feedback and "add another" flow.
 * No nested top bar (MainActivity owns the screen title/back).
 */
@Composable
fun AddSongScreen(
    songViewModel: SongViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var artistName by remember { mutableStateOf("") }
    var albumName by remember { mutableStateOf("") }
    var lyricist by remember { mutableStateOf("") }
    var composer by remember { mutableStateOf("") }
    var era by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var releaseYear by remember { mutableStateOf("") }
    var lyrics by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var audioUrl by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }

    val uiState by songViewModel.songUiState.collectAsState()
    val isDuplicate = remember(title, artistName, uiState.allSongs) {
        val t = title.trim()
        t.isNotEmpty() && uiState.allSongs.any { existing ->
            existing.title.trim().equals(t, ignoreCase = true) &&
                (artistName.isBlank() ||
                    existing.artistName.isNullOrBlank() ||
                    existing.artistName.trim().equals(artistName.trim(), ignoreCase = true))
        }
    }

    fun resetForm() {
        title = ""; artistName = ""; albumName = ""; lyricist = ""; composer = ""
        era = ""; genre = ""; releaseYear = ""; lyrics = ""; notes = ""
        audioUrl = ""; videoUrl = ""
    }

    fun saveSong() {
        if (title.isBlank()) return
        songViewModel.addSong(
            title = title.trim(),
            artistName = artistName.trim().takeIf { it.isNotEmpty() },
            albumName = albumName.trim().takeIf { it.isNotEmpty() },
            lyricist = lyricist.trim().takeIf { it.isNotEmpty() },
            composer = composer.trim().takeIf { it.isNotEmpty() },
            era = era.trim().takeIf { it.isNotEmpty() },
            genre = genre.trim().takeIf { it.isNotEmpty() },
            // Bengali digits typed by the user must parse too (১৯০৫ -> 1905)
            releaseYear = normalizeSearchToken(releaseYear.trim()).toIntOrNull(),
            lyrics = lyrics.trim().takeIf { it.isNotEmpty() },
            notes = notes.trim().takeIf { it.isNotEmpty() },
            audioUrl = audioUrl.trim().takeIf { it.isNotEmpty() },
            videoUrl = videoUrl.trim().takeIf { it.isNotEmpty() }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon = Icons.Filled.AddCircle, size = 52.dp, corner = 16.dp, iconSize = 26.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    "নতুন গান যোগ করুন",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "গানের নাম অবশ্যই দিন, বাকি ঘর জানা থাকলে পূরণ করুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isDuplicate) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = rememberAmberTint(),
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    "এই গান আগেই ডেটাবেসে আছে বলে মনে হচ্ছে। তবুও যোগ করতে চাইলে নিচের বোতামে চাপ দিন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        FormSectionTitle("মূল তথ্য")
        SongTextField(title, { title = it }, "গানের নাম *", Icons.Filled.MusicNote,
            supporting = "বাধ্যতামূলক ঘর")
        SongTextField(artistName, { artistName = it }, "শিল্পীর নাম", Icons.Filled.Person)
        SongTextField(albumName, { albumName = it }, "অ্যালবামের নাম", Icons.Filled.Album)

        FormSectionTitle("সৃষ্টি, যুগ ও ধারা")
        SongTextField(lyricist, { lyricist = it }, "গীতিকার", Icons.Filled.EditNote)
        SongTextField(composer, { composer = it }, "সুরকার", Icons.Filled.LibraryMusic)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SongTextField(era, { era = it }, "যুগ", Icons.Filled.AccessTime,
                modifier = Modifier.weight(1f))
            SongTextField(genre, { genre = it }, "ধরণ", Icons.Filled.Category,
                modifier = Modifier.weight(1f))
        }
        SongTextField(
            releaseYear, { releaseYear = it }, "প্রকাশের বছর", Icons.Filled.CalendarToday,
            supporting = "যেমন: ১৯০৫ অথবা 1905",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        FormSectionTitle("লিংক ও গানের কথা")
        SongTextField(
            audioUrl, { audioUrl = it }, "অডিও লিংক", Icons.Filled.Link,
            supporting = "YouTube / Spotify ইত্যাদির লিংক (থাকলে)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )
        SongTextField(
            videoUrl, { videoUrl = it }, "ভিডিও লিংক", Icons.Filled.PlayCircle,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )
        SongTextField(lyrics, { lyrics = it }, "গানের কথা", Icons.Filled.MenuBook, minLines = 4)
        SongTextField(notes, { notes = it }, "বিশেষ তথ্য", Icons.Filled.Info, minLines = 3)

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = {
                saveSong()
                Toast.makeText(context, "গানটি ডেটাবেসে যোগ করা হয়েছে", Toast.LENGTH_SHORT).show()
                onNavigateBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = title.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("গান যোগ করুন", fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onNavigateBack) {
                Text("বাতিল করুন", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = {
                    saveSong()
                    Toast.makeText(context, "গানটি যোগ করা হয়েছে — আরেকটি লিখুন", Toast.LENGTH_SHORT).show()
                    resetForm()
                },
                shape = RoundedCornerShape(14.dp),
                enabled = title.isNotBlank()
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("সংরক্ষণ করে আরেকটি যোগ করুন", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun FormSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun SongTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    supporting: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        supportingText = supporting?.let { { Text(it) } },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        },
        minLines = minLines,
        keyboardOptions = keyboardOptions
    )
}
