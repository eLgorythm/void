package labs.void.oxfnd.core.download.domain.usecase

import labs.void.oxfnd.core.download.domain.model.DownloadState
import labs.void.oxfnd.core.download.domain.repository.DownloadRepository

class PauseDownloadUseCase(private val repository: DownloadRepository) {
    suspend operator fun invoke(id: String) {
        repository.updateTaskStatus(id, DownloadState.PAUSED.name)
    }
}
