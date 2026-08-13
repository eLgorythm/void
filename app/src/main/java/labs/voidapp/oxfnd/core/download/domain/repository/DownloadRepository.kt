package labs.voidapp.oxfnd.core.download.domain.repository

import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.DownloadProgress
import labs.voidapp.oxfnd.core.download.domain.model.DownloadSegment
import labs.voidapp.oxfnd.core.download.domain.model.DownloadSettings
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    fun getAllDownloads(): Flow<List<DownloadTask>>
    fun getActiveDownloads(): Flow<List<DownloadTask>>
    fun getCompletedDownloads(): Flow<List<DownloadTask>>
    fun getDownloadById(id: String): Flow<DownloadTask?>
    fun getDownloadProgress(id: String): Flow<DownloadProgress?>

    suspend fun insertTask(task: DownloadTask)
    suspend fun updateTaskStatus(id: String, status: String, error: String? = null)
    suspend fun updateTaskProgress(id: String, downloadedBytes: Long, speed: Long, eta: Long)
    suspend fun updateTaskFilePath(id: String, filePath: String, totalBytes: Long)
    suspend fun deleteTask(id: String)
    suspend fun clearHistory()

    suspend fun saveSegments(segments: List<DownloadSegment>)
    suspend fun getSegmentsForTask(downloadId: String): List<DownloadSegment>

    suspend fun analyzeUrl(url: String): Result<DownloadMetadata>

    fun getSettings(): Flow<DownloadSettings>
    suspend fun updateSettings(settings: DownloadSettings)
}
