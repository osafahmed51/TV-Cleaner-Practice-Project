package com.mi.tvcleaner.global.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.NavyBackground
import com.mi.tvcleaner.global.presentation.theme.NavyCard
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun UsagePermissionScreen(
    onGrantAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(horizontal = Dimens.OverscanHorizontal, vertical = Dimens.OverscanVertical),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .background(NavyCard, RoundedCornerShape(Dimens.CardRadius))
                .padding(Dimens.GapXl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Allow Usage Access",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(Dimens.GapMd))
            Text(
                text = "Allow Usage Access so we can calculate app cache sizes and find unused apps. All data stays locally on your TV.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(Dimens.GapLg))
            Text(
                text = "1. Open Usage Access settings\n2. Find TV Cleaner\n3. Enable access\n4. Press Back on your remote",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(Dimens.GapXl))
            TvPrimaryButton(
                text = "Grant Access",
                onClick = onGrantAccess,
                modifier = Modifier.focusRequester(focusRequester),
            )
        }
    }
}
