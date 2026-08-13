package labs.voidapp.oxfnd.feature.downloader

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask

data class DownloaderUiState(
    val urlInput: String = "",
    val isAnalyzing: Boolean = false,
    val mediaInfo: DownloadMetadata? = null,
    val selectedQuality: String = "1080p",
    val selectedFormat: String = "mp4",
    val speedLimitKbps: Long = 0,
    val activeTasks: List<DownloadTask> = emptyList(),
    val errorMessage: String? = null
)
