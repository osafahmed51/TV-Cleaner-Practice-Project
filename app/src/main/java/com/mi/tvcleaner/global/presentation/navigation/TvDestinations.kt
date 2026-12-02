package com.mi.tvcleaner.global.presentation.navigation

sealed class TvDestination(val route: String, val label: String) {
    data object Home : TvDestination("home", "Home")
    data object AppCache : TvDestination("app_cache", "App Cache")
    data object InstalledApps : TvDestination("installed_apps", "Installed Apps")
    data object UnusedApps : TvDestination("unused_apps", "Unused Apps")
    data object Storage : TvDestination("storage", "Storage")
    data object Settings : TvDestination("settings", "Settings")
}

/** Built as a function so nested objects are fully initialized (avoids companion NPE). */
fun tvDrawerItems(): List<TvDestination> = listOf(
    TvDestination.Home,
    TvDestination.AppCache,
    TvDestination.Storage,
    TvDestination.InstalledApps,
    TvDestination.UnusedApps,
    TvDestination.Settings,
)
