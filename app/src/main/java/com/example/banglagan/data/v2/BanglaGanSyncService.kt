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
 *   never create duplicates; duplicate ids inside one payload are skipped.
 * - Local-only songs (no externalId: seeds + user-added) are never touched.
 * - Favorites and user-entered notes/lyrics are preserved on update.
 * - Matching uses a light projection ([SyncedSongRef]) so full lyric texts
 *   are loaded only for the rare rows whose local text must be preserved.
 * - Writes are batched in chunks (one DAO transaction per chunk).
 * - The bulk API only carries a lyrics *preview* (first lines), so synced
 *   songs are flagged in notes until [applyEnrichment] loads the full text.
 */
class BanglaGanSyncService(private val repository: SongRepository) {

    companion object {
        const val PREVIEW_NOTE = "সার্ভার থেকে গানের কথার প্রিভিউ দেখানো হচ্ছে (প্রথম কয়েক লাইন)。"
        private const val CHUNK_SIZE = 250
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
            externalId = work.id.takeIf { it.isNotBlank() },
            copyrightStatus = work.copyright_status,
            verificationStatus = work.verification_status
        )
    }

    /** Bulk-sync fetched works into Room. Safe to run repeatedly. */
    suspend fun syncWorks(works: List<WorkDto>): SyncResult = withContext(Dispatchers.IO) {
        if (works.isEmpty()) return@withContext SyncResult()

        val refsByExternalId = repository.getSyncedSongRefs()
            .associateBy { it.externalId }

        val seenIds = mutableSetOf<String>()
        val toInsert = mutableListOf<Song>()
        val toUpdate = mutableListOf<Song>()
        var inserted = 0
        var updated = 0
        var skipped = 0

        suspend fun flush() {
            if (toInsert.isNotEmpty()) {
                repository.insertMultipleSongs(toInsert)
                toInsert.clear()
            }
            if (toUpdate.isNotEmpty()) {
                repository.updateSongs(toUpdate)
                toUpdate.clear()
            }
        }

        for (work in works) {
            // Idempotency: blank fields and duplicate ids in one payload.
            if (work.id.isBlank() || work.title_bn.isBlank() || !seenIds.add(work.id)) {
                skipped++
                continue
            }
            val mapped = mapWorkToSong(work)
            val ref = refsByExternalId[work.id]
            if (ref == null) {
                toInsert += mapped
                inserted++
                if (toInsert.size >= CHUNK_SIZE) flush()
            } else {
                // Preserve richer local lyrics: the bulk payload carries only
                // a preview, an enriched row may hold the full text.
                val mappedLyrics = mapped.lyrics?.takeIf { it.isNotBlank() }
                val preserveLocalLyrics = mappedLyrics == null ||
                    ref.lyricsLength > mappedLyrics.length
                val mergedLyrics = if (preserveLocalLyrics) {
                    repository.getSongByIdOnce(ref.id)?.lyrics ?: mappedLyrics
                } else {
                    mappedLyrics
                }
                val mergedNotes = when {
                    mapped.notes.isNullOrBlank() -> ref.notes
                    ref.notes.isNullOrBlank() -> mapped.notes
                    preserveLocalLyrics && mappedLyrics != null &&
                        ref.lyricsLength > mappedLyrics.length ->
                        mapped.notes.replace(PREVIEW_NOTE, "").trim(' ', '•', ',')
                            .takeIf { it.isNotBlank() } ?: ref.notes
                    else -> mapped.notes
                }
                toUpdate += mapped.copy(
                    id = ref.id,
                    isFavorite = ref.isFavorite,
                    // Singer name arrives via enrichment — don't wipe it.
                    artistName = mapped.artistName ?: ref.artistName,
                    lyrics = mergedLyrics,
                    notes = mergedNotes,
                    audioUrl = mapped.audioUrl ?: ref.audioUrl,
                    videoUrl = mapped.videoUrl ?: ref.videoUrl
                )
                updated++
                if (toUpdate.size >= CHUNK_SIZE) flush()
            }
        }
        flush()
        SyncResult(inserted = inserted, updated = updated, skipped = skipped)
    }

    /**
     * Pure merge of server detail fields into a local row. Extracted from
     * [applyEnrichment] so the policy is unit-testable without a database.
     */
    fun mergeEnrichment(existing: Song, enriched: EnrichedWork): Song {
        val incomingLyrics = enriched.lyricsText?.trim()?.takeIf { it.isNotEmpty() }
        val lyricsLonger = incomingLyrics != null &&
            incomingLyrics.length > (existing.lyrics?.length ?: 0)
        val newLyrics = when {
            incomingLyrics == null -> existing.lyrics
            lyricsLonger -> incomingLyrics
            existing.lyrics.isNullOrBlank() -> incomingLyrics
            else -> existing.lyrics
        }
        val newNotes = when {
            !enriched.lyricsIsPreview && lyricsLonger &&
                existing.notes?.contains(PREVIEW_NOTE) == true ->
                existing.notes.replace(PREVIEW_NOTE, "").trim(' ', '•', ',')
                    .takeIf { it.isNotBlank() }
            else -> existing.notes
        }
        return existing.copy(
            artistName = enriched.artistNames?.takeIf { it.isNotBlank() } ?: existing.artistName,
            audioUrl = enriched.audioUrl?.takeIf { it.isNotBlank() } ?: existing.audioUrl,
            videoUrl = enriched.videoUrl?.takeIf { it.isNotBlank() } ?: existing.videoUrl,
            lyrics = newLyrics,
            notes = newNotes,
            copyrightStatus = enriched.copyrightStatus?.takeIf { it.isNotBlank() }
                ?: existing.copyrightStatus
        )
    }

    /**
     * Apply per-work detail (singer names, official links, full lyrics) to an
     * already-synced song. Returns true when the local row changed.
     */
    suspend fun applyEnrichment(existing: Song, enriched: EnrichedWork): Boolean =
        withContext(Dispatchers.IO) {
            val updated = mergeEnrichment(existing, enriched)
            if (updated == existing) {
                false
            } else {
                repository.updateSong(updated)
                true
            }
        }
}
