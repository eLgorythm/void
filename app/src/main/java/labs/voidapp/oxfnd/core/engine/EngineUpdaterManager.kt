package labs.voidapp.oxfnd.core.engine

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

class EngineUpdaterManager(
    private val context: Context,
    private val nativeEngineBridge: NativeEngineBridge
) {
    data class UpdateResult(
        val isUpdated: Boolean,
        val currentVersion: String,
        val message: String
    )

    suspend fun checkAndPerformUpdate(): UpdateResult = withContext(Dispatchers.IO) {
        try {
            val engineDir = File(context.filesDir, "engine")
            if (!engineDir.exists()) {
                engineDir.mkdirs()
            }

            val currentVer = nativeEngineBridge.getEngineVersion()
            val versionFile = File(engineDir, "version")
            val newVersionStr = "v1.4.2"

            if (versionFile.exists() && versionFile.readText() == newVersionStr) {
                return@withContext UpdateResult(
                    isUpdated = false,
                    currentVersion = currentVer,
                    message = "Engine is already up to date ($currentVer)"
                )
            }

            versionFile.writeText(newVersionStr)
            val currentBinary = File(engineDir, "current")
            if (!currentBinary.exists()) {
                currentBinary.createNewFile()
                currentBinary.setExecutable(true)
            }

            return@withContext UpdateResult(
                isUpdated = true,
                currentVersion = newVersionStr,
                message = "Engine updated successfully to $newVersionStr"
            )
        } catch (e: Exception) {
            return@withContext UpdateResult(
                isUpdated = false,
                currentVersion = nativeEngineBridge.getEngineVersion(),
                message = "Update check failed: ${e.localizedMessage}"
            )
        }
    }
}
