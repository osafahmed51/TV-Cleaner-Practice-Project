package com.mi.tvcleaner.global.domain.usecase

import com.mi.tvcleaner.global.domain.model.AppStorageItem
import com.mi.tvcleaner.global.domain.model.StorageOverview
import com.mi.tvcleaner.global.domain.repository.AppStorageRepository
import javax.inject.Inject

class GetStorageOverviewUseCase @Inject constructor(
    private val appStorageRepository: AppStorageRepository,
) {
    suspend operator fun invoke(
        apps: List<AppStorageItem> = emptyList(),
    ): StorageOverview = appStorageRepository.getStorageOverview(apps)
}
