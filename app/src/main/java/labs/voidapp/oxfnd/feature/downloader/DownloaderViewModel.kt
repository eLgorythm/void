package labs.voidapp.oxfnd.feature.downloader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.usecase.AddDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.CancelDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.DeleteDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.GetDownloadQueueUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.PauseDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.ResumeDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.RetryDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import labs.voidapp.oxfnd.core.download.manager.DownloadManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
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
                _uiState.update { it.copy(activeTasks = tasks) }
            }
        }
    }

    fun onIntent(intent: DownloaderIntent) {
        when (intent) {
            is DownloaderIntent.EnterUrl -> {
                _uiState.update { it.copy(urlInput = intent.url, errorMessage = null) }
            }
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
                _uiState.update { it.copy(selectedFormat = intent.format) }
            }
            is DownloaderIntent.SetSpeedLimit -> {
                _uiState.update { it.copy(speedLimitKbps = intent.limitKbps) }
                downloadManager.setSpeedLimitKbps(intent.limitKbps)
            }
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
                        selectedQuality = metadata.resolution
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

    private fun startDownload() {
        val media = uiState.value.mediaInfo ?: return
        val url = uiState.value.urlInput.ifBlank { "https://example.com/media.mp4" }

        viewModelScope.launch {
            val fileName = "${media.title.replace(" ", "_")}.${uiState.value.selectedFormat}"
            val taskId = addDownloadUseCase(
                url = url,
                fileName = fileName,
                quality = uiState.value.selectedQuality,
                totalBytes = media.totalBytes,
                thumbnail = media.thumbnail
            )
            _uiState.update { it.copy(urlInput = "", mediaInfo = null) }
            _effect.emit(DownloaderEffect.ShowToast("Download queued: $fileName"))

            val task = uiState.value.activeTasks.find { it.id == taskId }
            if (task != null) {
                downloadManager.startDownload(task)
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
            val task = uiState.value.activeTasks.find { it.id == taskId }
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
            val task = uiState.value.activeTasks.find { it.id == taskId }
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
