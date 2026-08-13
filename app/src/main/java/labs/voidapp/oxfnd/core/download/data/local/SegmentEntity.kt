package labs.voidapp.oxfnd.core.download.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "download_segments")
data class SegmentEntity(
    @PrimaryKey val id: String,
    val downloadId: String,
    val segmentIndex: Int,
    val startByte: Long,
    val endByte: Long,
    val downloadedBytes: Long,
    val status: String
)
