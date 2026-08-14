package labs.voidapp.oxfnd.core.engine.platform

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.MediaFormatInfo
import labs.voidapp.oxfnd.core.engine.MediaEngine
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Khusus YouTube engine yang memakai provider [YouTubeMediaDownloaderApiProvider]
 * (youtube-media-downloader.p.rapidapi.com).
 * mp4 -> item progressive (hasAudio=true) dengan kualitas tertinggi.
 */
class YouTubeApiEngine(
    private val provider: YouTubeMediaDownloaderApiProvider
) : MediaEngine {

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val activeCalls = ConcurrentHashMap<String, okhttp3.Call>()

    override fun isReady(): Boolean = true

    override fun supports(url: String): Boolean {
        val host = hostOf(url) ?: return false
        return host == "youtube.com" || host == "youtu.be" || host.endsWith(".youtube.com")
    }

    override suspend fun extractMediaInfo(url: String): DownloadMetadata = withContext(Dispatchers.IO) {
        val videoId = provider.extractVideoId(url)
            ?: throw RuntimeException("Could not extract YouTube video ID from URL")
        val details = provider.getDetails(videoId)
        val best = details.videos.filter { it.hasAudio }.maxByOrNull { it.height }
        DownloadMetadata(
            title = details.title,
            mediaType = "video",
            durationSeconds = details.lengthSeconds,
            totalBytes = 0,
            resolution = best?.let { "${it.height}p" } ?: "best",
            thumbnail = details.thumbnail,
            formats = listOf(
                MediaFormatInfo("mp4", "mp4", best?.let { "${it.height}p" } ?: "best", best?.size ?: 0, "MP4 • VIDEO")
            ),
            isYoutube = true
        )
    }

    override suspend fun download(
        url: String,
        outputDir: String,
        quality: String,
        format: String,
        processId: String,
        onProgress: (Float, Long) -> Unit,
        selectedSlides: List<Int>
    ): File = withContext(Dispatchers.IO) {
        val videoId = provider.extractVideoId(url)
            ?: throw RuntimeException("Could not extract YouTube video ID from URL")
        val details = provider.getDetails(videoId)

        val dir = File(outputDir)
        if (!dir.exists()) dir.mkdirs()

        val safeTitle = sanitize(details.title.ifBlank { "youtube_$videoId" })

        downloadMp4(details, dir, safeTitle, quality, processId, onProgress)
    }

    private fun downloadMp4(
        details: YouTubeMediaDetails,
        dir: File,
        baseName: String,
        quality: String,
        processId: String,
        onProgress: (Float, Long) -> Unit
    ): File {
        val maxHeight = quality.toHeight()
        val progressive = details.videos
            .filter { it.hasAudio && (it.extension == "mp4" || it.extension.isBlank()) }
        val chosen = progressive
            .filter { it.height > 0 && it.height <= maxHeight }
            .maxByOrNull { it.height }
            ?: progressive.maxByOrNull { it.height }
            ?: throw RuntimeException("No downloadable video format found")

        val ext = chosen.extension.ifBlank { "mp4" }
        val target = File(dir, "$baseName.$ext")
        streamDownload(processId, chosen.url, target, chosen.size) { frac -> onProgress(frac, chosen.size) }
        return target
    }

    private fun streamDownload(
        processId: String,
        link: String,
        target: File,
        totalBytes: Long,
        onFrac: (Float) -> Unit
    ) {
        val call = client.newCall(Request.Builder().url(link).get().build())
        activeCalls[processId] = call
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}: ${response.message}")
                val body = response.body ?: throw IOException("Empty response body")
                val total = body.contentLength().takeIf { it > 0 } ?: totalBytes
                body.byteStream().use { stream ->
                    target.outputStream().use { out ->
                        val buf = ByteArray(64 * 1024)
                        var read = stream.read(buf)
                        var done = 0L
                        while (read != -1) {
                            out.write(buf, 0, read)
                            done += read
                            if (total > 0) onFrac(done.toFloat() / total)
                            read = stream.read(buf)
                        }
                    }
                }
            }
        } catch (e: IOException) {
            if (call.isCanceled()) throw CancellationException("Download cancelled")
            throw e
        } finally {
            activeCalls.remove(processId)
        }
    }

    override fun cancel(processId: String) {
        activeCalls[processId]?.cancel()
    }

    private fun String.toHeight(): Int = when (this) {
        "720p" -> 720
        "480p" -> 480
        "360p" -> 360
        else -> 1080
    }

    private fun sanitize(name: String): String =
        name.replace(Regex("""[\\/:*?"<>|]"""), "_").trim().take(150).ifBlank { "youtube" }

    private fun hostOf(url: String): String? {
        return try {
            url.substringAfter("://", url).substringBefore("/").substringBefore(":").lowercase().ifBlank { null }
        } catch (e: Exception) {
            null
        }
    }
}
