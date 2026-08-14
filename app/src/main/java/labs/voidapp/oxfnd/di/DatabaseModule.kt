package labs.voidapp.oxfnd.di

import android.content.Context
import androidx.room.Room
import labs.voidapp.oxfnd.core.download.data.local.DownloadDao
import labs.voidapp.oxfnd.core.download.data.local.DownloadDatabase

class DatabaseModule(private val context: Context) {
    val database: DownloadDatabase by lazy {
        Room.databaseBuilder(
            context,
            DownloadDatabase::class.java,
            "void_downloads.db"
        )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    }

    val downloadDao: DownloadDao by lazy {
        database.downloadDao()
    }
}
