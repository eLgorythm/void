package labs.voidapp.oxfnd.core.engine.platform

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * ============================================================
 *  RAPIDAPI PROVIDERS (penyimpan provider, BUKAN engine).
 *
 *  Semua provider yang memakai RapidAPI dikumpulkan di file ini.
 *  Engine (InstagramApiEngine, YouTubeApiEngine, dst) memanggil
 *  provider dari sini. Tambahkan provider baru di file ini.
 * ============================================================
 */

// -----------------------------------------------------------------
// Instagram providers
// -----------------------------------------------------------------

data class InstagramMedia(val type: String, val link: String)

data class InstagramMediaResult(
    val username: String,
    val medias: List<InstagramMedia>
)

/**
 * A single Instagram media resolver backend. Multiple providers can be
 * chained so the engine falls back to the next one on failure.
 */
interface InstagramMediaProvider {
    val name: String

    /** Whether this provider is configured (e.g. has a usable API key). */
    fun isReadyOrConfigured(): Boolean = true

    /** @throws Exception when the provider cannot resolve the post. */
    fun fetchMedia(url: String): InstagramMediaResult
}

/**
 * Primary Instagram provider: Instagram Looter2 RapidAPI (`/post-dl`).
 * The provider handles login/rate-limit; returns direct media link(s).
 */
class Looter2InstagramProvider(
    private val apiKey: String,
    private val baseUrl: String = "https://instagram-looter2.p.rapidapi.com"
) : InstagramMediaProvider {

    override val name: String = "Instagram Looter2"

    override fun isReadyOrConfigured(): Boolean = apiKey.isNotBlank()

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    override fun fetchMedia(url: String): InstagramMediaResult {
        val request = Request.Builder()
            .url("$baseUrl/post-dl?url=${android.net.Uri.encode(url)}")
            .get()
            .header("x-rapidapi-host", "instagram-looter2.p.rapidapi.com")
            .header("x-rapidapi-key", apiKey)
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("$name HTTP ${response.code}: ${response.message}")
            }
            val body = response.body?.string() ?: throw IOException("$name: empty response")
            val root = JSONObject(body)
            if (root.opt("data") == null) {
                val err = root.optString("errorMessage")
                    .ifEmpty { root.optString("message") }
                    .ifEmpty { "$name error" }
                throw RuntimeException(err)
            }
            val data = root.getJSONObject("data")
            val username = data.optString("username").ifBlank { data.optString("full_name") }
            val mediasArr = data.optJSONArray("medias") ?: return@use InstagramMediaResult(username, emptyList())
            val medias = buildList {
                for (i in 0 until mediasArr.length()) {
                    val m = mediasArr.getJSONObject(i)
                    val link = m.optString("link").takeIf { it.isNotBlank() } ?: continue
                    add(InstagramMedia(m.optString("type", "image"), link))
                }
            }
            InstagramMediaResult(username, medias)
        }
    }
}

/**
 * Fallback Instagram provider: "Instagram Downloader Download Instagram
 * Stories Videos" RapidAPI (`/convert`). Handles both `/p/` posts (image)
 * and `/reel/` (video). Response:
 *   { "media": [ { "type": "image|video", "quality": "HD",
 *                  "thumbnail": "...", "url": "<direct cdn link>" } ] }
 */
class ConvertInstagramProvider(
    private val apiKey: String,
    private val baseUrl: String = "https://instagram-downloader-download-instagram-stories-videos4.p.rapidapi.com"
) : InstagramMediaProvider {

    override val name: String = "Instagram Stories/Video Downloader"

    override fun isReadyOrConfigured(): Boolean = apiKey.isNotBlank()

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    override fun fetchMedia(url: String): InstagramMediaResult {
        val request = Request.Builder()
            .url("$baseUrl/convert?url=${android.net.Uri.encode(url)}")
            .get()
            .header("x-rapidapi-host", "instagram-downloader-download-instagram-stories-videos4.p.rapidapi.com")
            .header("x-rapidapi-key", apiKey)
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("$name HTTP ${response.code}: ${response.message}")
            }
            val body = response.body?.string() ?: throw IOException("$name: empty response")
            if (body.isBlank()) throw IOException("$name: empty body")
            val root = JSONObject(body)
            if (root.isNull("media")) {
                throw RuntimeException("$name: no media field")
            }
            val mediaArr = root.getJSONArray("media")
            val medias = buildList {
                for (i in 0 until mediaArr.length()) {
                    val m = mediaArr.getJSONObject(i)
                    val url = m.optString("url").takeIf { it.isNotBlank() } ?: continue
                    add(InstagramMedia(m.optString("type", "image"), url))
                }
            }
            InstagramMediaResult(shortcodeOf(url), medias)
        }
    }

    private fun shortcodeOf(url: String): String {
        val cleaned = url.substringAfter("://").substringBefore("?")
        return cleaned.substringAfter("/p/", "").substringAfter("/reel/", "")
            .substringBefore("/").ifBlank { "" }
    }
}

// -----------------------------------------------------------------
// Khusus YouTube: youtube-media-downloader.p.rapidapi.com
// (YouTube Media Downloader by DataFanatic)
// -----------------------------------------------------------------

data class YouTubeMediaItem(
    val url: String,
    val size: Long,
    val height: Int,
    val hasAudio: Boolean,
    val extension: String
)

data class YouTubeAudioItem(
    val url: String,
    val size: Long,
    val extension: String
)

data class YouTubeMediaDetails(
    val title: String,
    val videoId: String,
    val lengthSeconds: Long,
    val thumbnail: String,
    val videos: List<YouTubeMediaItem>,
    val audios: List<YouTubeAudioItem>
)

/**
 * Khusus YouTube: provider "YouTube Media Downloader" RapidAPI.
 * Endpoint: GET /v2/video/details?videoId=..&urlAccess=normal&videos=auto&audios=auto
 * Response berisi daftar URL stream langsung (signed, short-lived):
 *   videos.items[]: url, size, width, height, hasAudio, extension, mimeType
 *   audios.items[]: url, size, extension, mimeType
 * Item hasAudio=true adalah file progressive (video+audio jadi satu).
 */
class YouTubeMediaDownloaderApiProvider(
    private val apiKey: String,
    private val baseUrl: String = "https://youtube-media-downloader.p.rapidapi.com"
) {

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun extractVideoId(url: String): String? {
        val patterns = listOf(
            Regex("""youtu\.be/([A-Za-z0-9_-]{11})"""),
            Regex("""[?&]v=([A-Za-z0-9_-]{11})"""),
            Regex("""/(?:shorts|embed|live)/([A-Za-z0-9_-]{11})""")
        )
        for (p in patterns) {
            p.find(url)?.let { return it.groupValues[1] }
        }
        return null
    }

    fun getDetails(videoId: String): YouTubeMediaDetails {
        val url = "$baseUrl/v2/video/details?videoId=$videoId&urlAccess=normal&videos=auto&audios=auto"
        val request = Request.Builder()
            .url(url)
            .get()
            .header("x-rapidapi-host", "youtube-media-downloader.p.rapidapi.com")
            .header("x-rapidapi-key", apiKey)
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("YouTube API HTTP ${response.code}: ${response.message}")
            }
            val body = response.body?.string() ?: throw IOException("YouTube API: empty response")
            val root = JSONObject(body)
            val errorId = root.optString("errorId")
            if (!errorId.equals("Success", ignoreCase = true)) {
                throw RuntimeException("YouTube API error: $errorId")
            }
            YouTubeMediaDetails(
                title = root.optString("title").ifBlank { "YouTube video" },
                videoId = videoId,
                lengthSeconds = root.optLong("lengthSeconds", 0L),
                thumbnail = firstThumbnail(root.optJSONArray("thumbnails")),
                videos = parseVideos(root.optJSONObject("videos")),
                audios = parseAudios(root.optJSONObject("audios"))
            )
        }
    }

    private fun parseVideos(obj: JSONObject?): List<YouTubeMediaItem> {
        if (obj == null) return emptyList()
        val items = obj.optJSONArray("items") ?: return emptyList()
        return buildList {
            for (i in 0 until items.length()) {
                val it = items.getJSONObject(i)
                val u = it.optString("url").takeIf { s -> s.isNotBlank() } ?: continue
                add(
                    YouTubeMediaItem(
                        url = u,
                        size = it.optLong("size", 0L),
                        height = it.optInt("height", 0),
                        hasAudio = it.optBoolean("hasAudio", false),
                        extension = it.optString("extension", "").lowercase()
                    )
                )
            }
        }
    }

    private fun parseAudios(obj: JSONObject?): List<YouTubeAudioItem> {
        if (obj == null) return emptyList()
        val items = obj.optJSONArray("items") ?: return emptyList()
        return buildList {
            for (i in 0 until items.length()) {
                val it = items.getJSONObject(i)
                val u = it.optString("url").takeIf { s -> s.isNotBlank() } ?: continue
                add(
                    YouTubeAudioItem(
                        url = u,
                        size = it.optLong("size", 0L),
                        extension = it.optString("extension", "").lowercase()
                    )
                )
            }
        }
    }

    private fun firstThumbnail(arr: JSONArray?): String {
        if (arr == null || arr.length() == 0) return ""
        return arr.getJSONObject(arr.length() - 1).optString("url", "")
    }
}
