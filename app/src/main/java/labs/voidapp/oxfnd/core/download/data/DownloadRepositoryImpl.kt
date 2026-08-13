package labs.voidapp.oxfnd.core.download.data

import labs.voidapp.oxfnd.core.download.data.local.DownloadDao
import labs.voidapp.oxfnd.core.download.data.local.DownloadEntity
import labs.voidapp.oxfnd.core.download.data.local.SegmentEntity
import labs.voidapp.oxfnd.core.download.domain.model.DownloadMetadata
import labs.voidapp.oxfnd.core.download.domain.model.DownloadProgress
import labs.voidapp.oxfnd.core.download.domain.model.DownloadSegment
import labs.voidapp.oxfnd.core.download.domain.model.DownloadSettings
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import labs.voidapp.oxfnd.core.download.domain.repository.DownloadRepository
import labs.voidapp.oxfnd.core.engine.NativeEngineBridge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class DownloadRepositoryImpl(
    private val dao: DownloadDao,
    private val engineBridge: NativeEngineBridge
) : DownloadRepository {

    private val settingsFlow = MutableStateFlow(DownloadSettings())

    override fun getAllDownloads(): Flow<List<DownloadTask>> {
        return dao.getAllDownloads().map { list -> list.map { it.toDomain() } }
    }

    override fun getActiveDownloads(): Flow<List<DownloadTask>> {
        return dao.getActiveDownloads().map { list -> list.map { it.toDomain() } }
    }

    override fun getCompletedDownloads(): Flow<List<DownloadTask>> {
        return dao.getCompletedDownloads().map { list -> list.map { it.toDomain() } }
    }

    override fun getDownloadById(id: String): Flow<DownloadTask?> {
        return dao.getDownloadById(id).map { it?.toDomain() }
    }

    override fun getDownloadProgress(id: String): Flow<DownloadProgress?> {
        return dao.getDownloadById(id).map { entity ->
            entity?.let {
                DownloadProgress(
                    downloadId = it.id,
                    downloadedBytes = it.downloadedBytes,
                    totalBytes = it.totalBytes,
                    speedBytesPerSec = it.speed,
                    etaSeconds = it.eta,
                    state = try { DownloadState.valueOf(it.status) } catch (e: Exception) { DownloadState.FAILED }
                )
            }
        }
    }

    override suspend fun insertTask(task: DownloadTask) {
        dao.insertTask(task.toEntity())
    }

    override suspend fun updateTaskStatus(id: String, status: String, error: String?) {
        dao.updateTaskStatus(id, status, error)
    }

    override suspend fun updateTaskProgress(id: String, downloadedBytes: Long, speed: Long, eta: Long) {
        dao.updateTaskProgress(id, downloadedBytes, speed, eta)
    }

    override suspend fun updateTaskFilePath(id: String, filePath: String, totalBytes: Long) {
        dao.updateTaskFilePath(id, filePath, totalBytes)
    }

    override suspend fun deleteTask(id: String) {
        dao.deleteTask(id)
        dao.deleteSegmentsForTask(id)
    }

    override suspend fun clearHistory() {
        dao.clearCompletedHistory()
    }

    override suspend fun saveSegments(segments: List<DownloadSegment>) {
        dao.insertSegments(segments.map { it.toEntity() })
    }

    override suspend fun getSegmentsForTask(downloadId: String): List<DownloadSegment> {
        return dao.getSegmentsForTask(downloadId).map { it.toDomain() }
    }

    override suspend fun analyzeUrl(url: String): Result<DownloadMetadata> {
        return try {
            val metadata = engineBridge.extractMediaInfo(url)
            Result.success(metadata)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getSettings(): Flow<DownloadSettings> = settingsFlow

    override suspend fun updateSettings(settings: DownloadSettings) {
        settingsFlow.value = settings
    }

    private fun DownloadEntity.toDomain(): DownloadTask {
        return DownloadTask(
            id = id,
            url = url,
            fileName = fileName,
            filePath = filePath,
            mimeType = mimeType,
            totalBytes = totalBytes,
            downloadedBytes = downloadedBytes,
            status = try { DownloadState.valueOf(status) } catch (e: Exception) { DownloadState.FAILED },
            speed = speed,
            eta = eta,
            createdAt = createdAt,
            updatedAt = updatedAt,
            errorMessage = errorMessage,
            etag = etag,
            lastModified = lastModified,
            supportsResume = supportsResume,
            segmentCount = segmentCount,
            quality = quality,
            thumbnail = thumbnail
        )
    }

    private fun DownloadTask.toEntity(): DownloadEntity {
        return DownloadEntity(
            id = id,
            url = url,
            fileName = fileName,
            filePath = filePath,
            mimeType = mimeType,
            totalBytes = totalBytes,
            downloadedBytes = downloadedBytes,
            status = status.name,
            speed = speed,
            eta = eta,
            createdAt = createdAt,
            updatedAt = updatedAt,
            errorMessage = errorMessage,
            etag = etag,
            lastModified = lastModified,
            supportsResume = supportsResume,
            segmentCount = segmentCount,
            quality = quality,
            thumbnail = thumbnail
        )
    }

    private fun SegmentEntity.toDomain(): DownloadSegment {
        return DownloadSegment(
            id = id,
            downloadId = downloadId,
            segmentIndex = segmentIndex,
            startByte = startByte,
            endByte = endByte,
            downloadedBytes = downloadedBytes,
            status = try { DownloadState.valueOf(status) } catch (e: Exception) { DownloadState.FAILED }
        )
    }

    private fun DownloadSegment.toEntity(): SegmentEntity {
        return SegmentEntity(
            id = id,
            downloadId = downloadId,
            segmentIndex = segmentIndex,
            startByte = startByte,
            endByte = endByte,
            downloadedBytes = downloadedBytes,
            status = status.name
        )
    }
}
