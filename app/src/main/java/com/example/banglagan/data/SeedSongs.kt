package com.example.banglagan.data

import kotlinx.coroutines.flow.first

/**
 * Built-in starter songs, inserted exactly once on first launch.
 *
 * Seeding used to live in a Room `onCreate` callback that read the
 * singleton `INSTANCE` — fragile (the callback can fire before the
 * instance is assigned). It now runs as controlled application init:
 * [ensureSeedData] checks the row count and inserts only when empty,
 * so restarts and re-syncs never duplicate the seeds.
 */
object SeedSongs {
    val songs: List<Song> = listOf(
        Song(title = "আমার সোনার বাংলা", artistName = "বিভিন্ন শিল্পী", era = "আধুনিক", genre = "দেশাত্মবোধক", lyrics = "আমার সোনার বাংলা, আমি তোমায় ভালোবাসি...", releaseYear = 1905, notes = "বাংলাদেশের জাতীয় সঙ্গীত।"),
        Song(title = "ধনধান্য পুষ্পভরা", artistName = "দ্বিজেন্দ্রলাল রায়", era = "আধুনিক", genre = "দেশাত্মবোধক", releaseYear = 1909),
        Song(title = "এক সাগর রক্তের বিনিময়ে", artistName = "স্বপ্না রায় (মূল শিল্পী গোবিন্দ হালদার)", era = "আধুনিক", genre = "দেশাত্মবোধক", albumName = "চলচ্চিত্র: ওরা ১১ জন", releaseYear = 1972),
        Song(title = "সালাম সালাম হাজার সালাম", artistName = "আব্দুল জব্বার", era = "আধুনিক", genre = "দেশাত্মবোধক", releaseYear = 1971, notes = "ভাষা আন্দোলনের অমর গান।"),
        Song(title = "মোরা একটি ফুলকে বাঁচাবো বলে যুদ্ধ করি", artistName = "আপেল মাহমুদ", era = "আধুনিক", genre = "দেশাত্মবোধক", releaseYear = 1971, notes = "মুক্তিযুদ্ধের গান।"),
        // রবীন্দ্রসঙ্গীত
        Song(title = "পুরানো সেই দিনের কথা", artistName = "রবীন্দ্রনাথ ঠাকুর", era = "আধুনিক", genre = "রবীন্দ্রসঙ্গীত"),
        Song(title = "যদি তোর ডাক শুনে কেউ না আসে", artistName = "রবীন্দ্রনাথ ঠাকুর", era = "আধুনিক", genre = "রবীন্দ্রসঙ্গীত"),
        // নজরুলগীতি
        Song(title = "কারার ঐ লৌহকপাট", artistName = "কাজী নজরুল ইসলাম", era = "আধুনিক", genre = "নজরুলগীতি"),
        Song(title = "চল্‌ চল্‌ চল্‌", artistName = "কাজী নজরুল ইসলাম", era = "আধুনিক", genre = "নজরুলগীতি", notes = "বাংলাদেশের রণসঙ্গীত।"),
        // আধুনিক বাংলা গান
        Song(title = "কফি হাউসের সেই আড্ডাটা", artistName = "মান্না দে", era = "আধুনিক", genre = "আধুনিক বাংলা", lyricist = "গৌরীপ্রসন্ন মজুমদার", composer = "সুপর্ণকান্তি ঘোষ", releaseYear = 1983),
        Song(title = "এই পথ যদি না শেষ হয়", artistName = "হেমন্ত মুখোপাধ্যায়, সন্ধ্যা মুখোপাধ্যায়", era = "আধুনিক", genre = "সিনেমার গান", albumName = "সপ্তপদী", releaseYear = 1961),
        Song(title = "আমি বাংলায় গান গাই", artistName = "প্রতুল মুখোপাধ্যায়", era = "আধুনিক", genre = "জীবনমুখী", releaseYear = 1992)
    )
}

/** Insert seed songs only into an empty database. Idempotent. */
suspend fun ensureSeedData(songDao: SongDao) {
    if (songDao.getSongCount().first() == 0) {
        songDao.insertAllSongs(SeedSongs.songs)
    }
}
