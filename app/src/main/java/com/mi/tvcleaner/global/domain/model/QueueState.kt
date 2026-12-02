package com.mi.tvcleaner.global.domain.model

data class QueueState(
    val activeQueue: List<AppStorageItem> = emptyList(),
    val currentIndex: Int = 0,
    val totalFreedBytes: Long = 0L,
    val initialCacheBytes: Long = 0L,
    val isRunning: Boolean = false,
    val isComplete: Boolean = false,
) {
    val currentApp: AppStorageItem?
        get() = activeQueue.getOrNull(currentIndex)

    val stepLabel: String
        get() = if (activeQueue.isEmpty()) {
            "0 / 0"
        } else {
            "${(currentIndex + 1).coerceAtMost(activeQueue.size)} / ${activeQueue.size}"
        }

    val hasNext: Boolean
        get() = currentIndex + 1 < activeQueue.size
}
