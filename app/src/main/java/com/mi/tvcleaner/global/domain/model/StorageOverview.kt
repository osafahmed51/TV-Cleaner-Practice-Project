package com.mi.tvcleaner.global.domain.model

data class StorageOverview(
    val totalBytes: Long = 0L,
    val usedBytes: Long = 0L,
    val freeBytes: Long = 0L,
    val totalCacheBytes: Long = 0L,
    val appsBytes: Long = 0L,
    val mediaBytes: Long = 0L,
    val downloadsBytes: Long = 0L,
    val otherBytes: Long = 0L,
) {
    val reclaimableBytes: Long
        get() = totalCacheBytes

    val usedPercent: Float
        get() = if (totalBytes <= 0L) 0f else (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)

    val categoryTotalBytes: Long
        get() = (appsBytes + mediaBytes + downloadsBytes + otherBytes).coerceAtLeast(1L)
}
