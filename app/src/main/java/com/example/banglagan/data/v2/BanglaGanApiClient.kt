package com.example.banglagan.data.v2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Minimal HTTP client for the BanglaGan web API (which reads Neon
 * PostgreSQL server-side — the database credentials never leave the server).
 *
 * Uses only [HttpURLConnection] + `org.json` (both built into Android),
 * so no extra dependency is needed. All calls run on the IO dispatcher.
 *
 * Verified live against `https://banglagan.vercel.app/api/v2/works`:
 * `{success,total,page,limit,data:[WorkV2]}` paginated by `limit`/`page`.
 */
class BanglaGanApiClient(baseUrl: String) {

    private val baseUrl: String = baseUrl.trim().trimEnd('/')

    /** Fetch every work, following the API's limit/page pagination. */
    suspend fun fetchAllWorks(
        pageSize: Int = 500,
        onProgress: ((fetched: Int, total: Int) -> Unit)? = null
    ): List<WorkDto> = withContext(Dispatchers.IO) {
        val works = mutableListOf<WorkDto>()
        var page = 1
        var total = Int.MAX_VALUE
        while (works.size < total) {
            val json = getJson("$baseUrl/api/v2/works?limit=$pageSize&page=$page")
            if (!json.optBoolean("success", false)) {
                throw IOException(json.optString("error").ifBlank { "সার্ভার থেকে তথ্য পাওয়া যায়নি" })
            }
            total = json.optInt("total", works.size)
            val data = json.optJSONArray("data") ?: JSONArray()
            if (data.length() == 0) break
            for (i in 0 until data.length()) {
                works += parseWork(data.getJSONObject(i))
            }
            onProgress?.invoke(works.size, total)
            if (data.length() < pageSize) break
            page++
            check(page <= 50) { "সিঙ্কের পেজ সীমা অতিক্রম করেছে" }
        }
        works
    }

    /**
     * Fetch one work's detail (recordings' singer names + official links and
     * full lyrics when public-domain). Returns null on any failure so that
     * opening a song offline never breaks the detail screen.
     */
    suspend fun fetchWorkDetail(workId: String): EnrichedWork? = withContext(Dispatchers.IO) {
        try {
            val encodedId = URLEncoder.encode(workId, "UTF-8").replace("+", "%20")
            val json = getJson("$baseUrl/api/v2/works/$encodedId")
            if (!json.optBoolean("success", false)) return@withContext null
            val data = json.optJSONObject("data") ?: return@withContext null
            parseEnrichment(data)
        } catch (e: Exception) {
            null
        }
    }

    private fun parseEnrichment(data: JSONObject): EnrichedWork {
        var artistNames: String? = null
        var audioUrl: String? = null
        var videoUrl: String? = null

        val recordings = data.optJSONArray("recordings") ?: JSONArray()
        for (i in 0 until recordings.length()) {
            val rec = recordings.getJSONObject(i)
            if (artistNames.isNullOrBlank()) {
                val names = rec.optJSONArray("artist_names")?.let { arr ->
                    (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
                }
                if (!names.isNullOrEmpty()) artistNames = names.joinToString(", ")
            }
            val links = rec.optJSONArray("official_links") ?: JSONArray()
            for (j in 0 until links.length()) {
                val link = links.getJSONObject(j)
                val url = link.optString("url").trim()
                val platform = link.optString("platform").lowercase()
                if (url.isBlank()) continue
                when {
                    url.contains("spotify", ignoreCase = true) -> if (audioUrl.isNullOrBlank()) audioUrl = url
                    url.contains("youtube", ignoreCase = true) || url.contains("youtu.be", ignoreCase = true) -> {
                        if (platform.contains("music") || platform.contains("audio")) {
                            if (audioUrl.isNullOrBlank()) audioUrl = url
                        } else if (videoUrl.isNullOrBlank()) {
                            videoUrl = url
                        }
                    }
                    else -> if (audioUrl.isNullOrBlank()) audioUrl = url
                }
            }
        }

        val lyricsObj = data.optJSONObject("lyrics")
        val status = lyricsObj?.optString("copyright_status")?.lowercase()
        val isFull = status == "public" || status == "expired"
        val fullText = lyricsObj?.optString("text")?.takeIf { it.isNotBlank() }
        val previewText = lyricsObj?.optString("text_preview")?.takeIf { it.isNotBlank() }
            ?: data.optString("lyrics_preview").takeIf { it.isNotBlank() }
        val lyricsText = if (isFull) fullText ?: previewText else previewText

        return EnrichedWork(
            artistNames = artistNames,
            audioUrl = audioUrl,
            videoUrl = videoUrl,
            lyricsText = lyricsText,
            lyricsIsPreview = !isFull && lyricsText != null
        )
    }

    private fun parseWork(obj: JSONObject): WorkDto {
        val yearRaw = if (obj.isNull("year")) 0 else obj.optInt("year", 0)
        return WorkDto(
            id = obj.optString("id"),
            title_bn = obj.optString("title_bn"),
            title_en = obj.optString("title_en").takeIf { it.isNotBlank() },
            slug = obj.optString("slug"),
            lyricist_name = obj.optString("lyricist_name").takeIf { it.isNotBlank() },
            composer_name = obj.optString("composer_name").takeIf { it.isNotBlank() },
            year = yearRaw.takeIf { it > 0 },
            genre = optStringList(obj, "genre"),
            lyrics_preview = obj.optString("lyrics_preview").takeIf { it.isNotBlank() },
            copyright_status = obj.optString("copyright_status").takeIf { it.isNotBlank() },
            subtype = obj.optString("subtype").takeIf { it.isNotBlank() },
            parjaay_category = obj.optJSONObject("parjaay")
                ?.optString("category")?.takeIf { it.isNotBlank() },
            subjects = optStringList(obj, "subjects"),
            tags = optStringList(obj, "tags")
        )
    }

    private fun optStringList(obj: JSONObject, name: String): List<String> {
        val arr = obj.optJSONArray(name) ?: return emptyList()
        return (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
    }

    private fun getJson(url: String): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 60_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "BanglaGan-Android")
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val message = try {
                    JSONObject(body).optString("error").ifBlank { "HTTP $code" }
                } catch (e: Exception) {
                    "HTTP $code"
                }
                throw IOException(message)
            }
            JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }
}
