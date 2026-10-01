package org.esncy.esnscanner.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.esncy.esnscanner.models.SettingsUIState
import org.esncy.esnscanner.models.SettingsViewModel
import org.esncy.esnscanner.models.TokenUIState
import org.esncy.esnscanner.models.TokenViewModel
import org.esncy.esnscanner.resources.common.Res
import org.esncy.esnscanner.resources.common.account_outlined
import org.esncy.esnscanner.resources.common.report_outlined
import org.esncy.esnscanner.resources.common.settings_outlined
import org.esncy.esnscanner.resources.common.warning_outlined
import org.esncy.esnscanner.ui.theme.statusColorScheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun IssueIcons(
    modifier: Modifier,
    settingsViewModel: SettingsViewModel,
    tokenViewModel: TokenViewModel,
) {
    val settingsState = settingsViewModel.state.collectAsState()
    val tokenState = tokenViewModel.state.collectAsState()

    val settingsIssue =
        settingsState.value is SettingsUIState.Error || settingsState.value is SettingsUIState.Unconfigured
    val tokenIssue =
        tokenState.value is TokenUIState.Error || tokenState.value is TokenUIState.LoggedOut

    if (settingsIssue || tokenIssue) {
        var showIssueIcons by remember { mutableStateOf(true) }
        var showIssueIcon by remember { mutableStateOf(false) }

        LaunchedEffect(Unit, "hide") {
            delay(30.seconds)
            showIssueIcons = false
        }

        LaunchedEffect(Unit, "iconLoop") {
            while (showIssueIcons) {
                delay((1.5).seconds)
                showIssueIcon = !showIssueIcon
            }
        }

        AnimatedVisibility(
            visible = showIssueIcons,
            enter = fadeIn(),
            exit = fadeOut(tween(500)),
        ) {
            FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (settingsIssue) {
                    IssueIcon(
                        isError = settingsState.value is SettingsUIState.Error,
                        issueIconState = showIssueIcon,
                        iconDrawable = Res.drawable.settings_outlined,
                    )
                }

                if (tokenIssue) {
                    IssueIcon(
                        isError = tokenState.value is TokenUIState.Error,
                        issueIconState = showIssueIcon,
                        iconDrawable = Res.drawable.account_outlined,
                    )
                }
            }
        }
    }
}

@Composable
fun IssueIcon(
    isError: Boolean,
    issueIconState: Boolean,
    iconDrawable: DrawableResource
) {
    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(100)),
        color = (if (isError) MaterialTheme.colorScheme.error else MaterialTheme.statusColorScheme.warning).copy(
            alpha = 0.8f
        )
    ) {
        AnimatedContent(
            targetState = issueIconState,
            transitionSpec = {
                fadeIn(tween(500)) togetherWith fadeOut(tween(500))
            },
        ) { isIssue ->
            Icon(
                modifier = Modifier.padding(6.dp),
                imageVector = vectorResource(
                    if (isIssue) {
                        if (isError) Res.drawable.report_outlined else Res.drawable.warning_outlined
                    } else iconDrawable
                ),
                contentDescription = "Settings Issue",
                tint = (if (isError) MaterialTheme.colorScheme.onError else MaterialTheme.statusColorScheme.onWarning).copy(
                    alpha = 0.9f
                )
            )
        }
    }
}