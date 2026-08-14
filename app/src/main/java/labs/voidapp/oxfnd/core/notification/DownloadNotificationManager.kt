package labs.voidapp.oxfnd.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import labs.voidapp.oxfnd.MainActivity
import labs.voidapp.oxfnd.R

class DownloadNotificationManager(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Downloads",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Download progress and completion"
            setShowBadge(false)
        }
        notificationManager.createNotificationChannel(channel)
    }

    fun showStarted(id: String, title: String) {
        notificationManager.notify(idOf(id), baseBuilder()
            .setContentTitle("Downloading")
            .setContentText(title)
            .setOngoing(true)
            .setProgress(0, 0, true)
            .build())
    }

    fun showProgress(id: String, title: String, percent: Int) {
        notificationManager.notify(idOf(id), baseBuilder()
            .setContentTitle("Downloading · $title")
            .setContentText("$percent%")
            .setOngoing(true)
            .setProgress(100, percent.coerceIn(0, 100), false)
            .build())
    }

    fun showCompleted(id: String, title: String) {
        notificationManager.notify(idOf(id), baseBuilder()
            .setContentTitle("Download selesai")
            .setContentText(title)
            .setOngoing(false)
            .setProgress(0, 0, false)
            .setAutoCancel(true)
            .build())
    }

    fun cancel(id: String) {
        notificationManager.cancel(idOf(id))
    }

    private fun baseBuilder(): NotificationCompat.Builder {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setSubText(context.getString(R.string.app_name))
            .setOnlyAlertOnce(true)
    }

    private fun idOf(id: String): Int = id.hashCode()

    companion object {
        const val CHANNEL_ID = "downloads"
    }
}