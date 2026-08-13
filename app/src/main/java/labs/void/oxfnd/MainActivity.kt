package labs.void.oxfnd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import labs.void.oxfnd.core.designsystem.theme.VOIDTheme
import labs.void.oxfnd.presentation.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate()
        enableEdgeToEdge()

        val appModule = (application as VoidApplication).appModule

        setContent {
            VOIDTheme {
                HomeScreen(
                    downloaderViewModel = appModule.downloaderViewModel,
                    historyViewModel = appModule.historyViewModel,
                    settingsViewModel = appModule.settingsViewModel
                )
            }
        }
    }
}
