package labs.voidapp.oxfnd.feature.downloader

import labs.voidapp.oxfnd.core.download.domain.model.DownloadCategory

sealed interface DownloaderIntent {
    data class EnterUrl(val url: String) : DownloaderIntent
    data class EnterBatchUrls(val urls: String) : DownloaderIntent
    data class SetBatchModeOpen(val isOpen: Boolean) : DownloaderIntent
    object ProcessBatchDownload : DownloaderIntent
    object AnalyzeUrl : DownloaderIntent
    object StartDownload : DownloaderIntent
    data class PauseDownload(val taskId: String) : DownloaderIntent
    data class ResumeDownload(val taskId: String) : DownloaderIntent
    data class CancelDownload(val taskId: String) : DownloaderIntent
    data class RetryDownload(val taskId: String) : DownloaderIntent
    data class RemoveDownload(val taskId: String) : DownloaderIntent
    data class ChangeQuality(val quality: String) : DownloaderIntent
    data class ChangeFormat(val format: String) : DownloaderIntent
    data class ToggleSlide(val index: Int) : DownloaderIntent
    object SelectAllSlides : DownloaderIntent
    data class SetSpeedLimit(val limitKbps: Long) : DownloaderIntent
    data class SelectCategoryFilter(val category: DownloadCategory) : DownloaderIntent
    data class ToggleWifiOnly(val enabled: Boolean) : DownloaderIntent
    data class ToggleScheduling(val enabled: Boolean, val startHour: Int = 1, val endHour: Int = 6) : DownloaderIntent
    data class ClipboardUrlDetected(val url: String) : DownloaderIntent
    object UseClipboardUrl : DownloaderIntent
    object DismissClipboardAlert : DownloaderIntent
    object DismissError : DownloaderIntent
}

sealed interface DownloaderEffect {
    data class ShowToast(val message: String) : DownloaderEffect
    object NavigateToHistory : DownloaderEffect
}

