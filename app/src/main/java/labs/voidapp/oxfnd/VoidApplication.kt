package labs.voidapp.oxfnd

import android.app.Application
import android.util.Log
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import labs.voidapp.oxfnd.di.AppModule

class VoidApplication : Application() {
    lateinit var appModule: AppModule
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appModule = AppModule(this)
        initDownloadEngine()
    }

    private fun initDownloadEngine() {
        appScope.launch {
            try {
                YoutubeDL.getInstance().init(applicationContext)
                try {
                    FFmpeg.getInstance().init(applicationContext)
                } catch (e: Exception) {
                    Log.w("VOID_ENGINE", "FFmpeg init failed, audio extraction disabled", e)
                }
                Log.i("VOID_ENGINE", "yt-dlp engine ready: ${YoutubeDL.getInstance().version(applicationContext)}")
                updateYoutubeDl()
            } catch (e: Exception) {
                Log.e("VOID_ENGINE", "Failed to init yt-dlp engine", e)
            }
        }
    }

    private suspend fun updateYoutubeDl() {
        try {
            val status = YoutubeDL.getInstance().updateYoutubeDL(
                applicationContext,
                YoutubeDL.UpdateChannel.STABLE
            )
            Log.i(
                "VOID_ENGINE",
                "yt-dlp update: ${status ?: "NONE"} (now ${YoutubeDL.getInstance().version(applicationContext)})"
            )
        } catch (e: Exception) {
            Log.w("VOID_ENGINE", "yt-dlp update failed, using bundled version", e)
        }
    }
}
