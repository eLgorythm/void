package labs.voidapp.oxfnd.core.download.manager

import labs.voidapp.oxfnd.core.download.domain.model.DownloadSegment
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import java.io.File
import java.io.RandomAccessFile
import java.util.UUID

class SegmentManager {

    fun createSegments(downloadId: String, totalBytes: Long, segmentCount: Int): List<DownloadSegment> {
        if (totalBytes <= 0 || segmentCount <= 1) {
            return listOf(
                DownloadSegment(
                    id = UUID.randomUUID().toString(),
                    downloadId = downloadId,
                    segmentIndex = 0,
                    startByte = 0,
                    endByte = (totalBytes - 1).coerceAtLeast(0),
                    downloadedBytes = 0,
                    status = DownloadState.QUEUED
                )
            )
        }

        val segmentSize = totalBytes / segmentCount
        val segments = mutableListOf<DownloadSegment>()

        for (i in 0 until segmentCount) {
            val start = i * segmentSize
            val end = if (i == segmentCount - 1) totalBytes - 1 else (start + segmentSize - 1)
            segments.add(
                DownloadSegment(
                    id = UUID.randomUUID().toString(),
                    downloadId = downloadId,
                    segmentIndex = i,
                    startByte = start,
                    endByte = end,
                    downloadedBytes = 0,
                    status = DownloadState.QUEUED
                )
            )
        }

        return segments
    }

    fun mergeSegments(targetFile: File, segmentFiles: List<File>): Boolean {
        try {
            if (targetFile.exists()) {
                targetFile.delete()
            }
            targetFile.parentFile?.mkdirs()

            RandomAccessFile(targetFile, "rw").use { output ->
                for (segFile in segmentFiles) {
                    if (segFile.exists()) {
                        RandomAccessFile(segFile, "r").use { input ->
                            val buffer = ByteArray(8192)
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                            }
                        }
                        segFile.delete()
                    }
                }
            }
            return true
        } catch (e: Exception) {
            return false
        }
    }
}
