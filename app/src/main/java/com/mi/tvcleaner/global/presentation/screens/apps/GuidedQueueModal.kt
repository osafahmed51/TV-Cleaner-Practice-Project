package com.mi.tvcleaner.global.presentation.screens.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.mi.tvcleaner.global.domain.model.QueueState
import com.mi.tvcleaner.global.presentation.components.TvPrimaryButton
import com.mi.tvcleaner.global.presentation.components.TvSecondaryButton
import com.mi.tvcleaner.global.presentation.theme.Dimens
import com.mi.tvcleaner.global.presentation.theme.NavyBackground
import com.mi.tvcleaner.global.presentation.theme.NavyCard
import com.mi.tvcleaner.global.presentation.theme.TextPrimary
import com.mi.tvcleaner.global.presentation.theme.TextSecondary
import com.mi.tvcleaner.global.util.ByteFormat

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GuidedQueueModal(
    queue: QueueState,
    onContinue: () -> Unit,
    onCancel: () -> Unit,
) {
    val app = queue.currentApp ?: return
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(queue.currentIndex) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .background(NavyCard, RoundedCornerShape(Dimens.CardRadius))
                .padding(Dimens.GapXl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Guided Cleanup  ${queue.stepLabel}",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(Dimens.GapMd))
            Text(
                text = "Open App Info",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(Dimens.GapMd))
            Text(
                text = "Step ${queue.currentIndex + 1} of ${queue.activeQueue.size}: ${app.appName} " +
                    "(${ByteFormat.format(app.cacheBytes)} Cache) — On the next screen, select " +
                    "\"Clear cache\", then press Back on your remote.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(Dimens.GapMd))
            Text(
                text = "Press Back after clearing to continue automatically.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(Dimens.GapXl))
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.GapMd)) {
                TvSecondaryButton(text = "Cancel", onClick = onCancel)
                TvPrimaryButton(
                    text = "Go to Settings",
                    onClick = onContinue,
                    modifier = Modifier.focusRequester(focusRequester),
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun CleanupCompleteCard(
    freedBytes: Long,
    onDismiss: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .background(NavyCard, RoundedCornerShape(Dimens.CardRadius))
                .padding(Dimens.GapXl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Cleanup Completed!",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(Dimens.GapMd))
            Text(
                text = "You've freed up ${ByteFormat.format(freedBytes)} of storage space.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(Dimens.GapXl))
            TvPrimaryButton(
                text = "Great!",
                onClick = onDismiss,
                modifier = Modifier.focusRequester(focusRequester),
            )
        }
    }
}
