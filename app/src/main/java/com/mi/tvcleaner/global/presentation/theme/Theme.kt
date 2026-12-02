package com.mi.tvcleaner.global.presentation.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

@OptIn(ExperimentalTvMaterial3Api::class)
private val TvDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPrimary,
    secondary = ElectricBlueSoft,
    onSecondary = TextPrimary,
    tertiary = UsedYellow,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    border = BorderSubtle,
    inverseSurface = TextPrimary,
    inverseOnSurface = NavyBackground,
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TVCleanerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TvDarkColorScheme,
        typography = TvTypography,
        content = content,
    )
}
