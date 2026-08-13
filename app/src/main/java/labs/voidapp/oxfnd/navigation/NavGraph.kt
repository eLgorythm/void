package labs.voidapp.oxfnd.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import labs.voidapp.oxfnd.feature.browser.BrowserScreen
import labs.voidapp.oxfnd.feature.browser.BrowserViewModel
import labs.voidapp.oxfnd.feature.downloader.DownloaderIntent
import labs.voidapp.oxfnd.feature.downloader.DownloaderRoute
import labs.voidapp.oxfnd.feature.downloader.DownloaderViewModel
import labs.voidapp.oxfnd.feature.history.HistoryRoute
import labs.voidapp.oxfnd.feature.history.HistoryViewModel
import labs.voidapp.oxfnd.feature.settings.SettingsRoute
import labs.voidapp.oxfnd.feature.settings.SettingsViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    downloaderViewModel: DownloaderViewModel,
    browserViewModel: BrowserViewModel,
    historyViewModel: HistoryViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "downloader",
        modifier = modifier
    ) {
        composable("downloader") {
            DownloaderRoute(
                viewModel = downloaderViewModel,
                onNavigateToHistory = {
                    navController.navigate("history")
                }
            )
        }
        composable("browser") {
            BrowserScreen(
                viewModel = browserViewModel,
                onSendToDownloader = { mediaUrl ->
                    downloaderViewModel.onIntent(DownloaderIntent.EnterUrl(mediaUrl))
                    navController.navigate("downloader") {
                        popUpTo("downloader") { inclusive = true }
                    }
                }
            )
        }
        composable("history") {
            HistoryRoute(
                viewModel = historyViewModel
            )
        }
        composable("settings") {
            SettingsRoute(
                viewModel = settingsViewModel
            )
        }
    }
}
