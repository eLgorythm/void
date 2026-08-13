package labs.voidapp.oxfnd.core.download.domain.model

enum class StorageType {
    DEFAULT,
    DOCUMENTS,
    MOVIES,
    CUSTOM_SAF
}

data class DownloadSettings(
    val downloadPath: String = "/storage/emulated/0/Download/VOID",
    val downloadUri: String? = null,
    val storageType: StorageType = StorageType.DEFAULT,
    val maxSimultaneousDownloads: Int = 3,
    val segmentsPerDownload: Int = 8,
    val speedLimitKbps: Int = 0, // 0 = unlimited
    val wifiOnly: Boolean = false,
    val autoCategorize: Boolean = true,
    val scheduleEnabled: Boolean = false,
    val scheduleStartHour: Int = 1, // 01:00 AM
    val scheduleEndHour: Int = 6    // 06:00 AM
) {
    val displayLocation: String
        get() = when (storageType) {
            StorageType.CUSTOM_SAF -> downloadUri?.let { "SAF: $it" } ?: downloadPath
            else -> downloadPath
        }
}

