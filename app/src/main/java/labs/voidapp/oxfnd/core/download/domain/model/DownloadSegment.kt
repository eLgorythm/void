package labs.voidapp.oxfnd.core.download.domain.model

data class DownloadSegment(
    val id: String,
    val downloadId: String,
    val segmentIndex: Int,
    val startByte: Long,
    val endByte: Long,
    val downloadedBytes: Long,
    val status: DownloadState
) {
    val progress: Float
        get() {
            val total = endByte - startByte + 1
            return if (total > 0) downloadedBytes.toFloat() / total.toFloat() else 0f
        }
}
