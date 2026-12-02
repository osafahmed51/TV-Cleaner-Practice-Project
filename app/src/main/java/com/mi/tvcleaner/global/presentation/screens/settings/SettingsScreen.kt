package com.mi.tvcleaner.global.presentation.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.mi.tvcleaner.global.presentation.components.TvFocusableCard
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.GapLg),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
        )
        Spacer(Modifier.height(Dimens.GapLg))
        TvFocusableCard(
            onClick = {},
            modifier = Modifier.focusRequester(focusRequester),
        ) {
            Column(modifier = Modifier.padding(Dimens.GapLg)) {
                Text(
                    text = "TV Cleaner is 100% free",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "No subscriptions. No in-app purchases. No ads.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }
        Spacer(Modifier.height(Dimens.GapMd))
        Text(
            text = "Works fully offline. No analytics. No data collected.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
    }
}
