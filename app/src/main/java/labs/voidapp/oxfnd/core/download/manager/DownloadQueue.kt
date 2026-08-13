package labs.voidapp.oxfnd.core.download.manager

import labs.voidapp.oxfnd.core.download.domain.model.DownloadState
import labs.voidapp.oxfnd.core.download.domain.model.DownloadTask
import java.util.concurrent.ConcurrentLinkedQueue

class DownloadQueue {
    private val queue = ConcurrentLinkedQueue<DownloadTask>()

    fun enqueue(task: DownloadTask) {
        if (queue.none { it.id == task.id }) {
            queue.add(task)
        }
    }

    fun pollNext(maxConcurrent: Int, activeCount: Int): DownloadTask? {
        if (activeCount >= maxConcurrent) return null
        return queue.poll()
    }

    fun remove(taskId: String): Boolean {
        return queue.removeIf { it.id == taskId }
    }

    fun clear() {
        queue.clear()
    }

    fun getAllInQueue(): List<DownloadTask> {
        return queue.toList()
    }
}
