package com.example.banglagan.data.v2

import com.example.banglagan.data.Song
import com.example.banglagan.data.SongRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SyncResult(
    val inserted: Int = 0,
    val updated: Int = 0,
    val skipped: Int = 0
) {
    val total: Int get() = inserted + updated + skipped
}

/**
 * Synchronizes Gandatabase V2 canonical works (from the web API, backed by
 * Neon) into the local Room database.
 *
 * Rules:
 * - Matched by `externalId` (the V2 work id, e.g. WORK000001) — re-syncs
 *   never create duplicates.
 * - Local-only songs (no externalId: seeds + user-added) are never touched.
 * - Favorites and user-entered notes/lyrics are preserved on update.
 * - The bulk API only carries a lyrics *preview* (first lines), so synced
 *   songs are flagged in notes until [applyEnrichment] loads the full text.
 */
class BanglaGanSyncService(private val repository: SongRepository) {

    companion object {
        const val PREVIEW_NOTE = "সার্ভার থেকে গানের কথার প্রিভিউ দেখানো হচ্ছে (প্রথম কয়েক লাইন)।"
    }

    /**
     * Converts a V2 WorkDto into a Room Song entity for local caching.
     * Performer (singer) names are not part of the bulk work payload, so
     * `artistName` stays null here and is filled by [applyEnrichment].
     */
    fun mapWorkToSong(work: WorkDto): Song {
        val noteParts = mutableListOf<String>()
        work.parjaay_category?.let { noteParts += "পর্যায়: $it" }
        if (work.subjects.isNotEmpty()) {
            noteParts += "বিষয়: ${work.subjects.take(4).joinToString(", ")}"
        }
        if (!work.lyrics_preview.isNullOrBlank()) noteParts += PREVIEW_NOTE

        return Song(
            id = 0,
            title = work.title_bn,
            artistName = null,
            albumName = null,
            lyricist = work.lyricist_name,
            composer = work.composer_name,
            era = work.subtype,
            genre = work.genre.firstOrNull() ?: work.subtype,
            releaseYear = work.year,
            lyrics = work.lyrics_preview,
            isFavorite = false,
            audioUrl = null,
            videoUrl = null,
            notes = noteParts.joinToString(" • ").takeIf { it.isNotBlank() },
            externalId = work.id.takeIf { it.isNotBlank() }
        )
    }

    /** Bulk-sync fetched works into Room. Safe to run repeatedly. */
    suspend fun syncWorks(works: List<WorkDto>): SyncResult = withContext(Dispatchers.IO) {
        if (works.isEmpty()) return@withContext SyncResult()

        val existingByExternalId = repository.getSyncedSongs()
            .mapNotNull { song -> song.externalId?.let { it to song } }
            .toMap()

        val toInsert = mutableListOf<Song>()
        var updated = 0
        var skipped = 0

        for (work in works) {
            if (work.id.isBlank() || work.title_bn.isBlank()) {
                skipped++
                continue
            }
            val mapped = mapWorkToSong(work)
            val existing = existingByExternalId[work.id]
            if (existing == null) {
                toInsert += mapped
            } else {
                // Preserve richer local lyrics (full text from enrichment must
                // not regress to the bulk payload's 3-line preview on re-sync).
                val mergedLyrics = when {
                    mapped.lyrics.isNullOrBlank() -> existing.lyrics
                    (existing.lyrics?.length ?: 0) > mapped.lyrics.length -> existing.lyrics
                    else -> mapped.lyrics
                }
                val mergedNotes = when {
                    mapped.notes.isNullOrBlank() -> existing.notes
                    existing.notes.isNullOrBlank() -> mapped.notes
                    mergedLyrics == existing.lyrics &&
                        mapped.lyrics != null &&
                        (existing.lyrics?.length ?: 0) > mapped.lyrics.length ->
                        // Local full lyrics win: drop the preview flag, keep the rest.
                        mapped.notes.replace(PREVIEW_NOTE, "").trim(' ', '•', ',')
                            .takeIf { it.isNotBlank() } ?: existing.notes
                    else -> mapped.notes
                }
                repository.updateSong(
                    mapped.copy(
                        id = existing.id,
                        isFavorite = existing.isFavorite,
                        // Singer name arrives via enrichment — don't wipe it.
                        artistName = mapped.artistName ?: existing.artistName,
                        lyrics = mergedLyrics,
                        notes = mergedNotes,
                        audioUrl = mapped.audioUrl ?: existing.audioUrl,
                        videoUrl = mapped.videoUrl ?: existing.videoUrl
                    )
                )
                updated++
            }
        }

        if (toInsert.isNotEmpty()) {
            repository.insertMultipleSongs(toInsert)
        }
        SyncResult(inserted = toInsert.size, updated = updated, skipped = skipped)
    }

    /**
     * Apply per-work detail (singer names, official links, full lyrics) to an
     * already-synced song. Returns true when the local row changed.
     */
    suspend fun applyEnrichment(existing: Song, enriched: EnrichedWork): Boolean =
        withContext(Dispatchers.IO) {
            val incomingLyrics = enriched.lyricsText?.trim()?.takeIf { it.isNotEmpty() }
            val lyricsLonger = incomingLyrics != null &&
                incomingLyrics.length > (existing.lyrics?.length ?: 0)
            val newLyrics = when {
                incomingLyrics == null -> existing.lyrics
                lyricsLonger -> incomingLyrics
                // Same text but now known to be the full version: keep text,
                // only the preview note below is dropped.
                existing.lyrics.isNullOrBlank() -> incomingLyrics
                else -> existing.lyrics
            }
            val newNotes = when {
                !enriched.lyricsIsPreview && lyricsLonger &&
                    existing.notes?.contains(PREVIEW_NOTE) == true ->
                    existing.notes.replace(PREVIEW_NOTE, "").trim(' ', '•', ',').takeIf { it.isNotBlank() }
                else -> existing.notes
            }
            val updated = existing.copy(
                artistName = enriched.artistNames?.takeIf { it.isNotBlank() } ?: existing.artistName,
                audioUrl = enriched.audioUrl?.takeIf { it.isNotBlank() } ?: existing.audioUrl,
                videoUrl = enriched.videoUrl?.takeIf { it.isNotBlank() } ?: existing.videoUrl,
                lyrics = newLyrics,
                notes = newNotes
            )
            if (updated == existing) {
                false
            } else {
                repository.updateSong(updated)
                true
            }
        }
}
