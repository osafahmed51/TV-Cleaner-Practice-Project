package com.mi.tvcleaner.global.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mi.tvcleaner.global.domain.model.AppStorageItem
import com.mi.tvcleaner.global.domain.model.StorageOverview
import com.mi.tvcleaner.global.domain.repository.AppStorageRepository
import com.mi.tvcleaner.global.domain.usecase.GetInstalledAppsStorageUseCase
import com.mi.tvcleaner.global.domain.usecase.GetStorageOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val overview: StorageOverview = StorageOverview(),
    val apps: List<AppStorageItem> = emptyList(),
    val hasUsageAccess: Boolean = false,
    val isLoading: Boolean = true,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val appStorageRepository: AppStorageRepository,
    private val getInstalledAppsStorageUseCase: GetInstalledAppsStorageUseCase,
    private val getStorageOverviewUseCase: GetStorageOverviewUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val hasAccess = appStorageRepository.hasUsageAccessPermission()
            _uiState.update { it.copy(hasUsageAccess = hasAccess, isLoading = true) }
            if (!hasAccess) {
                val overview = getStorageOverviewUseCase()
                _uiState.update {
                    it.copy(overview = overview, isLoading = false, apps = emptyList())
                }
                return@launch
            }
            val apps = getInstalledAppsStorageUseCase()
            val overview = getStorageOverviewUseCase(apps)
            _uiState.update {
                it.copy(
                    apps = apps,
                    overview = overview,
                    isLoading = false,
                    hasUsageAccess = true,
                )
            }
        }
    }
}
