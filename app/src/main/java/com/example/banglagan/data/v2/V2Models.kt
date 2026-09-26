package com.example.banglagan.data.v2

/**
 * Data Transfer Objects (DTOs) for communicating with Gandatabase V2 / Banglagan API
 */
data class WorkDto(
    val id: String,
    val title_bn: String,
    val title_en: String? = null,
    val slug: String,
    val lyricist_name: String? = null,
    val composer_name: String? = null,
    val year: Int? = null,
    val genre: List<String> = emptyList(),
    val lyrics_preview: String? = null,
    val copyright_status: String? = null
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
