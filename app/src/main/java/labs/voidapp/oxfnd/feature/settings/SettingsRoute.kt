package labs.voidapp.oxfnd.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        state = uiState,
        onUpdateSettings = viewModel::updateSettings,
        onCheckEngineUpdate = viewModel::checkForEngineUpdates,
        modifier = modifier
    )
}
