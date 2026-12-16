package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.gasdelivery.app.R

private enum class ScreenContentState {
    Loading,
    Error,
    Empty,
    Content
}

/**
 * DRY screen-state container handling Loading ([AppLoadingState]), Error ([ErrorState]),
 * Empty ([EmptyState]), and Success states with smooth animated transitions everywhere in the app.
 */
@Composable
fun StateContent(
    isLoading: Boolean,
    errorMessage: String?,
    isEmpty: Boolean = false,
    emptyTitle: String = stringResource(R.string.empty_title),
    emptyMessage: String = stringResource(R.string.empty_title),
    emptyIcon: ImageVector = Icons.Rounded.Inbox,
    loadingMessage: String = stringResource(R.string.loading),
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    loadingContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val stateKey = when {
        isLoading -> ScreenContentState.Loading
        !errorMessage.isNullOrBlank() -> ScreenContentState.Error
        isEmpty -> ScreenContentState.Empty
        else -> ScreenContentState.Content
    }

    AnimatedContent(
        targetState = stateKey,
        modifier = modifier.fillMaxSize(),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "stateContentTransition"
    ) { target ->
        when (target) {
            ScreenContentState.Loading -> {
                if (loadingContent != null) {
                    loadingContent()
                } else {
                    AppLoadingState(message = loadingMessage)
                }
            }

            ScreenContentState.Error -> {
                ErrorState(
                    message = errorMessage.orEmpty(),
                    actionLabel = if (onRetry != null) stringResource(R.string.retry) else null,
                    onRetry = onRetry
                )
            }

            ScreenContentState.Empty -> {
                EmptyState(
                    icon = emptyIcon,
                    title = emptyTitle,
                    message = emptyMessage,
                    actionLabel = if (onRetry != null) stringResource(R.string.refresh) else null,
                    onAction = onRetry
                )
            }

            ScreenContentState.Content -> content()
        }
    }
}
