package com.mi.tvcleaner.global.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.ElectricBlue
import com.mi.tvcleaner.global.presentation.theme.FocusGlow
import com.mi.tvcleaner.global.presentation.theme.NavyCard

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvFocusableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    background: Color = NavyCard,
    focusedBorderWidth: Dp = 3.dp,
    /** When false, chip/button content wraps instead of stretching full width in a Row. */
    fillMaxWidthContent: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(Dimens.CardRadius)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = background,
            focusedContainerColor = background,
            pressedContainerColor = background,
        ),
        scale = ClickableSurfaceDefaults.scale(
            focusedScale = Dimens.FocusScale,
            pressedScale = 1.0f,
        ),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = androidx.tv.material3.Border(
                border = androidx.compose.foundation.BorderStroke(focusedBorderWidth, FocusGlow),
                shape = shape,
            ),
            border = if (selected) {
                androidx.tv.material3.Border(
                    border = androidx.compose.foundation.BorderStroke(2.dp, ElectricBlue),
                    shape = shape,
                )
            } else {
                androidx.tv.material3.Border.None
            },
        ),
        glow = ClickableSurfaceDefaults.glow(
            focusedGlow = androidx.tv.material3.Glow(
                elevationColor = FocusGlow.copy(alpha = 0.45f),
                elevation = 8.dp,
            ),
        ),
    ) {
        Box(
            modifier = if (fillMaxWidthContent) Modifier.fillMaxWidth() else Modifier,
            content = content,
        )
    }
}

@Composable
fun FocusScaleModifier(
    focused: Boolean,
    modifier: Modifier = Modifier,
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (focused) Dimens.FocusScale else 1f,
        label = "focusScale",
    )
    return modifier
        .scale(scale)
        .then(
            if (focused) {
                Modifier.border(3.dp, FocusGlow, RoundedCornerShape(Dimens.CardRadius))
            } else {
                Modifier
            },
        )
        .clip(RoundedCornerShape(Dimens.CardRadius))
}
