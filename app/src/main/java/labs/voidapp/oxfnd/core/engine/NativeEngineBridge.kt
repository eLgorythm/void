package labs.voidapp.oxfnd.core.engine

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata

class NativeEngineBridge(
    private val ytDlpManager: YtDlpManager
) {

    fun getEngineVersion(): String {
        return if (ytDlpManager.isReady()) {
            "yt-dlp (real-time)"
        } else {
            "initializing engine..."
        }
    }

    suspend fun extractMediaInfo(url: String): DownloadMetadata {
        return ytDlpManager.extractMediaInfo(url)
    }
}
