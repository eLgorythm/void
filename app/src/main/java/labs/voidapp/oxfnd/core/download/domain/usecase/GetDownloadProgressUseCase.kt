package labs.voidapp.oxfnd.core.download.domain.usecase

import labs.voidapp.oxfnd.core.download.domain.model.DownloadProgress
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow

class GetDownloadProgressUseCase(private val repository: DownloadRepository) {
    operator fun invoke(id: String): Flow<DownloadProgress?> {
        return repository.getDownloadProgress(id)
    }
}
