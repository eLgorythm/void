package labs.voidapp.oxfnd

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import labs.voidapp.oxfnd.core.designsystem.theme.VOIDTheme
import labs.voidapp.oxfnd.feature.downloader.DownloaderIntent
import labs.voidapp.oxfnd.presentation.HomeScreen

class MainActivity : ComponentActivity() {

    private var clipboardListener: ClipboardManager.OnPrimaryClipChangedListener? = null

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appModule = (application as VoidApplication).appModule

        requestRuntimePermissions()
        handleIncomingIntent(intent, appModule)
        setupClipboardObserver(appModule)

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

    override fun onResume() {
        super.onResume()
        val appModule = (application as VoidApplication).appModule
        checkClipboardForMediaUrl(appModule)
    }

    override fun onDestroy() {
        super.onDestroy()
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboardListener?.let { clipboard?.removePrimaryClipChangedListener(it) }
    }

    private fun requestRuntimePermissions() {
        val permissions = mutableListOf<String>().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
                add(Manifest.permission.READ_MEDIA_VIDEO)
                add(Manifest.permission.READ_MEDIA_AUDIO)
                add(Manifest.permission.READ_MEDIA_IMAGES)
            } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    private fun setupClipboardObserver(appModule: labs.voidapp.oxfnd.di.AppModule) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
            checkClipboardForMediaUrl(appModule)
        }
        clipboard?.addPrimaryClipChangedListener(clipboardListener)
    }

    private fun checkClipboardForMediaUrl(appModule: labs.voidapp.oxfnd.di.AppModule) {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
            if (clipboard.hasPrimaryClip()) {
                val clip = clipboard.primaryClip
                if (clip != null && clip.itemCount > 0) {
                    val text = clip.getItemAt(0).text?.toString()
                    if (!text.isNullOrBlank()) {
                        val url = extractFirstUrl(text)
                        if (url != null) {
                            appModule.downloaderViewModel.onIntent(DownloaderIntent.ClipboardUrlDetected(url))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore security/permission exceptions on certain Android versions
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
        return parts
            .find { it.startsWith("http://") || it.startsWith("https://") }
            ?.trimEnd('.', ',', ';', '!', '?', ')', '>', '"', '\'', ']', '}')
    }
}
