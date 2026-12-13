package com.example.banglagan.data.v2

/**
 * Data Transfer Objects (DTOs) for communicating with Gandatabase V2 / Banglagan API.
 *
 * Field names mirror the web API (the v2 routes under
 * `banglagan/src/app/api/v2/` + `banglagan/src/types/v2.ts`); parsed manually in
 * [BanglaGanApiClient] (no serialization dependency).
 */
data class WorkDto(
    val id: String,
    /** Stable internal UUID from the API (public `id` stays the cross-repo key). */
    val uuid: String? = null,
    val title_bn: String,
    val title_en: String? = null,
    val slug: String,
    val lyricist_name: String? = null,
    val composer_name: String? = null,
    val year: Int? = null,
    val genre: List<String> = emptyList(),
    val lyrics_preview: String? = null,
    val copyright_status: String? = null,
    val verification_status: String? = null,
    val subtype: String? = null,
    val parjaay_category: String? = null,
    val subjects: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)

data class ArtistDto(
    val id: String,
    val name_bn: String,
    val name_en: String? = null,
    val roles: List<String> = emptyList(),
    val bio: String? = null,
    val image_url: String? = null
)

data class GenreDto(
    val id: String,
    val name_bn: String,
    val name_en: String? = null,
    val category: String? = null,
    val description: String? = null
)

data class ApiResponse<T>(
    val success: Boolean,
    val total: Int = 0,
    val data: T? = null,
    val error: String? = null
)

/** Extra fields fetched per-work from `/api/v2/works/{id}` (recordings + full lyrics). */
data class EnrichedWork(
    val artistNames: String? = null,
    val audioUrl: String? = null,
    val videoUrl: String? = null,
    /** Full lyrics when public-domain, otherwise the preview text. */
    val lyricsText: String? = null,
    val lyricsIsPreview: Boolean = false,
    val copyrightStatus: String? = null
)
