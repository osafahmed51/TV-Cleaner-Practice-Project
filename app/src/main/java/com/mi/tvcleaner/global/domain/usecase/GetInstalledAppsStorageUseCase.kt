package com.mi.tvcleaner.global.domain.usecase

import com.mi.tvcleaner.global.domain.model.AppStorageItem
import com.mi.tvcleaner.global.domain.repository.AppStorageRepository
import javax.inject.Inject

class GetInstalledAppsStorageUseCase @Inject constructor(
    private val appStorageRepository: AppStorageRepository,
) {
    suspend operator fun invoke(): List<AppStorageItem> =
        appStorageRepository.getInstalledAppsStorage()
}
