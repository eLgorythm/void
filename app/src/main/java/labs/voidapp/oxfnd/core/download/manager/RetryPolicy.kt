package labs.voidapp.oxfnd.core.download.manager

import kotlinx.coroutines.delay

class RetryPolicy(
    val maxRetries: Int = 3,
    val initialDelayMs: Long = 1000L,
    val maxDelayMs: Long = 10000L,
    val factor: Double = 2.0
) {
    suspend fun <T> executeWithRetry(
        onRetry: (attempt: Int, exception: Exception) -> Unit = { _, _ -> },
        block: suspend () -> T
    ): T {
        var currentDelay = initialDelayMs
        var attempt = 0

        while (true) {
            try {
                return block()
            } catch (e: Exception) {
                attempt++
                if (attempt > maxRetries) {
                    throw e
                }
                onRetry(attempt, e)
                delay(currentDelay)
                currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelayMs)
            }
        }
    }
}
