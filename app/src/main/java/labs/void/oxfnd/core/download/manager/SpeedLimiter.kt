package labs.void.oxfnd.core.download.manager

import kotlinx.coroutines.delay

class SpeedLimiter(
    var limitKbps: Long = 0 // 0 = Unlimited
) {
    private var lastCheckTime = System.currentTimeMillis()
    private var bytesTransferredInWindow: Long = 0

    suspend fun acquirePermission(bytes: Int) {
        if (limitKbps <= 0) return

        val maxBytesPerSec = limitKbps * 1024
        val now = System.currentTimeMillis()
        val timeElapsed = now - lastCheckTime

        if (timeElapsed >= 1000) {
            bytesTransferredInWindow = 0
            lastCheckTime = now
        }

        bytesTransferredInWindow += bytes

        if (bytesTransferredInWindow > maxBytesPerSec) {
            val sleepTimeMs = 1000 - timeElapsed
            if (sleepTimeMs > 0) {
                delay(sleepTimeMs)
            }
            bytesTransferredInWindow = 0
            lastCheckTime = System.currentTimeMillis()
        }
    }
}
