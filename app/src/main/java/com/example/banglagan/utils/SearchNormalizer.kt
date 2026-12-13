package com.example.banglagan.utils

import com.example.banglagan.data.Song
import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * Bengali-aware search normalization + relevance-ranked matching.
 *
 * Normalization (applied to BOTH the query and stored fields at search
 * time, so no schema change is needed):
 * - Unicode NFC — composed/decomposed spellings (e.g. য় vs য+় nukta,
 *   ড়/ঢ়) fold to one canonical form;
 * - Bengali digits -> ASCII (১৯০৫ matches year 1905 both ways);
 * - zero-width joiner/non-joiner and BOM removed;
 * - lowercasing (English/roman input), punctuation -> spaces,
 *   whitespace collapsed.
 *
 * Matching is token-AND (every token must hit some field), scored by
 * field (title > artist > lyricist/composer > year > genre/era/album >
 * notes > lyrics) with a small edit-distance fuzzy fallback for typos
 * in longer tokens.
 */
object SearchNormalizer {

    // \p{M} keeps Bengali vowel signs/conjunct marks (কারচিহ্ন) intact —
    // without it "সাল" would be mangled to "স ল".
    private val punctuation = Regex("[^\\p{L}\\p{M}\\p{N}]+")

    fun normalize(text: String?): String {
        if (text.isNullOrEmpty()) return ""
        var s = Normalizer.normalize(text, Normalizer.Form.NFC)
        s = s.replace("\u200B", "").replace("\u200C", "").replace("\u200D", "").replace("\uFEFF", "")
        s = buildString(s.length) {
            for (ch in s) {
                append(
                    when (ch) {
                        '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                        '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                        else -> ch
                    }
                )
            }
        }
        s = s.lowercase(Locale.ROOT)
        s = punctuation.replace(s, " ").trim()
        return s.split(' ').filter { it.isNotEmpty() }.joinToString(" ")
    }

    fun tokenize(query: String): List<String> =
        normalize(query).split(' ').filter { it.isNotEmpty() }

    /** True when the Levenshtein distance between [a] and [b] is <= [max]. */
    fun editDistanceAtMost(a: String, b: String, max: Int): Boolean {
        if (abs(a.length - b.length) > max) return false
        var prev = IntArray(b.length + 1) { it }
        var cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            var rowMin = cur[0]
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
                rowMin = min(rowMin, cur[j])
            }
            if (rowMin > max) return false
            val tmp = prev; prev = cur; cur = tmp
        }
        return prev[b.length] <= max
    }

    private fun fuzzyMatchesWord(token: String, normalizedField: String): Boolean {
        if (token.length < 4 || normalizedField.isEmpty()) return false
        val maxDist = if (token.length >= 8) 2 else 1
        return normalizedField.split(' ').any { word ->
            abs(word.length - token.length) <= maxDist &&
                editDistanceAtMost(token, word, maxDist)
        }
    }

    private fun fieldScore(
        token: String,
        containsScore: Int,
        fuzzyScore: Int,
        field: String
    ): Int = when {
        field.isEmpty() -> 0
        field.contains(token) -> containsScore
        fuzzyMatchesWord(token, field) -> fuzzyScore
        else -> 0
    }

    /**
     * Search [songs] for [rawQuery] (all tokens must match somewhere),
     * ranked by relevance. Lyrics text is normalized lazily, only for
     * songs/tokens that no other field matched.
     */
    fun searchSongs(songs: List<Song>, rawQuery: String): List<Song> {
        val tokens = tokenize(rawQuery)
        if (tokens.isEmpty()) return emptyList()

        val scored = songs.mapNotNull { song ->
            val title = normalize(song.title)
            val artist = normalize(song.artistName)
            val lyricist = normalize(song.lyricist)
            val composer = normalize(song.composer)
            val album = normalize(song.albumName)
            val genre = normalize(song.genre)
            val era = normalize(song.era)
            val notes = normalize(song.notes)
            val year = song.releaseYear?.toString() ?: ""
            var lyricsField: String? = null

            var total = 0
            for (token in tokens) {
                var best = when {
                    title == token -> 120
                    title.startsWith(token) -> 80
                    title.contains(token) -> 50
                    fuzzyMatchesWord(token, title) -> 30
                    else -> 0
                }
                best = maxOf(best, fieldScore(token, 35, 20, artist))
                best = maxOf(best, fieldScore(token, 25, 15, lyricist))
                best = maxOf(best, fieldScore(token, 25, 15, composer))
                if (year == token) best = maxOf(best, 30)
                best = maxOf(best, fieldScore(token, 15, 0, genre))
                best = maxOf(best, fieldScore(token, 15, 0, era))
                best = maxOf(best, fieldScore(token, 15, 0, album))
                best = maxOf(best, fieldScore(token, 8, 0, notes))
                if (best == 0) {
                    val lyrics = lyricsField
                        ?: normalize(song.lyrics).also { lyricsField = it }
                    if (lyrics.contains(token)) best = 5
                }
                if (best == 0) return@mapNotNull null
                total += best
            }
            song to total
        }
        return scored
            .sortedWith(
                compareByDescending<Pair<Song, Int>> { it.second }.thenBy { it.first.title }
            )
            .map { it.first }
    }
}
