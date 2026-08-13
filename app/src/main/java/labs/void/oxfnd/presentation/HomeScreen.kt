package labs.void.oxfnd.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import labs.void.oxfnd.core.designsystem.components.VoidNavigationBar
import labs.void.oxfnd.core.designsystem.theme.PitchBlack
import labs.void.oxfnd.feature.downloader.DownloaderViewModel
import labs.void.oxfnd.feature.history.HistoryViewModel
import labs.void.oxfnd.feature.settings.SettingsViewModel
import labs.void.oxfnd.navigation.NavGraph

@Composable
fun HomeScreen(
    downloaderViewModel: DownloaderViewModel,
    historyViewModel: HistoryViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "downloader"

    Scaffold(
        bottomBar = {
            VoidNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        },
        containerColor = PitchBlack,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack)
                .padding(innerPadding)
        ) {
            NavGraph(
                navController = navController,
                downloaderViewModel = downloaderViewModel,
                historyViewModel = historyViewModel,
                settingsViewModel = settingsViewModel
            )
        }
    }
}
