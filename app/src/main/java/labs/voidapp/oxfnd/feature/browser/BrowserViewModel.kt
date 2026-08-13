package labs.voidapp.oxfnd.feature.browser

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SniffedMedia(
    val url: String,
    val title: String,
    val mimeType: String,
    val quality: String = "1080p",
    val estimatedSizeMb: Double = 0.0
)

data class BrowserUiState(
    val currentUrl: String = "https://www.google.com",
    val inputUrl: String = "https://www.google.com",
    val isLoading: Boolean = false,
    val pageTitle: String = "",
    val sniffedMediaList: List<SniffedMedia> = emptyList(),
    val isSnifferSheetOpen: Boolean = false
)

class BrowserViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    fun navigateToUrl(url: String) {
        var formattedUrl = url.trim()
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            formattedUrl = if (formattedUrl.contains(".") && !formattedUrl.contains(" ")) {
                "https://$formattedUrl"
            } else {
                "https://www.google.com/search?q=${java.net.URLEncoder.encode(formattedUrl, "UTF-8")}"
            }
        }
        _uiState.update {
            it.copy(
                currentUrl = formattedUrl,
                inputUrl = formattedUrl,
                sniffedMediaList = emptyList(),
                isSnifferSheetOpen = false
            )
        }
    }

    fun updateInputUrl(url: String) {
        _uiState.update { it.copy(inputUrl = url) }
    }

    fun onPageStarted(url: String) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                inputUrl = url,
                isLoading = true,
                sniffedMediaList = emptyList()
            )
        }
    }

    fun onPageFinished(url: String, title: String?) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                inputUrl = url,
                isLoading = false,
                pageTitle = title ?: ""
            )
        }
    }

    fun onResourceIntercepted(url: String) {
        val lowerUrl = url.lowercase()
        val extension = lowerUrl.substringAfterLast(".").substringBefore("?")
        val isMedia = extension in listOf("mp4", "m3u8", "webm", "mp3", "m4a", "aac", "flac", "zip", "apk", "pdf") ||
                lowerUrl.contains(".m3u8") || lowerUrl.contains("videoplayback") || lowerUrl.contains(".mp4")

        if (isMedia) {
            val existing = _uiState.value.sniffedMediaList
            if (existing.none { it.url == url }) {
                val mimeType = when {
                    extension in listOf("mp4", "webm") || url.contains("video") -> "video/mp4"
                    extension in listOf("m3u8") -> "application/x-mpegURL"
                    extension in listOf("mp3", "m4a", "aac") -> "audio/mpeg"
                    else -> "application/octet-stream"
                }
                val title = url.substringAfterLast("/").substringBefore("?").ifBlank { _uiState.value.pageTitle.ifBlank { "Media File" } }
                val newItem = SniffedMedia(
                    url = url,
                    title = title,
                    mimeType = mimeType,
                    quality = if (url.contains("1080")) "1080p" else if (url.contains("720")) "720p" else "HD Auto"
                )
                _uiState.update {
                    it.copy(sniffedMediaList = it.sniffedMediaList + newItem)
                }
            }
        }
    }

    fun toggleSnifferSheet(open: Boolean) {
        _uiState.update { it.copy(isSnifferSheetOpen = open) }
    }
}
