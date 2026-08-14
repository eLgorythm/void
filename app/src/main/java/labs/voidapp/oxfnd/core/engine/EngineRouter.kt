package labs.voidapp.oxfnd.core.engine

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import java.io.File

/**
 * Routes a URL to the correct engine.
 * Order: direct file -> platform engines (YouTube, Instagram, TikTok, Facebook, Twitter/X, WeChat).
 */
class EngineRouter(
    private val directFileEngine: DirectFileEngine,
    private val platformEngines: List<MediaEngine>
) : MediaEngine {

    override fun isReady(): Boolean = platformEngines.any { it.isReady() }

    override fun supports(url: String): Boolean =
        directFileEngine.supports(url) || platformEngines.any { it.supports(url) }

    private fun engineFor(url: String): MediaEngine {
        if (directFileEngine.supports(url)) return directFileEngine
        return platformEngines.firstOrNull { it.supports(url) }
            ?: throw IllegalArgumentException("Unsupported URL: $url")
    }

    override suspend fun extractMediaInfo(url: String): DownloadMetadata =
        engineFor(url).extractMediaInfo(url)

    override suspend fun download(
        url: String,
        outputDir: String,
        quality: String,
        format: String,
        processId: String,
        onProgress: (Float, Long) -> Unit,
        selectedSlides: List<Int>
    ): File =
        engineFor(url).download(url, outputDir, quality, format, processId, onProgress, selectedSlides)

    override fun cancel(processId: String) {
        directFileEngine.cancel(processId)
        platformEngines.forEach { it.cancel(processId) }
    }
}
