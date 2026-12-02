package com.mi.tvcleaner.global.presentation.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.presentation.components.StorageGaugeCard
import com.mi.tvcleaner.global.presentation.components.TvFocusableCard
import com.mi.tvcleaner.global.presentation.components.TvPrimaryButton
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.ElectricBlue
import com.mi.tvcleaner.global.presentation.theme.NavyCard
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary
import com.mi.tvcleaner.global.util.ByteFormat

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenAppCache: () -> Unit,
    onOpenInstalledApps: () -> Unit,
    onOpenUnused: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        viewModel.refresh()
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.GapLg),
    ) {
        Text(
            text = "Keep Your TV Running Smoothly",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Free forever — analyze storage, clear cache, and manage apps on any Google TV.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
        )
        Spacer(Modifier.height(Dimens.GapLg))

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.GapLg),
        ) {
            StorageGaugeCard(
                overview = state.overview,
                modifier = Modifier
                    .width(280.dp)
                    .fillMaxHeight(),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(NavyCard, RoundedCornerShape(Dimens.CardRadius))
                    .padding(Dimens.GapLg),
                verticalArrangement = Arrangement.spacedBy(Dimens.GapMd),
            ) {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                QuickActionRow(
                    icon = Icons.Outlined.CleaningServices,
                    title = "Clear App Cache",
                    subtitle = ByteFormat.format(state.overview.totalCacheBytes) + " reclaimable",
                    onClick = onOpenAppCache,
                    modifier = Modifier.focusRequester(focusRequester),
                )
                QuickActionRow(
                    icon = Icons.Outlined.Inventory2,
                    title = "Installed Apps",
                    subtitle = "${state.apps.size} apps on this TV",
                    onClick = onOpenInstalledApps,
                )
                QuickActionRow(
                    icon = Icons.Outlined.Apps,
                    title = "Find Unused Apps",
                    subtitle = "Apps not opened in 15+ days",
                    onClick = onOpenUnused,
                )
            }
        }

        Spacer(Modifier.height(Dimens.GapLg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            TvPrimaryButton(
                text = "Start Cleanup",
                onClick = onOpenAppCache,
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun QuickActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TvFocusableCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.GapMd, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricBlue,
            )
            Spacer(Modifier.width(Dimens.GapMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}
