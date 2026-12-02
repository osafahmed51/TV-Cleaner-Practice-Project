package com.mi.tvcleaner.global.domain.usecase

import com.mi.tvcleaner.global.domain.repository.AppStorageRepository
import javax.inject.Inject
import kotlin.math.max

class CalculateFreedDeltaUseCase @Inject constructor(
    private val appStorageRepository: AppStorageRepository,
) {
    suspend operator fun invoke(packageName: String, initialCacheBytes: Long): Long {
        val newCache = appStorageRepository.getCacheBytes(packageName)
        return max(0L, initialCacheBytes - newCache)
    }
}
