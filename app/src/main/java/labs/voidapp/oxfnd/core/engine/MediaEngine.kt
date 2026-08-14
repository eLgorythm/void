package labs.voidapp.oxfnd.core.engine

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import java.io.File

interface MediaEngine {

    fun isReady(): Boolean

    fun supports(url: String): Boolean

    suspend fun extractMediaInfo(url: String): DownloadMetadata

    suspend fun download(
        url: String,
        outputDir: String,
        quality: String,
        format: String,
        processId: String,
        onProgress: (Float, Long) -> Unit,
        selectedSlides: List<Int> = emptyList()
    ): File

    fun cancel(processId: String)
}
