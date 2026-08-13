package labs.voidapp.oxfnd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import labs.voidapp.oxfnd.core.designsystem.theme.VOIDTheme
import labs.voidapp.oxfnd.presentation.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
