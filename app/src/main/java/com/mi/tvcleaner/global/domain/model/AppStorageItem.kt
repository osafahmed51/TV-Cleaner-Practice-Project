package com.mi.tvcleaner.global.domain.model

import android.graphics.drawable.Drawable

data class AppStorageItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
    val appBytes: Long = 0L,
    val dataBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val lastUsedTimestamp: Long = 0L,
    val isSystemApp: Boolean = false,
) {
    val totalBytes: Long
        get() = appBytes + dataBytes + cacheBytes
}
