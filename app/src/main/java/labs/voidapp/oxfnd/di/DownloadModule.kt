package labs.voidapp.oxfnd.di

import labs.voidapp.oxfnd.core.download.data.DownloadRepositoryImpl
import labs.voidapp.oxfnd.core.download.data.local.DownloadDao
import labs.voidapp.oxfnd.core.download.data.remote.DownloadHttpClient
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import labs.voidapp.oxfnd.core.download.domain.usecase.AddDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.CancelDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.DeleteDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.GetDownloadProgressUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.GetDownloadQueueUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.PauseDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.ResumeDownloadUseCase
import labs.voidapp.oxfnd.core.download.domain.usecase.RetryDownloadUseCase
import labs.voidapp.oxfnd.core.download.manager.DownloadManager
import labs.voidapp.oxfnd.core.engine.NativeEngineBridge
import labs.voidapp.oxfnd.core.engine.YtDlpManager

class DownloadModule(
    downloadDao: DownloadDao,
    engineBridge: NativeEngineBridge,
    ytDlpManager: YtDlpManager,
    httpClient: DownloadHttpClient
) {
    val repository: DownloadRepository by lazy {
        DownloadRepositoryImpl(downloadDao, engineBridge)
    }

    val downloadManager: DownloadManager by lazy {
        DownloadManager(
            repository = repository,
            httpClient = httpClient,
            ytDlpManager = ytDlpManager
        )
    }

    val addDownloadUseCase: AddDownloadUseCase by lazy { AddDownloadUseCase(repository) }
    val pauseDownloadUseCase: PauseDownloadUseCase by lazy { PauseDownloadUseCase(repository) }
    val resumeDownloadUseCase: ResumeDownloadUseCase by lazy { ResumeDownloadUseCase(repository) }
    val cancelDownloadUseCase: CancelDownloadUseCase by lazy { CancelDownloadUseCase(repository) }
    val retryDownloadUseCase: RetryDownloadUseCase by lazy { RetryDownloadUseCase(repository) }
    val deleteDownloadUseCase: DeleteDownloadUseCase by lazy { DeleteDownloadUseCase(repository) }
    val getDownloadQueueUseCase: GetDownloadQueueUseCase by lazy { GetDownloadQueueUseCase(repository) }
    val getDownloadProgressUseCase: GetDownloadProgressUseCase by lazy { GetDownloadProgressUseCase(repository) }
}
