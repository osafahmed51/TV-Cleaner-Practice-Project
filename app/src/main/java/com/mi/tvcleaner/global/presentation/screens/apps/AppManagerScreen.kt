package com.mi.tvcleaner.global.presentation.screens.apps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.domain.model.AppStorageItem
import com.mi.tvcleaner.global.presentation.components.DrawableIcon
import com.mi.tvcleaner.global.presentation.components.TvFocusableCard
import com.mi.tvcleaner.global.presentation.components.TvPrimaryButton
import com.mi.tvcleaner.global.presentation.components.TvSecondaryButton
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.ElectricBlue
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary
import com.mi.tvcleaner.global.util.ByteFormat
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppManagerScreen(
    initialFilter: AppFilter = AppFilter.LARGEST_CACHE,
    viewModel: AppManagerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val apps = remember(state.apps, state.filter) {
        viewModel.filteredApps()
    }
    val focused = apps.firstOrNull { it.packageName == state.focusedPackage } ?: apps.firstOrNull()
    val listFocusRequester = remember { FocusRequester() }
    val rightPanelFocusRequester = remember { FocusRequester() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.onResumeFromSettings()
    }
    val uninstallLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refresh()
    }

    LaunchedEffect(initialFilter) {
        viewModel.setFilter(initialFilter)
        viewModel.refresh()
    }

    LaunchedEffect(apps.isNotEmpty(), state.isLoading) {
        if (!state.isLoading && apps.isNotEmpty()) {
            runCatching { listFocusRequester.requestFocus() }
        } else {
            runCatching { rightPanelFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.onScreenResumed()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AppManagerEvent.OpenAppInfo -> {
                    settingsLauncher.launch(AppManagerViewModel.appInfoIntent(event.packageName))
                }
                is AppManagerEvent.OpenUninstall -> {
                    uninstallLauncher.launch(AppManagerViewModel.uninstallIntent(event.packageName))
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.GapLg),
        ) {
            Text(
                text = when (state.filter) {
                    AppFilter.UNUSED_15_DAYS -> "Unused Apps"
                    AppFilter.LARGEST_TOTAL -> "Installed Apps"
                    AppFilter.LARGEST_CACHE -> "App Cache"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
            Text(
                text = when (state.filter) {
                    AppFilter.UNUSED_15_DAYS -> "Select apps, then press Right to uninstall."
                    AppFilter.LARGEST_TOTAL -> "User-installed apps only. Press Right for actions."
                    AppFilter.LARGEST_CACHE -> "Select apps, then press Right to Clear Selected."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(Dimens.GapMd))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.GapLg),
            ) {
                // Left: app list — Right from any row goes to the action panel
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .focusProperties {
                            right = rightPanelFocusRequester
                        },
                    verticalArrangement = Arrangement.spacedBy(Dimens.GapSm),
                ) {
                    when {
                        state.isLoading -> {
                            item {
                                Text(
                                    text = "Scanning apps…",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary,
                                )
                            }
                        }
                        apps.isEmpty() -> {
                            item {
                                Text(
                                    text = when (state.filter) {
                                        AppFilter.UNUSED_15_DAYS ->
                                            "No unused apps found (15+ days)."
                                        else ->
                                            "No apps found. Re-check Usage Access and try again."
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary,
                                )
                            }
                        }
                        else -> {
                            itemsIndexed(apps, key = { _, item -> item.packageName }) { index, app ->
                                AppRow(
                                    app = app,
                                    selected = app.packageName in state.selected,
                                    showCheckbox = true,
                                    onClick = {
                                        viewModel.toggleSelection(app.packageName)
                                        viewModel.focusPackage(app.packageName)
                                    },
                                    modifier = Modifier
                                        .focusProperties {
                                            right = rightPanelFocusRequester
                                        }
                                        .then(
                                            if (index == 0) {
                                                Modifier.focusRequester(listFocusRequester)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }

                // Right: actions reachable with D-pad Right from the list
                ActionsPanel(
                    filter = state.filter,
                    selectedCount = state.selected.size,
                    canUninstall = state.selected.isNotEmpty() ||
                        (focused != null && !focused.isSystemApp),
                    focusRequester = rightPanelFocusRequester,
                    onSelectAll = viewModel::selectAllAboveThreshold,
                    onDeselectAll = viewModel::clearSelection,
                    onClearSelected = viewModel::startGuidedCleanup,
                    onUninstall = viewModel::uninstallFocused,
                    modifier = Modifier
                        .width(180.dp)
                        .fillMaxHeight(),
                )
            }
        }

        if (state.showGuidedModal && !state.showComplete) {
            GuidedQueueModal(
                queue = state.queue,
                onContinue = viewModel::continueGuidedStep,
                onCancel = viewModel::cancelGuidedCleanup,
            )
        }
        if (state.showComplete) {
            CleanupCompleteCard(
                freedBytes = state.queue.totalFreedBytes,
                onDismiss = viewModel::dismissComplete,
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ActionsPanel(
    filter: AppFilter,
    selectedCount: Int,
    canUninstall: Boolean,
    focusRequester: FocusRequester,
    onSelectAll: () -> Unit,
    onDeselectAll: () -> Unit,
    onClearSelected: () -> Unit,
    onUninstall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(start = Dimens.GapSm),
        verticalArrangement = Arrangement.spacedBy(Dimens.GapSm),
    ) {
        when (filter) {
            AppFilter.LARGEST_CACHE -> {
                TvSecondaryButton(
                    text = "Select All > 50 MB",
                    onClick = onSelectAll,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
                TvPrimaryButton(
                    text = "Clear Selected ($selectedCount)",
                    onClick = onClearSelected,
                    enabled = selectedCount > 0,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            AppFilter.LARGEST_TOTAL -> {
                TvSecondaryButton(
                    text = "Select All > 50 MB",
                    onClick = onSelectAll,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
                TvPrimaryButton(
                    text = "Uninstall App",
                    onClick = onUninstall,
                    enabled = canUninstall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            AppFilter.UNUSED_15_DAYS -> {
                TvSecondaryButton(
                    text = "Select All",
                    onClick = onSelectAll,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
                TvSecondaryButton(
                    text = "Deselect All",
                    onClick = onDeselectAll,
                    enabled = selectedCount > 0,
                    modifier = Modifier.fillMaxWidth(),
                )
                TvPrimaryButton(
                    text = "Uninstall Selected ($selectedCount)",
                    onClick = onUninstall,
                    enabled = selectedCount > 0,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AppRow(
    app: AppStorageItem,
    selected: Boolean,
    showCheckbox: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TvFocusableCard(
        onClick = onClick,
        selected = selected,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.GapMd, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DrawableIcon(drawable = app.icon, contentDescription = app.appName, size = 44.dp)
            Spacer(Modifier.width(Dimens.GapMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = app.appName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = "Cache ${ByteFormat.format(app.cacheBytes)} · Total ${ByteFormat.format(app.totalBytes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
            if (showCheckbox) {
                Icon(
                    imageVector = if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                    contentDescription = null,
                    tint = if (selected) ElectricBlue else TextSecondary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
