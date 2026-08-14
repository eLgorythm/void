package labs.voidapp.oxfnd.feature.downloader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.usecase.AddDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.CancelDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.DeleteDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.GetDownloadQueueUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.PauseDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.ResumeDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.RetryDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import labs.voidapp.oxfnd.core.download.manager.DownloadEvent
import labs.voidapp.oxfnd.core.download.manager.DownloadManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DownloaderViewModel(
    private val repository: DownloadRepository,
    private val downloadManager: DownloadManager,
    private val addDownloadUseCase: AddDownloadUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val cancelDownloadUseCase: CancelDownloadUseCase,
    private val retryDownloadUseCase: RetryDownloadUseCase,
    private val deleteDownloadUseCase: DeleteDownloadUseCase,
    private val getDownloadQueueUseCase: GetDownloadQueueUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DownloaderUiState())
    val uiState: StateFlow<DownloaderUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<DownloaderEffect>()
    val effect: SharedFlow<DownloaderEffect> = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            getDownloadQueueUseCase().collect { tasks ->
                _uiState.update {
                    it.copy(activeTasks = tasks.filterNot { task ->
                        task.status == DownloadState.COMPLETED
                    })
                }
            }
        }
        viewModelScope.launch {
            downloadManager.events.collect { event ->
                when (event) {
                    is DownloadEvent.Started -> {
                        _effect.emit(DownloaderEffect.ShowToast("Download dimulai: ${event.fileName}"))
                    }
                    is DownloadEvent.Completed -> {
                        _effect.emit(DownloaderEffect.ShowToast("Download selesai: ${event.fileName}"))
                    }
                    is DownloadEvent.Failed -> {
                        _effect.emit(DownloaderEffect.ShowToast("Download gagal: ${event.fileName} — ${event.message}"))
                    }
                }
            }
        }
    }

    fun onIntent(intent: DownloaderIntent) {
        when (intent) {
            is DownloaderIntent.EnterUrl -> {
                _uiState.update { it.copy(urlInput = sanitizeUrl(intent.url), errorMessage = null) }
            }
            is DownloaderIntent.EnterBatchUrls -> {
                _uiState.update { it.copy(batchUrlsInput = intent.urls, errorMessage = null) }
            }
            is DownloaderIntent.SetBatchModeOpen -> {
                _uiState.update { it.copy(isBatchModeOpen = intent.isOpen) }
            }
            DownloaderIntent.ProcessBatchDownload -> processBatchDownload()
            DownloaderIntent.AnalyzeUrl -> analyzeUrl()
            DownloaderIntent.StartDownload -> startDownload()
            is DownloaderIntent.PauseDownload -> pauseDownload(intent.taskId)
            is DownloaderIntent.ResumeDownload -> resumeDownload(intent.taskId)
            is DownloaderIntent.CancelDownload -> cancelDownload(intent.taskId)
            is DownloaderIntent.RetryDownload -> retryDownload(intent.taskId)
            is DownloaderIntent.RemoveDownload -> removeDownload(intent.taskId)
            is DownloaderIntent.ChangeQuality -> {
                _uiState.update { it.copy(selectedQuality = intent.quality) }
            }
            is DownloaderIntent.ChangeFormat -> {
                val format = intent.format
                val quality = if (format == "mp3") {
                    "Audio"
                } else {
                    uiState.value.mediaInfo?.resolution ?: "1080p"
                }
                _uiState.update { it.copy(selectedFormat = format, selectedQuality = quality) }
            }
            is DownloaderIntent.SetSpeedLimit -> {
                _uiState.update { it.copy(speedLimitKbps = intent.limitKbps) }
                downloadManager.setSpeedLimitKbps(intent.limitKbps)
            }
            is DownloaderIntent.ToggleSlide -> {
                val media = uiState.value.mediaInfo
                val all = media?.slides?.indices?.toList() ?: emptyList()
                val current = uiState.value.selectedSlides
                val newSel = if (current.isEmpty()) {
                    all - intent.index
                } else if (intent.index in current) {
                    current - intent.index
                } else {
                    current + intent.index
                }
                _uiState.update { it.copy(selectedSlides = newSel) }
            }
            DownloaderIntent.SelectAllSlides -> {
                _uiState.update { it.copy(selectedSlides = emptyList()) }
            }
            is DownloaderIntent.SelectCategoryFilter -> {
                _uiState.update { it.copy(selectedCategoryFilter = intent.category) }
            }
            is DownloaderIntent.ToggleWifiOnly -> {
                _uiState.update { it.copy(wifiOnlyActive = intent.enabled) }
                viewModelScope.launch {
                    _effect.emit(
                        DownloaderEffect.ShowToast(
                            if (intent.enabled) "Wi-Fi Only Mode Enabled" else "Wi-Fi Only Mode Disabled"
                        )
                    )
                }
            }
            is DownloaderIntent.ToggleScheduling -> {
                _uiState.update {
                    it.copy(
                        scheduleEnabled = intent.enabled,
                        scheduleStartHour = intent.startHour,
                        scheduleEndHour = intent.endHour
                    )
                }
                viewModelScope.launch {
                    _effect.emit(
                        DownloaderEffect.ShowToast(
                            if (intent.enabled) "Download Schedule Set (${intent.startHour}:00 - ${intent.endHour}:00)" else "Schedule Disabled"
                        )
                    )
                }
            }
            is DownloaderIntent.ClipboardUrlDetected -> {
                val clean = sanitizeUrl(intent.url)
                if (_uiState.value.detectedClipboardUrl != clean && _uiState.value.urlInput != clean) {
                    _uiState.update { it.copy(detectedClipboardUrl = clean) }
                }
            }
            DownloaderIntent.UseClipboardUrl -> {
                val url = _uiState.value.detectedClipboardUrl ?: return
                _uiState.update { it.copy(urlInput = url, detectedClipboardUrl = null) }
                analyzeUrl()
            }
            DownloaderIntent.DismissClipboardAlert -> {
                _uiState.update { it.copy(detectedClipboardUrl = null) }
            }
            DownloaderIntent.DismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun processBatchDownload() {
        val rawInput = _uiState.value.batchUrlsInput.trim()
        if (rawInput.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Batch links cannot be empty") }
            return
        }

        val urls = rawInput.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() && (it.startsWith("http://") || it.startsWith("https://")) }

        if (urls.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No valid HTTP/HTTPS URLs found") }
            return
        }

        viewModelScope.launch {
            val isWifi = _uiState.value.wifiOnlyActive
            val isScheduled = _uiState.value.scheduleEnabled
            val schedTime = if (isScheduled) "${_uiState.value.scheduleStartHour}:00" else null

            var addedCount = 0
            urls.forEachIndexed { index, url ->
                val fileName = url.substringAfterLast("/").takeIf { it.isNotBlank() && it.contains(".") }
                    ?: "batch_download_${System.currentTimeMillis()}_${index + 1}.mp4"

                val taskId = addDownloadUseCase(
                    url = url,
                    fileName = fileName,
                    isWifiOnly = isWifi,
                    scheduledTime = schedTime
                )
                addedCount++

                if (!isWifi && !isScheduled) {
                    val task = repository.getDownloadById(taskId).first()
                    if (task != null) {
                        downloadManager.startDownload(task)
                    }
                }
            }

            _uiState.update {
                it.copy(
                    batchUrlsInput = "",
                    isBatchModeOpen = false,
                    errorMessage = null
                )
            }
            _effect.emit(DownloaderEffect.ShowToast("Batch queued: $addedCount files auto-categorized"))
        }
    }


    private fun analyzeUrl() {
        val url = uiState.value.urlInput.trim()
        if (url.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "URL cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, errorMessage = null) }
            val result = repository.analyzeUrl(url)
            result.onSuccess { metadata ->
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        mediaInfo = metadata,
                        selectedQuality = metadata.resolution,
                        selectedSlides = emptyList()
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = "Analysis failed: ${err.localizedMessage}"
                    )
                }
            }
        }
    }

    private fun sanitizeUrl(raw: String): String {
        val match = Regex("""https?://[^\s]+""").find(raw) ?: return raw.trim()
        return match.value.trimEnd('.', ',', ';', '!', '?', ')', '>', '"', '\'', ']', '}')
    }

    private fun startDownload() {
        val media = uiState.value.mediaInfo ?: return
        val url = uiState.value.urlInput.ifBlank { "https://example.com/media.mp4" }

        viewModelScope.launch {
            val fileName = if (media.isYoutube) {
                "${media.title.replace(" ", "_")}.${uiState.value.selectedFormat}"
            } else {
                media.title.replace(" ", "_")
            }
            val taskId = addDownloadUseCase(
                url = url,
                fileName = fileName,
                quality = uiState.value.selectedQuality,
                totalBytes = media.totalBytes,
                thumbnail = media.thumbnail
            )
            _uiState.update { it.copy(urlInput = "", mediaInfo = null) }
            _effect.emit(DownloaderEffect.ShowToast("Download queued: $fileName"))

            val task = repository.getDownloadById(taskId).first()
            if (task != null) {
                downloadManager.startDownload(task, uiState.value.selectedSlides)
            }
        }
    }

    private fun pauseDownload(taskId: String) {
        viewModelScope.launch {
            pauseDownloadUseCase(taskId)
            downloadManager.pauseDownload(taskId)
        }
    }

    private fun resumeDownload(taskId: String) {
        viewModelScope.launch {
            resumeDownloadUseCase(taskId)
            val task = repository.getDownloadById(taskId).first()
            if (task != null) {
                downloadManager.startDownload(task)
            }
        }
    }

    private fun cancelDownload(taskId: String) {
        viewModelScope.launch {
            cancelDownloadUseCase(taskId)
            downloadManager.cancelDownload(taskId)
        }
    }

    private fun retryDownload(taskId: String) {
        viewModelScope.launch {
            retryDownloadUseCase(taskId)
            val task = repository.getDownloadById(taskId).first()
            if (task != null) {
                downloadManager.retryDownload(task)
            }
        }
    }

    private fun removeDownload(taskId: String) {
        viewModelScope.launch {
            deleteDownloadUseCase(taskId)
        }
    }
}
