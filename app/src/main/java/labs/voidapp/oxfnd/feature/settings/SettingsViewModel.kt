package labs.voidapp.oxfnd.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import labs.voidapp.oxfnd.core.download.domain.model.DownloadSettings
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import labs.voidapp.oxfnd.core.engine.EngineUpdaterManager
import labs.voidapp.oxfnd.core.engine.NativeEngineBridge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: DownloadSettings = DownloadSettings(),
    val engineVersion: String = "v1.4.2-native",
    val isUpdatingEngine: Boolean = false,
    val updateStatusMessage: String? = null
)

class SettingsViewModel(
    private val repository: DownloadRepository,
    private val engineBridge: NativeEngineBridge,
    private val updaterManager: EngineUpdaterManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(engineVersion = engineBridge.getEngineVersion()) }
            repository.getSettings().collect { setts ->
                _uiState.update { it.copy(settings = setts) }
            }
        }
    }

    fun updateSettings(newSettings: DownloadSettings) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
            _uiState.update { it.copy(settings = newSettings) }
        }
    }

    fun checkForEngineUpdates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingEngine = true, updateStatusMessage = "Checking for engine updates...") }
            val result = updaterManager.checkAndPerformUpdate()
            _uiState.update {
                it.copy(
                    isUpdatingEngine = false,
                    engineVersion = result.currentVersion,
                    updateStatusMessage = result.message
                )
            }
        }
    }
}
