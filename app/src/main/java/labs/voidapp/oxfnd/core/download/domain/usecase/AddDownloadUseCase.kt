package labs.voidapp.oxfnd.core.download.domain.usecase

import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import java.util.UUID

class AddDownloadUseCase(private val repository: DownloadRepository) {
    suspend operator fun invoke(
        url: String,
        fileName: String,
        mimeType: String = "video/mp4",
        quality: String = "1080p",
        totalBytes: Long = 0,
        thumbnail: String? = null
    ): String {
        val id = UUID.randomUUID().toString()
        val task = DownloadTask(
            id = id,
            url = url,
            fileName = fileName,
            filePath = "/storage/emulated/0/Download/VOID/$fileName",
            mimeType = mimeType,
            totalBytes = totalBytes,
            downloadedBytes = 0,
            status = DownloadState.QUEUED,
            quality = quality,
            thumbnail = thumbnail
        )
        repository.insertTask(task)
        return id
    }
}
