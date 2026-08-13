package labs.voidapp.oxfnd.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val completedDownloads: List<DownloadTask> = emptyList(),
    val isLoading: Boolean = false
)

class HistoryViewModel(
    private val repository: DownloadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getCompletedDownloads().collect { list ->
                _uiState.update { it.copy(completedDownloads = list) }
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }
}
