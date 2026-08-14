package labs.voidapp.oxfnd.core.engine

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.MediaFormatInfo
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URLDecoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Engine for direct file links (png/jpg/mp4/pdf/zip/etc).
 * Downloads the raw bytes directly over HTTP.
 */
class DirectFileEngine : MediaEngine {

    override fun isReady(): Boolean = true

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val activeCalls = ConcurrentHashMap<String, okhttp3.Call>()

    private val DIRECT_EXT = Regex(
        """\.(png|jpe?g|gif|webp|bmp|svg|mp4|mkv|webm|mov|avi|mp3|m4a|aac|wav|flac|ogg|oga|pdf|zip|rar|7z|tar|gz|txt|docx?|xlsx?|pptx?|epub|apk)$""",
        RegexOption.IGNORE_CASE
    )

    override fun supports(url: String): Boolean {
        val path = url.substringBefore('?').substringBefore('#')
        return DIRECT_EXT.containsMatchIn(path)
    }

    override suspend fun extractMediaInfo(url: String): DownloadMetadata = withContext(Dispatchers.IO) {
        val head = httpClient.newCall(Request.Builder().url(url).head().build()).execute()
        try {
            if (!head.isSuccessful) {
                throw IOException("HTTP ${head.code}: ${head.message}")
            }
            val mime = head.header("Content-Type") ?: "application/octet-stream"
            val contentLength = head.header("Content-Length")?.toLongOrNull() ?: 0L
            val name = urlFileName(url)
            val ext = extFromUrl(url).ifBlank { "bin" }
            DownloadMetadata(
                title = name,
                mediaType = when {
                    mime.startsWith("audio") -> "audio"
                    mime.startsWith("image") -> "image"
                    else -> "video"
                },
                totalBytes = contentLength,
                resolution = "best",
                thumbnail = "",
                formats = listOf(
                    MediaFormatInfo("best", ext, "best", contentLength, "Direct • ${ext.uppercase()}")
                ),
                isYoutube = false
            )
        } finally {
            head.close()
        }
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
        val dir = File(outputDir)
        if (!dir.exists()) dir.mkdirs()

        val ext = extFromUrl(url).ifBlank { format.ifBlank { "bin" } }
        val baseName = urlFileName(url).substringBeforeLast('.').ifBlank { "download" }
        val target = File(dir, "$baseName.$ext")

        val totalKnown = headContentLength(url)
        val call = httpClient.newCall(Request.Builder().url(url).get().build())
        activeCalls[processId] = call
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}: ${response.message}")
                val body = response.body ?: throw IOException("Empty response body")
                val total = body.contentLength().takeIf { it > 0 } ?: totalKnown
                body.byteStream().use { stream ->
                    target.outputStream().use { out ->
                        val buf = ByteArray(64 * 1024)
                        var read = stream.read(buf)
                        var done = 0L
                        while (read != -1) {
                            out.write(buf, 0, read)
                            done += read
                            if (total > 0) {
                                onProgress((done * 100f / total), 0)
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
        target
    }

    override fun cancel(processId: String) {
        activeCalls[processId]?.cancel()
    }

    private fun extFromUrl(url: String): String {
        val path = url.substringBefore('?').substringBefore('#').trimEnd('/')
        val seg = path.substringAfterLast('/')
        val dot = seg.lastIndexOf('.')
        return if (dot >= 0) seg.substring(dot + 1) else ""
    }

    private fun urlFileName(url: String): String {
        val path = url.substringBefore('?').substringBefore('#').trimEnd('/')
        val seg = path.substringAfterLast('/')
        return URLDecoder.decode(seg, "UTF-8").ifBlank { "download" }
    }

    private fun headContentLength(url: String): Long {
        return try {
            httpClient.newCall(Request.Builder().url(url).head().build()).execute().use { r ->
                r.header("Content-Length")?.toLongOrNull() ?: 0L
            }
        } catch (e: Exception) {
            0L
        }
    }
}
