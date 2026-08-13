package labs.voidapp.oxfnd.feature.downloader

sealed interface DownloaderIntent {
    data class EnterUrl(val url: String) : DownloaderIntent
    object AnalyzeUrl : DownloaderIntent
    object StartDownload : DownloaderIntent
    data class PauseDownload(val taskId: String) : DownloaderIntent
    data class ResumeDownload(val taskId: String) : DownloaderIntent
    data class CancelDownload(val taskId: String) : DownloaderIntent
    data class RetryDownload(val taskId: String) : DownloaderIntent
    data class RemoveDownload(val taskId: String) : DownloaderIntent
    data class ChangeQuality(val quality: String) : DownloaderIntent
    data class ChangeFormat(val format: String) : DownloaderIntent
    data class SetSpeedLimit(val limitKbps: Long) : DownloaderIntent
}

sealed interface DownloaderEffect {
    data class ShowToast(val message: String) : DownloaderEffect
    object NavigateToHistory : DownloaderEffect
}
