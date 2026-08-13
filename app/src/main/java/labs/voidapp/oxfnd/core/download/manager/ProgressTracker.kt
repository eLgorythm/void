package labs.voidapp.oxfnd.core.download.manager

import labs.voidapp.oxfnd.core.download.domain.model.DownloadProgress
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState

class ProgressTracker {
    private var lastBytes: Long = 0
    private var lastTimeMs: Long = System.currentTimeMillis()
    private val speedHistory = ArrayDeque<Long>(5)

    fun calculateProgress(
        downloadId: String,
        currentBytes: Long,
        totalBytes: Long,
        state: DownloadState
    ): DownloadProgress {
        val now = System.currentTimeMillis()
        val timeDeltaSec = (now - lastTimeMs) / 1000.0

        val currentSpeed = if (timeDeltaSec > 0.2) {
            val bytesDelta = currentBytes - lastBytes
            val speed = (bytesDelta / timeDeltaSec).toLong().coerceAtLeast(0)
            lastBytes = currentBytes
            lastTimeMs = now

            if (speedHistory.size >= 5) speedHistory.removeFirst()
            speedHistory.addLast(speed)
            speedHistory.average().toLong()
        } else {
            speedHistory.average().toLong().coerceAtLeast(0)
        }

        val remainingBytes = (totalBytes - currentBytes).coerceAtLeast(0)
        val etaSeconds = if (currentSpeed > 0) remainingBytes / currentSpeed else 0L

        return DownloadProgress(
            downloadId = downloadId,
            downloadedBytes = currentBytes,
            totalBytes = totalBytes,
            speedBytesPerSec = currentSpeed,
            etaSeconds = etaSeconds,
            state = state
        )
    }

    fun reset() {
        lastBytes = 0
        lastTimeMs = System.currentTimeMillis()
        speedHistory.clear()
    }
}
