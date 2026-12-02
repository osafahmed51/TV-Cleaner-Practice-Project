package com.mi.tvcleaner.global.presentation.screens.apps

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mi.tvcleaner.global.domain.model.AppStorageItem
import com.mi.tvcleaner.global.domain.model.QueueState
import com.mi.tvcleaner.global.domain.usecase.CalculateFreedDeltaUseCase
import com.mi.tvcleaner.global.domain.usecase.GetInstalledAppsStorageUseCase
import com.mi.tvcleaner.global.util.AppLimits
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AppFilter {
    LARGEST_CACHE,
    LARGEST_TOTAL,
    UNUSED_15_DAYS,
}

data class AppManagerUiState(
    val apps: List<AppStorageItem> = emptyList(),
    val filter: AppFilter = AppFilter.LARGEST_CACHE,
    val selected: Set<String> = emptySet(),
    val focusedPackage: String? = null,
    val isLoading: Boolean = true,
    val queue: QueueState = QueueState(),
    val showGuidedModal: Boolean = false,
    val showComplete: Boolean = false,
    val awaitingSettingsReturn: Boolean = false,
)

sealed interface AppManagerEvent {
    data class OpenAppInfo(val packageName: String) : AppManagerEvent
    data class OpenUninstall(val packageName: String) : AppManagerEvent
}

@HiltViewModel
class AppManagerViewModel @Inject constructor(
    private val getInstalledAppsStorageUseCase: GetInstalledAppsStorageUseCase,
    private val calculateFreedDeltaUseCase: CalculateFreedDeltaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppManagerUiState())
    val uiState: StateFlow<AppManagerUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AppManagerEvent>()
    val events: SharedFlow<AppManagerEvent> = _events.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val apps = runCatching { getInstalledAppsStorageUseCase() }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    apps = apps,
                    isLoading = false,
                    focusedPackage = it.focusedPackage
                        ?.takeIf { pkg -> apps.any { app -> app.packageName == pkg } }
                        ?: apps.firstOrNull()?.packageName,
                )
            }
        }
    }

    fun onScreenResumed() {
        if (_uiState.value.awaitingSettingsReturn) {
            onResumeFromSettings()
        } else if (!_uiState.value.showGuidedModal && !_uiState.value.showComplete) {
            refresh()
        }
    }

    fun setFilter(filter: AppFilter) {
        _uiState.update { it.copy(filter = filter, selected = emptySet()) }
    }

    fun filteredApps(): List<AppStorageItem> {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val threshold = AppLimits.UNUSED_DAYS_THRESHOLD * 24L * 60L * 60L * 1000L
        return when (state.filter) {
            AppFilter.LARGEST_CACHE -> state.apps.sortedByDescending { it.cacheBytes }
            AppFilter.LARGEST_TOTAL -> state.apps
                .filter { !it.isSystemApp }
                .sortedByDescending { it.totalBytes }
            AppFilter.UNUSED_15_DAYS -> state.apps
                .filter { !it.isSystemApp }
                // 0 = never opened / no usage record → treat as unused
                .filter { app ->
                    val last = app.lastUsedTimestamp
                    last == 0L || now - last >= threshold
                }
                .sortedBy { it.lastUsedTimestamp }
        }
    }

    fun toggleSelection(packageName: String) {
        _uiState.update { state ->
            val next = state.selected.toMutableSet()
            if (next.contains(packageName)) next.remove(packageName) else next.add(packageName)
            state.copy(selected = next, focusedPackage = packageName)
        }
    }

    fun focusPackage(packageName: String) {
        _uiState.update { it.copy(focusedPackage = packageName) }
    }

    fun selectAllAboveThreshold() {
        val threshold = AppLimits.SELECT_ALL_CACHE_THRESHOLD_BYTES
        val pkgs = filteredApps()
            .filter { app ->
                when (_uiState.value.filter) {
                    AppFilter.UNUSED_15_DAYS -> true
                    AppFilter.LARGEST_TOTAL -> app.totalBytes >= threshold
                    AppFilter.LARGEST_CACHE -> app.cacheBytes >= threshold
                }
            }
            .map { it.packageName }
            .toSet()
        _uiState.update { it.copy(selected = pkgs) }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selected = emptySet()) }
    }

    fun startGuidedCleanup() {
        val state = _uiState.value
        val selectedApps = filteredApps().filter { it.packageName in state.selected && it.cacheBytes > 0 }
        if (selectedApps.isEmpty()) return
        val first = selectedApps.first()
        _uiState.update {
            it.copy(
                queue = QueueState(
                    activeQueue = selectedApps,
                    currentIndex = 0,
                    totalFreedBytes = 0L,
                    initialCacheBytes = first.cacheBytes,
                    isRunning = true,
                    isComplete = false,
                ),
                showGuidedModal = true,
                showComplete = false,
                awaitingSettingsReturn = false,
            )
        }
        viewModelScope.launch {
            delay(1500)
            if (_uiState.value.showGuidedModal && !_uiState.value.awaitingSettingsReturn) {
                launchCurrentAppSettings()
            }
        }
    }

    fun continueGuidedStep() {
        launchCurrentAppSettings()
    }

    fun cancelGuidedCleanup() {
        _uiState.update {
            it.copy(
                showGuidedModal = false,
                awaitingSettingsReturn = false,
                queue = QueueState(),
            )
        }
    }

    fun onResumeFromSettings() {
        val state = _uiState.value
        if (!state.awaitingSettingsReturn || !state.queue.isRunning) return
        viewModelScope.launch {
            val current = state.queue.currentApp ?: return@launch
            val freed = calculateFreedDeltaUseCase(current.packageName, state.queue.initialCacheBytes)
            val nextIndex = state.queue.currentIndex + 1
            val totalFreed = state.queue.totalFreedBytes + freed
            if (nextIndex >= state.queue.activeQueue.size) {
                _uiState.update {
                    it.copy(
                        queue = it.queue.copy(
                            totalFreedBytes = totalFreed,
                            isRunning = false,
                            isComplete = true,
                            currentIndex = nextIndex,
                        ),
                        showGuidedModal = false,
                        showComplete = true,
                        awaitingSettingsReturn = false,
                        selected = emptySet(),
                    )
                }
                refresh()
            } else {
                val nextApp = state.queue.activeQueue[nextIndex]
                _uiState.update {
                    it.copy(
                        queue = it.queue.copy(
                            currentIndex = nextIndex,
                            totalFreedBytes = totalFreed,
                            initialCacheBytes = nextApp.cacheBytes,
                        ),
                        showGuidedModal = true,
                        awaitingSettingsReturn = false,
                    )
                }
                delay(1500)
                if (_uiState.value.showGuidedModal && !_uiState.value.awaitingSettingsReturn) {
                    launchCurrentAppSettings()
                }
            }
        }
    }

    fun dismissComplete() {
        _uiState.update { it.copy(showComplete = false, queue = QueueState()) }
    }

    fun uninstallFocused() {
        val state = _uiState.value
        val pkg = state.selected.firstOrNull()
            ?: state.focusedPackage
            ?: return
        viewModelScope.launch { _events.emit(AppManagerEvent.OpenUninstall(pkg)) }
    }

    private fun launchCurrentAppSettings() {
        val pkg = _uiState.value.queue.currentApp?.packageName ?: return
        _uiState.update { it.copy(awaitingSettingsReturn = true, showGuidedModal = true) }
        viewModelScope.launch { _events.emit(AppManagerEvent.OpenAppInfo(pkg)) }
    }

    companion object {
        fun appInfoIntent(packageName: String): Intent =
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }

        fun uninstallIntent(packageName: String): Intent =
            Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
            }
    }
}
