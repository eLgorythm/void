package labs.void.oxfnd.core.download.domain.model

data class DownloadSettings(
    val defaultDownloadPath: String = "/storage/emulated/0/Download/VOID",
    val maxConcurrentDownloads: Int = 3,
    val maxConnectionsPerDownload: Int = 4,
    val autoRetry: Boolean = true,
    val maxRetryCount: Int = 3,
    val speedLimitKbps: Long = 0, // 0 = unlimited
    val autoResumeOnWifi: Boolean = true,
    val dynamicEngineUpdate: Boolean = true,
    val amoledMode: Boolean = true
)
