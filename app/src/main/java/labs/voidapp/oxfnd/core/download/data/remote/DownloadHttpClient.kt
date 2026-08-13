package labs.voidapp.oxfnd.core.download.data.remote

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

data class HeadInfo(
    val contentLength: Long,
    val supportsRange: Boolean,
    val mimeType: String,
    val etag: String?,
    val lastModified: String?
)

class DownloadHttpClient(private val client: OkHttpClient = defaultClient()) {

    companion object {
        fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }

    @Throws(IOException::class)
    fun fetchHeadInfo(url: String): HeadInfo {
        val request = Request.Builder()
            .url(url)
            .head()
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) VOID-Downloader/1.0")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}: ${response.message}")
            }

            val acceptRanges = response.header("Accept-Ranges")
            val contentLengthStr = response.header("Content-Length")
            val contentLength = contentLengthStr?.toLongOrNull() ?: -1L
            val supportsRange = acceptRanges?.lowercase() == "bytes" && contentLength > 0
            val contentType = response.header("Content-Type") ?: "application/octet-stream"
            val etag = response.header("ETag")
            val lastModified = response.header("Last-Modified")

            return HeadInfo(
                contentLength = contentLength,
                supportsRange = supportsRange,
                mimeType = contentType,
                etag = etag,
                lastModified = lastModified
            )
        }
    }

    @Throws(IOException::class)
    fun executeRangeRequest(url: String, startByte: Long, endByte: Long): Response {
        val request = Request.Builder()
            .url(url)
            .header("Range", "bytes=$startByte-$endByte")
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) VOID-Downloader/1.0")
            .build()

        return client.newCall(request).execute()
    }
}
