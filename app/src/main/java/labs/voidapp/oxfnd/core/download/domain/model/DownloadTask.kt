package labs.voidapp.oxfnd.core.download.domain.model

data class DownloadTask(
    val id: String,
    val url: String,
    val fileName: String,
    val filePath: String,
    val mimeType: String,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val status: DownloadState,
    val speed: Long = 0,
    val eta: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val errorMessage: String? = null,
    val etag: String? = null,
    val lastModified: String? = null,
    val supportsResume: Boolean = true,
    val segmentCount: Int = 4,
    val quality: String = "1080p",
    val thumbnail: String? = null,
    val segments: List<DownloadSegment> = emptyList(),
    val category: DownloadCategory = DownloadCategory.OTHER,
    val isWifiOnly: Boolean = false,
    val scheduledTime: String? = null
) {
    val progressPercent: Float
        get() = if (totalBytes > 0) downloadedBytes.toFloat() / totalBytes.toFloat() else 0f
}
