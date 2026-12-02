package com.mi.tvcleaner.global.domain.repository

import com.mi.tvcleaner.global.domain.model.AppStorageItem
import com.mi.tvcleaner.global.domain.model.StorageOverview

interface AppStorageRepository {
    fun hasUsageAccessPermission(): Boolean
    suspend fun getStorageOverview(apps: List<AppStorageItem> = emptyList()): StorageOverview
    suspend fun getInstalledAppsStorage(): List<AppStorageItem>
    suspend fun getCacheBytes(packageName: String): Long
    suspend fun getMediaBytes(): Long
    suspend fun getDownloadsBytes(): Long
}
