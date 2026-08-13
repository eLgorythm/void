package labs.voidapp.oxfnd.core.download.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String,
    val url: String,
    val fileName: String,
    val filePath: String,
    val mimeType: String,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val status: String,
    val speed: Long = 0,
    val eta: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val errorMessage: String? = null,
    val etag: String? = null,
    val lastModified: String? = null,
    val supportsResume: Boolean = true,
    val segmentCount: Int = 4,
    val quality: String = "1080p",
    val thumbnail: String? = null
)
