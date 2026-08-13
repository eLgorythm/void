package labs.voidapp.oxfnd.core.engine

import android.content.Context
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.mapper.VideoInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.MediaFormatInfo
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.net.URLDecoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class YtDlpManager(private val context: Context) {

    @Volatile
    private var initialized = false

    fun isReady(): Boolean = initialized

    private suspend fun ensureReady() = withContext(Dispatchers.IO) {
        if (initialized) return@withContext
        synchronized(this@YtDlpManager) {
            if (initialized) return@synchronized
            try {
                YoutubeDL.getInstance().init(context)
                try {
                    FFmpeg.getInstance().init(context)
                } catch (e: Exception) {
                    // audio extraction disabled
                }
                initialized = true
            } catch (e: Exception) {
                throw RuntimeException("Download engine failed to initialize: ${e.message}", e)
            }
        }
    }

    suspend fun extractMediaInfo(url: String): DownloadMetadata = withContext(Dispatchers.IO) {
        ensureReady()
        if (isDirectFileUrl(url)) {
            return@withContext directFileMetadata(url)
        }
        val info = try {
            YoutubeDL.getInstance().getInfo(url)
        } catch (e: Exception) {
            throw RuntimeException("Failed to fetch media info: ${e.message}", e)
        }
        mapToMetadata(info)
    }

    suspend fun download(
        url: String,
        outputDir: String,
        quality: String,
        format: String,
        processId: String,
        onProgress: (Float, Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        ensureReady()
        val dir = File(outputDir)
        if (!dir.exists()) dir.mkdirs()

        if (isDirectFileUrl(url)) {
            return@withContext downloadDirect(url, outputDir, format, processId, onProgress)
        }

        val request = YoutubeDLRequest(url)
        request.addOption("--no-playlist")
        request.addOption("--no-mtime")
        request.addOption("-o", "$outputDir/%(title)s.%(ext)s")
        request.addOption("--newline")

        if (format == "mp3") {
            request.addOption("-f", "bestaudio/best")
            request.addOption("-x")
            request.addOption("--audio-format", "mp3")
            request.addOption("--audio-quality", "0")
        } else {
            val maxHeight = when (quality) {
                "720p" -> 720
                "480p" -> 480
                "360p" -> 360
                else -> 1080
            }
            request.addOption(
                "-f",
                "bestvideo[height<=$maxHeight][ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"
            )
            request.addOption("--merge-output-format", "mp4")
        }

        var destination: File? = null
        try {
            YoutubeDL.getInstance().execute(
                request,
                processId = processId,
                callback = { progress, eta, line ->
                    val dest = extractDestination(line)
                    if (dest != null) destination = dest
                    onProgress(progress, eta)
                }
            )
        } catch (e: YoutubeDL.CanceledException) {
            throw kotlinx.coroutines.CancellationException("Download cancelled")
        }

        destination ?: newestFile(dir)
    }

    fun cancel(processId: String) {
        activeCalls[processId]?.cancel()
        try {
            YoutubeDL.getInstance().destroyProcessById(processId)
        } catch (e: Exception) {
            // ignore
        }
    }

    // ----- Direct file download (png/jpg/mp4/pdf/etc), no yt-dlp needed -----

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

    private fun isDirectFileUrl(url: String): Boolean {
        val path = url.substringBefore('?').substringBefore('#')
        return DIRECT_EXT.containsMatchIn(path)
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

    private suspend fun directFileMetadata(url: String): DownloadMetadata = withContext(Dispatchers.IO) {
        val head = httpClient.newCall(Request.Builder().url(url).head().build()).execute()
        if (!head.isSuccessful) {
            head.close()
            val info = try {
                YoutubeDL.getInstance().getInfo(url)
            } catch (e: Exception) {
                throw RuntimeException("Failed to fetch media info: ${e.message}", e)
            }
            return@withContext mapToMetadata(info)
        }
        val mime = head.header("Content-Type") ?: "application/octet-stream"
        val contentLength = head.header("Content-Length")?.toLongOrNull() ?: 0L
        head.close()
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
    }

    private suspend fun downloadDirect(
        url: String,
        outputDir: String,
        format: String,
        processId: String,
        onProgress: (Float, Long) -> Unit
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

    private fun headContentLength(url: String): Long {
        return try {
            httpClient.newCall(Request.Builder().url(url).head().build()).execute().use { r ->
                r.header("Content-Length")?.toLongOrNull() ?: 0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    private fun extractDestination(line: String): File? {
        val trimmed = line.trim()
        return when {
            trimmed.startsWith("[download] Destination:") ->
                File(trimmed.removePrefix("[download] Destination:").trim().trim('"'))
            trimmed.startsWith("[Merger] Merging formats into") ->
                File(trimmed.removePrefix("[Merger] Merging formats into").trim().trim('"'))
            trimmed.startsWith("[ExtractAudio] Destination:") ->
                File(trimmed.removePrefix("[ExtractAudio] Destination:").trim().trim('"'))
            else -> null
        }
    }

    private fun newestFile(dir: File): File {
        val files = dir.listFiles()?.filter { it.isFile } ?: emptyList()
        return files.maxByOrNull { it.lastModified() }
            ?: throw RuntimeException("Downloaded file not found")
    }

    private fun mapToMetadata(info: VideoInfo): DownloadMetadata {
        val formats = info.formats.orEmpty()
        val videoFormats = formats
            .filter { it.height > 0 }
            .sortedByDescending { it.height }
            .distinctBy { it.height }
            .map { f ->
                val size = if (f.fileSize > 0) f.fileSize else f.fileSizeApproximate
                MediaFormatInfo(
                    formatId = f.formatId ?: "best",
                    extension = f.ext ?: "mp4",
                    resolution = "${f.height}p",
                    filesize = size,
                    qualityNote = "${f.height}p • ${(f.ext ?: "mp4").uppercase()}"
                )
            }

        val allFormats = if (videoFormats.isEmpty()) {
            listOf(
                MediaFormatInfo(
                    formatId = "best",
                    extension = "mp4",
                    resolution = "best",
                    filesize = info.fileSizeApproximate,
                    qualityNote = "Best • MP4"
                )
            )
        } else {
            videoFormats + MediaFormatInfo(
                formatId = "bestaudio",
                extension = "mp3",
                resolution = "Audio",
                filesize = 0,
                qualityNote = "Best Audio • MP3"
            )
        }

        val isAudioOnly = formats.isNotEmpty() && formats.all { it.vcodec == "none" }

        return DownloadMetadata(
            title = info.title ?: info.fulltitle ?: "Unknown",
            mediaType = if (isAudioOnly) "audio" else "video",
            durationSeconds = info.duration.toLong(),
            totalBytes = info.fileSizeApproximate.takeIf { it > 0 } ?: info.fileSize,
            bitrate = 0,
            resolution = videoFormats.firstOrNull()?.resolution ?: "best",
            thumbnail = info.thumbnail ?: "",
            formats = allFormats,
            isYoutube = info.extractor?.lowercase()?.contains("youtube") == true
        )
    }
}
