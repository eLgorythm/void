package labs.voidapp.oxfnd

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import labs.voidapp.oxfnd.core.designsystem.theme.VOIDTheme
import labs.voidapp.oxfnd.feature.downloader.DownloaderIntent
import labs.voidapp.oxfnd.presentation.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appModule = (application as VoidApplication).appModule

        handleIncomingIntent(intent, appModule)

        setContent {
            VOIDTheme {
                HomeScreen(
                    downloaderViewModel = appModule.downloaderViewModel,
                    browserViewModel = appModule.browserViewModel,
                    historyViewModel = appModule.historyViewModel,
                    settingsViewModel = appModule.settingsViewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val appModule = (application as VoidApplication).appModule
        handleIncomingIntent(intent, appModule)
    }

    private fun handleIncomingIntent(intent: Intent?, appModule: labs.voidapp.oxfnd.di.AppModule) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                if ("text/plain" == intent.type) {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!sharedText.isNullOrEmpty()) {
                        val extractedUrl = extractFirstUrl(sharedText)
                        if (extractedUrl != null) {
                            appModule.downloaderViewModel.onIntent(DownloaderIntent.EnterUrl(extractedUrl))
                        }
                    }
                }
            }
            Intent.ACTION_VIEW -> {
                val dataUri = intent.dataString
                if (!dataUri.isNullOrEmpty()) {
                    appModule.downloaderViewModel.onIntent(DownloaderIntent.EnterUrl(dataUri))
                }
            }
        }
    }

    private fun extractFirstUrl(text: String): String? {
        val parts = text.split("\\s+".toRegex())
        return parts.find { it.startsWith("http://") || it.startsWith("https://") }
    }
}
