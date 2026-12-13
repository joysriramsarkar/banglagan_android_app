package com.example.banglagan.data.v2

import com.example.banglagan.data.Song
import com.example.banglagan.data.SongRepository
import com.example.banglagan.ui.preview.FakeSongDao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncServiceTest {

    private val service = BanglaGanSyncService(SongRepository(FakeSongDao()))

    private val sampleWork = WorkDto(
        id = "WORK000001",
        uuid = "05a3760f-4ec5-4c88-bd37-af0263075a19",
        title_bn = "আমার সোনার বাংলা",
        slug = "amar-sonar-bangla-work000001",
        lyricist_name = "রবীন্দ্রনাথ ঠাকুর",
        composer_name = "রবীন্দ্রনাথ ঠাকুর",
        year = 1905,
        genre = listOf("রবীন্দ্রসংগীত", "দেশাত্মবোধক"),
        lyrics_preview = "আমার সোনার বাংলা\nআমি তোমায় ভালোবাসি",
        copyright_status = "expired",
        verification_status = "verified",
        subtype = "রবীন্দ্রসংগীত",
        parjaay_category = "স্বদেশ",
        subjects = listOf("দেশপ্রেম")
    )

    @Test
    fun `mapping keeps ids credits and rights fields`() {
        val song = service.mapWorkToSong(sampleWork)
        assertEquals("WORK000001", song.externalId)
        assertEquals("আমার সোনার বাংলা", song.title)
        assertEquals("রবীন্দ্রনাথ ঠাকুর", song.lyricist)
        assertEquals("রবীন্দ্রসংগীত", song.genre) // primary genre only
        assertEquals("রবীন্দ্রসংগীত", song.era) // subtype
        assertEquals(1905, song.releaseYear)
        assertEquals("expired", song.copyrightStatus)
        assertEquals("verified", song.verificationStatus)
        assertNull(song.artistName) // performer arrives via enrichment
        assertTrue(song.notes!!.contains("পর্যায়: স্বদেশ"))
        assertTrue(song.notes!!.contains(BanglaGanSyncService.PREVIEW_NOTE))
    }

    @Test
    fun `full public lyrics replace preview and clear preview note`() {
        val existing = service.mapWorkToSong(sampleWork)
        val fullLyrics = "আমার সোনার বাংলা\nআমি তোমায় ভালোবাসি\nচিরদিন তোমার আকাশ"
        val merged = service.mergeEnrichment(
            existing,
            EnrichedWork(
                artistNames = "রবীন্দ্রনাথ ঠাকুর",
                audioUrl = "https://open.spotify.com/track/x",
                lyricsText = fullLyrics,
                lyricsIsPreview = false,
                copyrightStatus = "expired"
            )
        )
        assertEquals(fullLyrics, merged.lyrics)
        assertEquals("রবীন্দ্রনাথ ঠাকুর", merged.artistName)
        assertEquals("https://open.spotify.com/track/x", merged.audioUrl)
        assertTrue(!merged.notes!!.contains(BanglaGanSyncService.PREVIEW_NOTE))
        assertTrue(merged.notes!!.contains("পর্যায়: স্বদেশ"))
    }

    @Test
    fun `restricted preview never overwrites longer local lyrics`() {
        val fullLocal = "পূর্ণ লিরিক্সের প্রথম লাইন\nদ্বিতীয় লাইন\nতৃতীয় লাইন\nচতুর্থ"
        val existing = service.mapWorkToSong(sampleWork).copy(lyrics = fullLocal)
        val merged = service.mergeEnrichment(
            existing,
            EnrichedWork(
                artistNames = "কোনো শিল্পী",
                lyricsText = "আমার সোনার বাংলা",
                lyricsIsPreview = true,
                copyrightStatus = "restricted"
            )
        )
        assertEquals(fullLocal, merged.lyrics)
        assertEquals("কোনো শিল্পী", merged.artistName)
        assertEquals("restricted", merged.copyrightStatus)
    }

    @Test
    fun `existing song with no lyrics accepts preview`() {
        val existing = Song(id = 7, title = "গান")
        val merged = service.mergeEnrichment(
            existing,
            EnrichedWork(lyricsText = "প্রিভিউ লাইন", lyricsIsPreview = true)
        )
        assertEquals("প্রিভিউ লাইন", merged.lyrics)
    }
}
