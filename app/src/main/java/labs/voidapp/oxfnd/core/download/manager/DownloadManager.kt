package labs.voidapp.oxfnd.core.download.manager

import labs.voidapp.oxfnd.core.download.data.remote.DownloadHttpClient
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import labs.voidapp.oxfnd.core.engine.MediaEngine
import labs.voidapp.oxfnd.core.notification.DownloadNotificationManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed interface DownloadEvent {
    data class Started(val fileName: String) : DownloadEvent
    data class Completed(val fileName: String) : DownloadEvent
    data class Failed(val fileName: String, val message: String) : DownloadEvent
}

class DownloadManager(
    private val repository: DownloadRepository,
    private val httpClient: DownloadHttpClient,
    private val mediaEngine: MediaEngine,
    private val notificationManager: DownloadNotificationManager,
    private val queue: DownloadQueue = DownloadQueue(),
    private val segmentManager: SegmentManager = SegmentManager(),
    private val progressTracker: ProgressTracker = ProgressTracker(),
    private val retryPolicy: RetryPolicy = RetryPolicy(),
    private val speedLimiter: SpeedLimiter = SpeedLimiter()
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeJobs = mutableMapOf<String, Job>()

    private val _events = MutableSharedFlow<DownloadEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<DownloadEvent> = _events.asSharedFlow()

    fun startDownload(task: DownloadTask, selectedSlides: List<Int> = emptyList()) {
        if (activeJobs.containsKey(task.id)) return

        val job = scope.launch {
            try {
                repository.updateTaskStatus(task.id, DownloadState.DOWNLOADING.name)
                _events.tryEmit(DownloadEvent.Started(task.fileName))
                notificationManager.showStarted(task.id, task.fileName)
                val outputDir = task.filePath.substringBeforeLast("/", task.filePath)
                val format = task.fileName.substringAfterLast(".").ifBlank { "mp4" }

                var lastBytes = 0L
                var lastTime = System.currentTimeMillis()
                var lastProgressTime = 0L

                val file = mediaEngine.download(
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

                        if (now - lastProgressTime >= PROGRESS_THROTTLE_MS || progress >= 99.9f) {
                            lastProgressTime = now
                            scope.launch {
                                repository.updateTaskProgress(
                                    id = task.id,
                                    downloadedBytes = downloaded,
                                    speed = speed,
                                    eta = eta
                                )
                            }
                            notificationManager.showProgress(
                                id = task.id,
                                title = task.fileName,
                                percent = progress.toInt().coerceIn(0, 100)
                            )
                        }
                    },
                    selectedSlides = selectedSlides
                )

                repository.updateTaskFilePath(task.id, file.absolutePath, file.length())
                repository.updateTaskStatus(task.id, DownloadState.COMPLETED.name)
                _events.tryEmit(DownloadEvent.Completed(task.fileName))
                notificationManager.showCompleted(task.id, task.fileName)
            } catch (e: CancellationException) {
                repository.updateTaskStatus(task.id, DownloadState.PAUSED.name)
                notificationManager.cancel(task.id)
            } catch (e: Exception) {
                repository.updateTaskStatus(task.id, DownloadState.FAILED.name, e.localizedMessage)
                _events.tryEmit(DownloadEvent.Failed(task.fileName, e.localizedMessage ?: "Unknown error"))
                notificationManager.cancel(task.id)
            } finally {
                activeJobs.remove(task.id)
            }
        }

        activeJobs[task.id] = job
    }

    fun pauseDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        mediaEngine.cancel(taskId)
        activeJobs.remove(taskId)
        notificationManager.cancel(taskId)
        scope.launch {
            repository.updateTaskStatus(taskId, DownloadState.PAUSED.name)
        }
    }

    fun cancelDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        mediaEngine.cancel(taskId)
        activeJobs.remove(taskId)
        notificationManager.cancel(taskId)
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

    companion object {
        private const val PROGRESS_THROTTLE_MS = 150L
    }
}