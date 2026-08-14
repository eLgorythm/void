package labs.voidapp.oxfnd.core.engine.platform

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.MediaFormatInfo
import labs.voidapp.oxfnd.core.download.domain.model.MediaSlide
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
 * Instagram engine that tries a chain of [InstagramMediaProvider] backends.
 * Falls back to the next provider on failure so a single broken API does not
 * block downloads.
 */
class InstagramApiEngine(
    private val providers: List<InstagramMediaProvider>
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

    override fun isReady(): Boolean = providers.any { it.isReadyOrConfigured() }

    override fun supports(url: String): Boolean {
        val host = hostOf(url) ?: return false
        return host == "instagram.com" || host.endsWith(".instagram.com")
    }

    private fun resolve(url: String): InstagramMediaResult {
        val failures = mutableListOf<String>()
        var best: InstagramMediaResult? = null
        for (provider in providers) {
            try {
                val result = provider.fetchMedia(url)
                if (result.medias.isEmpty()) {
                    failures.add("${provider.name}: no media")
                    continue
                }
                if (best == null || result.medias.size > best.medias.size) {
                    best = result
                }
            } catch (e: Exception) {
                failures.add("${provider.name}: ${e.message ?: e.javaClass.simpleName}")
            }
        }
        if (best != null) return best
        throw RuntimeException("Instagram fetch failed. ${failures.joinToString(" | ")}")
    }

    override suspend fun extractMediaInfo(url: String): DownloadMetadata = withContext(Dispatchers.IO) {
        val result = resolve(url)
        if (result.medias.isEmpty()) throw RuntimeException("No media found for this Instagram post")
        val first = result.medias.first()
        val isVideo = result.medias.any { it.type == "video" }
        val slides = result.medias.map { MediaSlide(it.type, it.link) }
        DownloadMetadata(
            title = result.username.ifBlank { "Instagram post" },
            mediaType = if (isVideo) "video" else "image",
            totalBytes = 0,
            resolution = "best",
            thumbnail = first.link,
            formats = listOf(
                MediaFormatInfo("best", extOf(first.link), "best", 0, if (isVideo) "MP4 • VIDEO" else "IMAGE")
            ),
            isYoutube = false,
            slides = slides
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
        val result = resolve(url)
        if (result.medias.isEmpty()) throw RuntimeException("No media found for this Instagram post")

        val all = result.medias.indices.toList()
        val targets = if (selectedSlides.isEmpty()) all else selectedSlides.filter { it in result.medias.indices }
        if (targets.isEmpty()) throw RuntimeException("No slides selected to download")

        val dir = File(outputDir)
        if (!dir.exists()) dir.mkdirs()

        val baseName = result.username.ifBlank { "instagram_post" }
        var firstFile: File? = null
        val total = targets.size

        targets.forEachIndexed { slot, index ->
            val media = result.medias[index]
            val ext = extOf(media.link).ifBlank { "mp4" }
            val fileExt = if (media.type == "image") ext.ifBlank { "jpg" } else ext.ifBlank { "mp4" }
            val fileName = if (total > 1) "${baseName}_${slot + 1}.$fileExt" else "$baseName.$fileExt"
            val target = File(dir, fileName)
            if (firstFile == null) firstFile = target

            downloadStream(processId, media.link, target) { frac ->
                val aggregate = ((slot + frac) / total) * 100f
                onProgress(aggregate, 0)
            }
        }

        firstFile ?: throw RuntimeException("Download produced no file")
    }

    private fun downloadStream(
        processId: String,
        link: String,
        target: File,
        onFrac: (Float) -> Unit
    ) {
        val call = client.newCall(Request.Builder().url(link).get().build())
        activeCalls[processId] = call
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}: ${response.message}")
                val body = response.body ?: throw IOException("Empty response body")
                val total = body.contentLength().takeIf { it > 0 } ?: 0L
                body.byteStream().use { stream ->
                    target.outputStream().use { out ->
                        val buf = ByteArray(64 * 1024)
                        var read = stream.read(buf)
                        var done = 0L
                        while (read != -1) {
                            out.write(buf, 0, read)
                            done += read
                            if (total > 0) {
                                onFrac(done.toFloat() / total)
                            }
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

    private fun extOf(link: String): String {
        val path = link.substringBefore('?').trimEnd('/')
        val dot = path.lastIndexOf('.')
        return if (dot >= 0) path.substring(dot + 1).lowercase() else ""
    }

    private fun hostOf(url: String): String? {
        return try {
            val withoutScheme = url.substringAfter("://", url)
            val host = withoutScheme.substringBefore("/").substringBefore(":").lowercase()
            host.ifBlank { null }
        } catch (e: Exception) {
            null
        }
    }
}