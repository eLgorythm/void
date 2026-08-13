package labs.voidapp.oxfnd.core.download.manager

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf

class DownloadScheduler(private val context: Context) {

    fun scheduleBackgroundDownload(taskId: String, requireWifi: Boolean = false) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (requireWifi) NetworkType.UNMETERED else NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf("TASK_ID" to taskId))
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    fun cancelScheduledDownload(taskId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag(taskId)
    }
}
