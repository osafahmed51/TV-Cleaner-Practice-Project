package com.mi.tvcleaner.global.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.DisabledButton
import com.mi.tvcleaner.global.presentation.theme.ElectricBlue
import com.mi.tvcleaner.global.presentation.theme.FocusGlow
import com.mi.tvcleaner.global.presentation.theme.NavyElevated
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = ButtonDefaults.shape(shape = RoundedCornerShape(Dimens.ButtonRadius)),
        colors = ButtonDefaults.colors(
            containerColor = ElectricBlue,
            contentColor = TextPrimary,
            focusedContainerColor = FocusGlow,
            focusedContentColor = TextPrimary,
            disabledContainerColor = DisabledButton,
            disabledContentColor = TextSecondary,
        ),
        scale = ButtonDefaults.scale(focusedScale = Dimens.FocusScale),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
    ) {
        Text(text = text)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = ButtonDefaults.shape(shape = RoundedCornerShape(Dimens.ButtonRadius)),
        colors = ButtonDefaults.colors(
            containerColor = NavyElevated,
            contentColor = TextPrimary,
            focusedContainerColor = NavyElevated,
            focusedContentColor = TextPrimary,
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
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
    ) {
        Text(text = text)
    }
}
