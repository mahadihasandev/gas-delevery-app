package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Reusable Staggered Slide-Down entrance wrapper:
 * Items enter in serial order from top to bottom (subtle downward glide + fade-in)
 * on GPU graphicsLayer for smooth 60/120fps performance.
 */
@Composable
fun StaggeredSlideDownItem(
    index: Int,
    modifier: Modifier = Modifier,
    stepDelayMs: Int = 32,
    maxStaggerIndex: Int = 5,
    slideDistance: Dp = 20.dp,
    durationMs: Int = 220,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val slideDistancePx = with(LocalDensity.current) { slideDistance.toPx() }

    LaunchedEffect(Unit) {
        val delayMs = (index.coerceIn(0, maxStaggerIndex) * stepDelayMs).toLong()
        if (delayMs > 0L) {
            delay(delayMs)
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = durationMs,
                easing = FastOutSlowInEasing
            )
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = -slideDistancePx * (1f - p)
        }
    ) {
        content()
    }
}
