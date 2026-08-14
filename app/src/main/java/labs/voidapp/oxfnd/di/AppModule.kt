package labs.voidapp.oxfnd.di

import android.content.Context
import labs.voidapp.oxfnd.feature.browser.BrowserViewModel
import labs.voidapp.oxfnd.feature.downloader.DownloaderViewModel
import labs.voidapp.oxfnd.feature.history.HistoryViewModel
import labs.voidapp.oxfnd.feature.settings.SettingsViewModel

class AppModule(private val context: Context) {
    val databaseModule by lazy { DatabaseModule(context) }
    val networkModule by lazy { NetworkModule() }
    val engineModule by lazy { EngineModule(context) }
    val downloadModule by lazy {
        DownloadModule(
            context = context,
            downloadDao = databaseModule.downloadDao,
            engineBridge = engineModule.nativeEngineBridge,
            mediaEngine = engineModule.mediaEngine,
            httpClient = networkModule.downloadHttpClient
        )
    }

    val browserViewModel by lazy {
        BrowserViewModel()
    }

    val downloaderViewModel by lazy {
        DownloaderViewModel(
            repository = downloadModule.repository,
            downloadManager = downloadModule.downloadManager,
            addDownloadUseCase = downloadModule.addDownloadUseCase,
            pauseDownloadUseCase = downloadModule.pauseDownloadUseCase,
            resumeDownloadUseCase = downloadModule.resumeDownloadUseCase,
            cancelDownloadUseCase = downloadModule.cancelDownloadUseCase,
            retryDownloadUseCase = downloadModule.retryDownloadUseCase,
            deleteDownloadUseCase = downloadModule.deleteDownloadUseCase,
            getDownloadQueueUseCase = downloadModule.getDownloadQueueUseCase
        )
    }

    val historyViewModel by lazy {
        HistoryViewModel(
            repository = downloadModule.repository
        )
    }

    val settingsViewModel by lazy {
        SettingsViewModel(
            repository = downloadModule.repository,
            engineBridge = engineModule.nativeEngineBridge
        )
    }
}
