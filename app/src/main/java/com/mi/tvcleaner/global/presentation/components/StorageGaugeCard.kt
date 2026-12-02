package com.mi.tvcleaner.global.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.domain.model.StorageOverview
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.FreeBlue
import com.mi.tvcleaner.global.presentation.theme.NavyCard
import com.mi.tvcleaner.global.presentation.theme.ReclaimableYellow
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary
import com.mi.tvcleaner.global.presentation.theme.UsedYellow
import com.mi.tvcleaner.global.util.ByteFormat
import kotlin.math.roundToInt

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun StorageGaugeCard(
    overview: StorageOverview,
    modifier: Modifier = Modifier,
) {
    val usedPct = (overview.usedPercent * 100f).roundToInt()
    Column(
        modifier = modifier
            .background(NavyCard, RoundedCornerShape(Dimens.CardRadius))
            .padding(Dimens.GapLg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(160.dp)) {
                val stroke = 18.dp.toPx()
                val diameter = size.minDimension - stroke
                val topLeft = Offset(stroke / 2f, stroke / 2f)
                val arcSize = Size(diameter, diameter)
                drawArc(
                    color = FreeBlue.copy(alpha = 0.25f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = UsedYellow,
                    startAngle = -90f,
                    sweepAngle = 360f * overview.usedPercent,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$usedPct%",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Used",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }
        Spacer(Modifier.height(Dimens.GapMd))
        LegendRow(color = UsedYellow, label = "Used Storage", value = ByteFormat.format(overview.usedBytes))
        Spacer(Modifier.height(Dimens.GapSm))
        LegendRow(color = FreeBlue, label = "Free Space", value = ByteFormat.format(overview.freeBytes))
        Spacer(Modifier.height(Dimens.GapSm))
        LegendRow(
            color = ReclaimableYellow,
            label = "Reclaimable",
            value = ByteFormat.format(overview.reclaimableBytes),
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun LegendRow(color: androidx.compose.ui.graphics.Color, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, CircleShape),
            )
            Spacer(Modifier.width(8.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}
