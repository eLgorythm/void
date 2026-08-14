package labs.voidapp.oxfnd.core.engine

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata

class NativeEngineBridge(
    private val mediaEngine: MediaEngine
) {

    fun getEngineVersion(): String {
        return if (mediaEngine.isReady()) {
            "RapidAPI (real-time)"
        } else {
            "initializing engine..."
        }
    }

    suspend fun extractMediaInfo(url: String): DownloadMetadata {
        return mediaEngine.extractMediaInfo(url)
    }
}
