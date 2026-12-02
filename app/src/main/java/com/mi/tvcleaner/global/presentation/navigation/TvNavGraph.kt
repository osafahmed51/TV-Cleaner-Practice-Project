package com.mi.tvcleaner.global.presentation.navigation

import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.presentation.components.TvFocusableCard
import com.mi.tvcleaner.global.presentation.components.UsagePermissionScreen
import com.mi.tvcleaner.global.presentation.screens.apps.AppFilter
import com.mi.tvcleaner.global.presentation.screens.apps.AppManagerScreen
import com.mi.tvcleaner.global.presentation.screens.dashboard.DashboardScreen
import com.mi.tvcleaner.global.presentation.screens.dashboard.DashboardViewModel
import com.mi.tvcleaner.global.presentation.screens.settings.SettingsScreen
import com.mi.tvcleaner.global.presentation.screens.storage.StorageScreen
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.ElectricBlue
import com.mi.tvcleaner.global.presentation.theme.NavyBackground
import com.mi.tvcleaner.global.presentation.theme.NavySurface
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary

@Composable
fun TvAppRoot(
    onExitApp: () -> Unit,
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val dashboardViewModel: DashboardViewModel = hiltViewModel(activity)
    val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            dashboardViewModel.refresh()
        }
    }

    if (!state.hasUsageAccess && !state.isLoading) {
        UsagePermissionScreen(
            onGrantAccess = {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            },
        )
        return
    }

    TvNavScaffold(
        navController = navController,
        dashboardViewModel = dashboardViewModel,
        onExitApp = onExitApp,
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TvNavScaffold(
    navController: NavHostController,
    dashboardViewModel: DashboardViewModel,
    onExitApp: () -> Unit,
) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: TvDestination.Home.route

    BackHandler {
        when {
            currentRoute != TvDestination.Home.route -> {
                navController.navigate(TvDestination.Home.route) {
                    popUpTo(TvDestination.Home.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
            else -> onExitApp()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(horizontal = Dimens.OverscanHorizontal, vertical = Dimens.OverscanVertical),
    ) {
        SideNav(
            currentRoute = currentRoute,
            onNavigate = { dest ->
                navController.navigate(dest.route) {
                    popUpTo(TvDestination.Home.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
        )
        Spacer(Modifier.width(Dimens.GapLg))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(NavySurface, RoundedCornerShape(Dimens.CardRadius)),
        ) {
            NavHost(
                navController = navController,
                startDestination = TvDestination.Home.route,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(TvDestination.Home.route) {
                    DashboardScreen(
                        onOpenAppCache = {
                            navController.navigate(TvDestination.AppCache.route)
                        },
                        onOpenInstalledApps = {
                            navController.navigate(TvDestination.InstalledApps.route)
                        },
                        onOpenUnused = {
                            navController.navigate(TvDestination.UnusedApps.route)
                        },
                        viewModel = dashboardViewModel,
                    )
                }
                composable(TvDestination.AppCache.route) {
                    AppManagerScreen(initialFilter = AppFilter.LARGEST_CACHE)
                }
                composable(TvDestination.InstalledApps.route) {
                    AppManagerScreen(initialFilter = AppFilter.LARGEST_TOTAL)
                }
                composable(TvDestination.UnusedApps.route) {
                    AppManagerScreen(initialFilter = AppFilter.UNUSED_15_DAYS)
                }
                composable(TvDestination.Storage.route) {
                    StorageScreen(
                        onClearCache = {
                            navController.navigate(TvDestination.AppCache.route)
                        },
                        viewModel = dashboardViewModel,
                    )
                }
                composable(TvDestination.Settings.route) {
                    SettingsScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SideNav(
    currentRoute: String,
    onNavigate: (TvDestination) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var requested by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!requested) {
            runCatching { focusRequester.requestFocus() }
            requested = true
        }
    }

    Column(
        modifier = Modifier
            .width(Dimens.SidebarWidth)
            .fillMaxHeight()
            .background(NavySurface, RoundedCornerShape(Dimens.CardRadius))
            .padding(Dimens.GapMd),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.CleaningServices,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "TV Cleaner",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        }
        Spacer(Modifier.height(Dimens.GapLg))
        val drawerItems = remember { tvDrawerItems() }
        drawerItems.forEachIndexed { index, dest ->
            val selected = currentRoute == dest.route
            TvFocusableCard(
                onClick = { onNavigate(dest) },
                selected = selected,
                background = if (selected) ElectricBlue else NavySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (index == 0) Modifier.focusRequester(focusRequester) else Modifier),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = dest.icon(),
                        contentDescription = null,
                        tint = if (selected) TextPrimary else TextSecondary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) TextPrimary else TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(Dimens.GapSm))
        }
    }
}

private fun TvDestination.icon(): ImageVector = when (this) {
    TvDestination.Home -> Icons.Outlined.Home
    TvDestination.AppCache -> Icons.Outlined.CleaningServices
    TvDestination.InstalledApps -> Icons.Outlined.Inventory2
    TvDestination.UnusedApps -> Icons.Outlined.Apps
    TvDestination.Storage -> Icons.Outlined.Storage
    TvDestination.Settings -> Icons.Outlined.Settings
}
