package labs.voidapp.oxfnd.core.download.domain.model

enum class DownloadCategory(
    val displayName: String,
    val folderName: String
) {
    ALL("All", ""),
    VIDEOS("Videos", "Videos"),
    MUSIC("Music", "Music"),
    IMAGES("Images", "Images"),
    DOCUMENTS("Documents", "Documents"),
    OTHER("General", "General");

    companion object {
        fun fromUrlOrFileName(url: String, fileName: String = ""): DownloadCategory {
            val name = (fileName.ifBlank { url }).lowercase()
            return when {
                name.endsWith(".mp4") || name.endsWith(".mkv") || name.endsWith(".avi") ||
                        name.endsWith(".mov") || name.endsWith(".webm") || name.endsWith(".m3u8") ||
                        name.contains("youtube") || name.contains("vimeo") || name.contains("video") -> VIDEOS

                name.endsWith(".mp3") || name.endsWith(".m4a") || name.endsWith(".aac") ||
                        name.endsWith(".flac") || name.endsWith(".wav") || name.endsWith(".ogg") ||
                        name.endsWith(".opus") || name.contains("audio") || name.contains("music") -> MUSIC

                name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") ||
                        name.endsWith(".gif") || name.endsWith(".webp") || name.endsWith(".svg") -> IMAGES

                name.endsWith(".pdf") || name.endsWith(".zip") || name.endsWith(".rar") ||
                        name.endsWith(".7z") || name.endsWith(".tar") || name.endsWith(".doc") ||
                        name.endsWith(".docx") || name.endsWith(".epub") || name.endsWith(".txt") ||
                        name.endsWith(".apk") -> DOCUMENTS

                else -> OTHER
            }
        }
    }
}
