package labs.voidapp.oxfnd.core.download.data.local

import androidx.room.TypeConverter
import labs.voidapp.oxfnd.core.download.domain.model.DownloadState

class Converters {
    @TypeConverter
    fun fromDownloadState(state: DownloadState): String = state.name

    @TypeConverter
    fun toDownloadState(value: String): DownloadState {
        return try {
            DownloadState.valueOf(value)
        } catch (e: Exception) {
            DownloadState.FAILED
        }
    }
}
