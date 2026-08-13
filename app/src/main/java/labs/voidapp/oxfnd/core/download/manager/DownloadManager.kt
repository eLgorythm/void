package labs.voidapp.oxfnd.core.download.manager

import labs.voidapp.oxfnd.core.download.data.remote.DownloadHttpClient
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import labs.voidapp.oxfnd.core.engine.YtDlpManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DownloadManager(
    private val repository: DownloadRepository,
    private val httpClient: DownloadHttpClient,
    private val ytDlpManager: YtDlpManager,
    private val queue: DownloadQueue = DownloadQueue(),
    private val segmentManager: SegmentManager = SegmentManager(),
    private val progressTracker: ProgressTracker = ProgressTracker(),
    private val retryPolicy: RetryPolicy = RetryPolicy(),
    private val speedLimiter: SpeedLimiter = SpeedLimiter()
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeJobs = mutableMapOf<String, Job>()

    fun startDownload(task: DownloadTask) {
        if (activeJobs.containsKey(task.id)) return

        val job = scope.launch {
            try {
                repository.updateTaskStatus(task.id, DownloadState.DOWNLOADING.name)
                val outputDir = task.filePath.substringBeforeLast("/", task.filePath)
                val format = task.fileName.substringAfterLast(".").ifBlank { "mp4" }

                var lastBytes = 0L
                var lastTime = System.currentTimeMillis()

                val file = ytDlpManager.download(
                    url = task.url,
                    outputDir = outputDir,
                    quality = task.quality,
                    format = format,
                    processId = task.id,
                    onProgress = { progress, eta ->
                        val total = task.totalBytes.takeIf { it > 0 } ?: 1L
                        val downloaded = (total * progress / 100f).toLong()
                        val now = System.currentTimeMillis()
                        val speed = if (now > lastTime) {
                            ((downloaded - lastBytes) * 1000L / (now - lastTime)).coerceAtLeast(0L)
                        } else 0L
                        lastBytes = downloaded
                        lastTime = now
                        scope.launch {
                            repository.updateTaskProgress(
                                id = task.id,
                                downloadedBytes = downloaded,
                                speed = speed,
                                eta = eta
                            )
                        }
                    }
                )

                repository.updateTaskFilePath(task.id, file.absolutePath, file.length())
                repository.updateTaskStatus(task.id, DownloadState.COMPLETED.name)
            } catch (e: CancellationException) {
                repository.updateTaskStatus(task.id, DownloadState.PAUSED.name)
            } catch (e: Exception) {
                repository.updateTaskStatus(task.id, DownloadState.FAILED.name, e.localizedMessage)
            } finally {
                activeJobs.remove(task.id)
            }
        }

        activeJobs[task.id] = job
    }

    fun pauseDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        ytDlpManager.cancel(taskId)
        activeJobs.remove(taskId)
        scope.launch {
            repository.updateTaskStatus(taskId, DownloadState.PAUSED.name)
        }
    }

    fun cancelDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        ytDlpManager.cancel(taskId)
        activeJobs.remove(taskId)
        scope.launch {
            repository.updateTaskStatus(taskId, DownloadState.CANCELLED.name)
        }
    }

    fun retryDownload(task: DownloadTask) {
        cancelDownload(task.id)
        startDownload(task)
    }

    fun setSpeedLimitKbps(limitKbps: Long) {
        speedLimiter.limitKbps = limitKbps
    }
}