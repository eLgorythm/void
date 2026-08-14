package labs.voidapp.oxfnd.feature.downloader

import labs.voidapp.oxfnd.core.download.domain.model.DownloadCategory
import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask

data class DownloaderUiState(
    val urlInput: String = "",
    val batchUrlsInput: String = "",
    val isBatchModeOpen: Boolean = false,
    val isAnalyzing: Boolean = false,
    val mediaInfo: DownloadMetadata? = null,
    val selectedQuality: String = "1080p",
    val selectedFormat: String = "mp4",
    val selectedSlides: List<Int> = emptyList(),
    val speedLimitKbps: Long = 0,
    val selectedCategoryFilter: DownloadCategory = DownloadCategory.ALL,
    val wifiOnlyActive: Boolean = false,
    val scheduleEnabled: Boolean = false,
    val scheduleStartHour: Int = 1,
    val scheduleEndHour: Int = 6,
    val activeTasks: List<DownloadTask> = emptyList(),
    val detectedClipboardUrl: String? = null,
    val errorMessage: String? = null
)
