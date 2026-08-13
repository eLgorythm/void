package labs.voidapp.oxfnd.core.download.domain.model

enum class DownloadState {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
    RETRYING,
    WAITING_FOR_WIFI,
    SCHEDULED
}
