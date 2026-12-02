package com.mi.tvcleaner.global.presentation.screens.storage

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.domain.model.StorageOverview
import com.mi.tvcleaner.global.presentation.screens.dashboard.DashboardViewModel
import com.mi.tvcleaner.global.presentation.theme.CategoryApps
import com.mi.tvcleaner.global.presentation.theme.CategoryDownloads
import com.mi.tvcleaner.global.presentation.theme.CategoryMedia
import com.mi.tvcleaner.global.presentation.theme.CategoryOther
import com.mi.tvcleaner.global.presentation.theme.ClearCacheRed
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.ElectricBlueSoft
import com.mi.tvcleaner.global.presentation.theme.NavyCard
import com.mi.tvcleaner.global.presentation.theme.NavyElevated
import com.mi.tvcleaner.global.presentation.theme.SoftBlueButton
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary
import com.mi.tvcleaner.global.util.ByteFormat
import java.util.Locale
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import com.mi.tvcleaner.global.presentation.theme.DisabledButton
import com.mi.tvcleaner.global.presentation.theme.FocusGlow
import com.mi.tvcleaner.global.presentation.theme.NavyBackground

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun StorageScreen(
    onClearCache: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val overview = state.overview
    val context = LocalContext.current
    val clearFocus = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.GapLg),
    ) {
        Text(
            text = "Storage",
            style = MaterialTheme.typography.headlineLarge,
            color = ElectricBlueSoft,
        )
        Spacer(Modifier.height(Dimens.GapMd))

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.GapLg),
        ) {
            StorageOverviewPanel(
                overview = overview,
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight(),
            )
            CategoryBreakdownPanel(
                overview = overview,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }

        Spacer(Modifier.height(Dimens.GapLg))

        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.GapMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StorageActionButton(
                text = "Clear Cache",
                container = ClearCacheRed,
                content = NavyBackground,
                onClick = onClearCache,
                modifier = Modifier.focusRequester(clearFocus),
            )
            StorageActionButton(
                text = "Open Storage Settings",
                container = SoftBlueButton,
                content = NavyBackground,
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            },
                        )
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StorageOverviewPanel(
    overview: StorageOverview,
    modifier: Modifier = Modifier,
) {
    val usedLabel = String.format(Locale.US, "%.1f%% Used", overview.usedPercent * 100f)
    Column(
        modifier = modifier
            .background(NavyCard, RoundedCornerShape(Dimens.CardRadius))
            .padding(Dimens.GapLg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(168.dp)) {
                val stroke = 16.dp.toPx()
                val diameter = size.minDimension - stroke
                val topLeft = Offset(stroke / 2f, stroke / 2f)
                val arcSize = Size(diameter, diameter)
                drawArc(
                    color = NavyElevated,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = SoftBlueButton,
                    startAngle = -90f,
                    sweepAngle = 360f * overview.usedPercent,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Text(
                text = usedLabel,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        }

        Spacer(Modifier.height(Dimens.GapLg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatColumn(ByteFormat.format(overview.totalBytes), "Total")
            StatColumn(ByteFormat.format(overview.usedBytes), "Used")
            StatColumn(ByteFormat.format(overview.freeBytes), "Free")
        }

        Spacer(Modifier.height(Dimens.GapLg))

        CategoryBar(
            overview = overview,
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        )

        Spacer(Modifier.height(Dimens.GapMd))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CategoryLegendDot(CategoryApps, "Apps")
            CategoryLegendDot(CategoryMedia, "Media")
            CategoryLegendDot(CategoryDownloads, "Downloads")
            CategoryLegendDot(CategoryOther, "Other")
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CategoryBreakdownPanel(
    overview: StorageOverview,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "Category Breakdown",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
        )
        Spacer(Modifier.height(Dimens.GapMd))
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Dimens.GapMd),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.GapMd),
            ) {
                CategoryCard(
                    bytes = overview.appsBytes,
                    label = "Apps",
                    accent = CategoryApps,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                CategoryCard(
                    bytes = overview.mediaBytes,
                    label = "Media",
                    accent = CategoryMedia,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.GapMd),
            ) {
                CategoryCard(
                    bytes = overview.downloadsBytes,
                    label = "Downloads",
                    accent = CategoryDownloads,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                CategoryCard(
                    bytes = overview.otherBytes,
                    label = "Other",
                    accent = CategoryOther,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CategoryCard(
    bytes: Long,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(NavyCard, RoundedCornerShape(Dimens.CardRadius))
            .padding(Dimens.GapMd),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(accent, RoundedCornerShape(2.dp)),
        )
        Column {
            Text(
                text = ByteFormat.format(bytes),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun CategoryBar(
    overview: StorageOverview,
    modifier: Modifier = Modifier,
) {
    val total = overview.categoryTotalBytes.toFloat()
    val segments = listOf(
        overview.appsBytes / total to CategoryApps,
        overview.mediaBytes / total to CategoryMedia,
        overview.downloadsBytes / total to CategoryDownloads,
        overview.otherBytes / total to CategoryOther,
    )
    Canvas(modifier = modifier) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = NavyElevated, cornerRadius = radius)
        var x = 0f
        segments.forEach { (fraction, color) ->
            val width = size.width * fraction.coerceAtLeast(0f)
            if (width > 0f) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, 0f),
                    size = Size(width, size.height),
                    cornerRadius = radius,
                )
                x += width
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CategoryLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StorageActionButton(
    text: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = ButtonDefaults.shape(shape = RoundedCornerShape(Dimens.ButtonRadius)),
        colors = ButtonDefaults.colors(
            containerColor = container,
            contentColor = content,
            focusedContainerColor = container,
            focusedContentColor = content,
            disabledContainerColor = DisabledButton,
            disabledContentColor = TextSecondary,
        ),
        border = ButtonDefaults.border(
            focusedBorder = androidx.tv.material3.Border(
                border = androidx.compose.foundation.BorderStroke(2.dp, FocusGlow),
                shape = RoundedCornerShape(Dimens.ButtonRadius),
            ),
        ),
        scale = ButtonDefaults.scale(focusedScale = Dimens.FocusScale),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    ) {
        Text(text = text)
    }
}
