package com.example.banglagan.utils

import com.example.banglagan.data.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchNormalizerTest {

    @Test
    fun `bengali digits normalize to ascii`() {
        assertEquals("1905 সাল", SearchNormalizer.normalize("১৯০৫ সাল"))
        assertEquals("1905", SearchNormalizer.normalize("১৯০৫"))
    }

    @Test
    fun `nukta composed and decomposed forms fold together`() {
        val composed = "য়ড়" // য় + ড় as single codepoints
        val decomposed = "য\u09BCড\u09BC" // য + nukta, ড + nukta
        assertEquals(
            SearchNormalizer.normalize(composed),
            SearchNormalizer.normalize(decomposed)
        )
    }

    @Test
    fun `case punctuation and whitespace collapse`() {
        assertEquals(
            "rabindranath tagore",
            SearchNormalizer.normalize("  Rabindranath,  Tagore! ")
        )
    }

    private fun song(
        id: Int,
        title: String,
        artistName: String? = null,
        lyricist: String? = null,
        composer: String? = null,
        genre: String? = null,
        releaseYear: Int? = null,
        lyrics: String? = null
    ) = Song(
        id = id,
        title = title,
        artistName = artistName,
        lyricist = lyricist,
        composer = composer,
        genre = genre,
        releaseYear = releaseYear,
        lyrics = lyrics
    )

    @Test
    fun `title match ranks above artist match`() {
        val byArtist = song(1, "অন্য গান", artistName = "হেমন্ত মুখোপাধ্যায়")
        val byTitle = song(2, "হেমন্তের গান", artistName = "অন্য শিল্পী")
        val results = SearchNormalizer.searchSongs(listOf(byArtist, byTitle), "হেমন্ত")
        assertEquals(listOf(2, 1), results.map { it.id })
    }

    @Test
    fun `every token must match some field`() {
        val s = song(1, "পূজা পর্যায়ের গান", lyricist = "রবীন্দ্রনাথ ঠাকুর")
        assertEquals(
            listOf(1),
            SearchNormalizer.searchSongs(listOf(s), "রবীন্দ্রনাথ পূজা").map { it.id }
        )
        assertTrue(
            SearchNormalizer.searchSongs(listOf(s), "রবীন্দ্রনাথ নজরুল").isEmpty()
        )
    }

    @Test
    fun `bengali digit year query matches stored year`() {
        val s = song(1, "আমার সোনার বাংলা", releaseYear = 1905)
        assertEquals(
            listOf(1),
            SearchNormalizer.searchSongs(listOf(s), "১৯০৫").map { it.id }
        )
    }

    @Test
    fun `typo in long token still matches artist`() {
        val s = song(1, "Some Song", artistName = "Rabindranath Tagore")
        val results = SearchNormalizer.searchSongs(listOf(s), "rabindranth")
        assertEquals(listOf(1), results.map { it.id })
    }

    @Test
    fun `lyrics line search finds the song`() {
        val s = song(
            1, "গান",
            lyrics = "আমার সোনার বাংলা\nআমি তোমায় ভালোবাসি"
        )
        assertEquals(
            listOf(1),
            SearchNormalizer.searchSongs(listOf(s), "তোমায় ভালোবাসি").map { it.id }
        )
    }
}
