package com.mi.tvcleaner.global.data.repository

import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.MediaStore
import com.mi.tvcleaner.global.domain.model.AppStorageItem
import com.mi.tvcleaner.global.domain.model.StorageOverview
import com.mi.tvcleaner.global.domain.repository.AppStorageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppStorageRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AppStorageRepository {

    private val packageManager: PackageManager = context.packageManager
    private val storageStatsManager: StorageStatsManager =
        context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
    private val usageStatsManager: UsageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    override fun hasUsageAccessPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override suspend fun getStorageOverview(apps: List<AppStorageItem>): StorageOverview =
        withContext(Dispatchers.IO) {
            val statFs = StatFs(Environment.getDataDirectory().absolutePath)
            val total = statFs.totalBytes
            val free = statFs.availableBytes
            val used = (total - free).coerceAtLeast(0L)
            val appsBytes = apps.sumOf { it.totalBytes }
            val mediaBytes = queryMediaBytes()
            val downloadsBytes = queryDownloadsBytes()
            val accounted = appsBytes + mediaBytes + downloadsBytes
            val otherBytes = (used - accounted).coerceAtLeast(0L)
            StorageOverview(
                totalBytes = total,
                usedBytes = used,
                freeBytes = free,
                totalCacheBytes = apps.sumOf { it.cacheBytes },
                appsBytes = appsBytes,
                mediaBytes = mediaBytes,
                downloadsBytes = downloadsBytes,
                otherBytes = otherBytes,
            )
        }

    override suspend fun getInstalledAppsStorage(): List<AppStorageItem> =
        withContext(Dispatchers.IO) {
            if (!hasUsageAccessPermission()) return@withContext emptyList()

            val now = System.currentTimeMillis()
            // Query a real window — begin=0 often returns empty on Android TV.
            val begin = now - 365L * 24L * 60L * 60L * 1000L
            val usageMap = usageStatsManager
                .queryUsageStats(UsageStatsManager.INTERVAL_BEST, begin, now)
                .orEmpty()
                .groupBy { it.packageName }
                .mapValues { (_, stats) -> stats.maxOf { it.lastTimeUsed } }

            val packages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            packages.mapNotNull { appInfo ->
                if (appInfo.packageName == context.packageName) return@mapNotNull null
                val storage = queryPackageStorage(appInfo) ?: return@mapNotNull null
                val label = packageManager.getApplicationLabel(appInfo).toString()
                val icon = runCatching { packageManager.getApplicationIcon(appInfo) }.getOrNull()
                val lastUsed = usageMap[appInfo.packageName] ?: 0L
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                AppStorageItem(
                    packageName = appInfo.packageName,
                    appName = label,
                    icon = icon,
                    appBytes = storage.appBytes,
                    dataBytes = storage.dataBytes,
                    cacheBytes = storage.cacheBytes,
                    lastUsedTimestamp = lastUsed,
                    isSystemApp = isSystem,
                )
            }.sortedByDescending { it.cacheBytes }
        }

    override suspend fun getCacheBytes(packageName: String): Long =
        withContext(Dispatchers.IO) {
            val appInfo = runCatching {
                packageManager.getApplicationInfo(packageName, 0)
            }.getOrNull() ?: return@withContext 0L
            queryPackageStorage(appInfo)?.cacheBytes ?: 0L
        }

    override suspend fun getMediaBytes(): Long =
        withContext(Dispatchers.IO) { queryMediaBytes() }

    override suspend fun getDownloadsBytes(): Long =
        withContext(Dispatchers.IO) { queryDownloadsBytes() }

    private data class PackageStorage(
        val appBytes: Long,
        val dataBytes: Long,
        val cacheBytes: Long,
    )

    private fun queryPackageStorage(appInfo: ApplicationInfo): PackageStorage? {
        return runCatching {
            val stats = storageStatsManager.queryStatsForPackage(
                StorageManager.UUID_DEFAULT,
                appInfo.packageName,
                android.os.Process.myUserHandle(),
            )
            PackageStorage(
                appBytes = stats.appBytes,
                dataBytes = stats.dataBytes,
                cacheBytes = stats.cacheBytes,
            )
        }.getOrNull()
    }

    private fun queryMediaBytes(): Long {
        val images = sumMediaColumn(MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        val video = sumMediaColumn(MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
        val audio = sumMediaColumn(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)
        return images + video + audio
    }

    private fun queryDownloadsBytes(): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            sumMediaColumn(MediaStore.Downloads.EXTERNAL_CONTENT_URI)
        } else {
            0L
        }
    }

    private fun sumMediaColumn(uri: Uri): Long {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)
                if (sizeIndex < 0) return@use 0L
                var total = 0L
                while (cursor.moveToNext()) {
                    total += cursor.getLong(sizeIndex).coerceAtLeast(0L)
                }
                total
            } ?: 0L
        }.getOrDefault(0L)
    }
}
