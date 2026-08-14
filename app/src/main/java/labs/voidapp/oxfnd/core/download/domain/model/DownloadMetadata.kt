package labs.voidapp.oxfnd.core.download.domain.model

data class DownloadMetadata(
    val title: String,
    val mediaType: String,
    val durationSeconds: Long = 0,
    val totalBytes: Long = 0,
    val bitrate: Int = 0,
    val resolution: String = "",
    val thumbnail: String = "",
    val formats: List<MediaFormatInfo> = emptyList(),
    val isYoutube: Boolean = false,
    val slides: List<MediaSlide> = emptyList()
)

data class MediaSlide(
    val type: String,
    val url: String,
    val thumbnail: String = ""
)

data class MediaFormatInfo(
    val formatId: String,
    val extension: String,
    val resolution: String,
    val filesize: Long,
    val qualityNote: String
)
