package labs.voidapp.oxfnd.feature.downloader

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DownloaderRoute(
    viewModel: DownloaderViewModel,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DownloaderEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                DownloaderEffect.NavigateToHistory -> {
                    onNavigateToHistory()
                }
            }
        }
    }

    DownloaderScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}
