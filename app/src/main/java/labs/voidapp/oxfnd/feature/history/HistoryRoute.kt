package labs.voidapp.oxfnd.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistoryRoute(
    viewModel: HistoryViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryScreen(
        state = uiState,
        onClearHistory = viewModel::clearHistory,
        onDeleteItem = viewModel::deleteItem,
        modifier = modifier
    )
}
