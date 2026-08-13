package labs.voidapp.oxfnd.core.download.domain.usecase

import labs.voidapp.oxfnd.core.download.domain.model.DownloadCategory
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
        thumbnail: String? = null,
        category: DownloadCategory = DownloadCategory.fromUrlOrFileName(url, fileName),
        isWifiOnly: Boolean = false,
        scheduledTime: String? = null,
        basePath: String = "/storage/emulated/0/Download/VOID"
    ): String {
        val id = UUID.randomUUID().toString()
        val categorySubfolder = if (category.folderName.isNotEmpty()) "/${category.folderName}" else ""
        val fullFilePath = "$basePath$categorySubfolder/$fileName"

        val initialStatus = when {
            isWifiOnly -> DownloadState.WAITING_FOR_WIFI
            scheduledTime != null -> DownloadState.SCHEDULED
            else -> DownloadState.QUEUED
        }

        val task = DownloadTask(
            id = id,
            url = url,
            fileName = fileName,
            filePath = fullFilePath,
            mimeType = mimeType,
            totalBytes = totalBytes,
            downloadedBytes = 0,
            status = initialStatus,
            quality = quality,
            thumbnail = thumbnail,
            category = category,
            isWifiOnly = isWifiOnly,
            scheduledTime = scheduledTime
        )
        repository.insertTask(task)
        return id
    }
}

