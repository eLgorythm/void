package labs.void.oxfnd.core.download.domain.model

enum class DownloadState {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
    RETRYING
}
