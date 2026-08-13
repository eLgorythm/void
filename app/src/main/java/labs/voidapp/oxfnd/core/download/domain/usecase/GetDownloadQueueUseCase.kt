package labs.voidapp.oxfnd.core.download.domain.usecase

import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow

class GetDownloadQueueUseCase(private val repository: DownloadRepository) {
    operator fun invoke(): Flow<List<DownloadTask>> {
        return repository.getAllDownloads()
    }
}
