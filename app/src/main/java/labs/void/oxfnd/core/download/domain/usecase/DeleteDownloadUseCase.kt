package labs.void.oxfnd.core.download.domain.usecase

import labs.void.oxfnd.core.download.domain.repository.DownloadRepository

class DeleteDownloadUseCase(private val repository: DownloadRepository) {
    suspend operator fun invoke(id: String) {
        repository.deleteTask(id)
    }
}
