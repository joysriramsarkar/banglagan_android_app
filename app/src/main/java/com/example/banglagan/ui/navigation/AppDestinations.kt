package com.example.banglagan.ui.navigation

import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object AppDestinations {
    const val HOME_ROUTE = "home"
    const val SONG_LIST_ROUTE = "song_list"
    const val ADD_SONG_ROUTE = "add_song"
    const val STATISTICS_ROUTE = "statistics"
    const val FAVORITES_ROUTE = "favorites"

    const val SONG_DETAIL_ROUTE_BASE = "song_detail"
    const val SONG_DETAIL_ARG_SONG_ID = "songId"
    const val SONG_DETAIL_ROUTE_PATTERN = "$SONG_DETAIL_ROUTE_BASE/{$SONG_DETAIL_ARG_SONG_ID}"
    fun songDetailRoute(songId: Int) = "$SONG_DETAIL_ROUTE_BASE/$songId"

    const val SEARCH_ROUTE_BASE = "search"
    const val SEARCH_ARG_QUERY = "query"
    const val SEARCH_ARG_TYPE = "type"
    const val SEARCH_ROUTE_PATTERN = "$SEARCH_ROUTE_BASE?$SEARCH_ARG_QUERY={$SEARCH_ARG_QUERY}&$SEARCH_ARG_TYPE={$SEARCH_ARG_TYPE}"
    fun searchRoute(query: String = "", type: String = ""): String {
        val encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString())
        val encodedType = URLEncoder.encode(type, StandardCharsets.UTF_8.toString())
        return "$SEARCH_ROUTE_BASE?$SEARCH_ARG_QUERY=$encodedQuery&$SEARCH_ARG_TYPE=$encodedType"
    }

    const val ARTIST_LIST_ROUTE = "artist_list"
    const val LYRICIST_LIST_ROUTE = "lyricist_list"
    const val COMPOSER_LIST_ROUTE = "composer_list"
    const val ERA_LIST_ROUTE = "era_list"
    const val GENRE_LIST_ROUTE = "genre_list"

    const val SONGS_BY_CATEGORY_ROUTE_BASE = "songs_by_category"
    const val SONGS_BY_CATEGORY_ARG_TYPE = "categoryType"
    const val SONGS_BY_CATEGORY_ARG_NAME = "categoryName"
    const val SONGS_BY_CATEGORY_ROUTE_PATTERN = "$SONGS_BY_CATEGORY_ROUTE_BASE/{$SONGS_BY_CATEGORY_ARG_TYPE}/{$SONGS_BY_CATEGORY_ARG_NAME}"
    fun songsByCategoryRoute(categoryType: String, categoryName: String): String {
        val encodedCategoryName = URLEncoder.encode(categoryName, StandardCharsets.UTF_8.toString())
        return "$SONGS_BY_CATEGORY_ROUTE_BASE/$categoryType/$encodedCategoryName"
    }

    fun decodeArg(encodedValue: String?): String {
        return if (encodedValue != null) {
            try {
                URLDecoder.decode(encodedValue, StandardCharsets.UTF_8.toString())
            } catch (e: Exception) {
                encodedValue
            }
        } else {
            ""
        }
    }
}
