package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing

/**
 * Subtle animated shimmer placeholder for loading skeletons.
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small
) {
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surface
    val brush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(x = translateAnim - 300f, y = 0f),
        end = Offset(x = translateAnim, y = 180f)
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun OrderCardSkeleton(modifier: Modifier = Modifier) {
    AppCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShimmerBox(modifier = Modifier.width(120.dp).height(18.dp))
            ShimmerBox(
                modifier = Modifier.width(86.dp).height(24.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(AppRadius.pill)
            )
        }
        Spacer(modifier = Modifier.height(AppSpacing.sm))
        ShimmerBox(modifier = Modifier.width(170.dp).height(18.dp))
        Spacer(modifier = Modifier.height(AppSpacing.xs))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.85f).height(14.dp))
        Spacer(modifier = Modifier.height(AppSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ShimmerBox(modifier = Modifier.width(140.dp).height(16.dp))
            ShimmerBox(modifier = Modifier.width(72.dp).height(20.dp))
        }
    }
}

@Composable
fun OrderListSkeleton(
    itemCount: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        repeat(itemCount) {
            OrderCardSkeleton()
        }
    }
}

@Composable
fun SummaryCardSkeleton(modifier: Modifier = Modifier) {
    AppCard(modifier = modifier) {
        ShimmerBox(modifier = Modifier.width(28.dp).height(28.dp))
        Spacer(modifier = Modifier.height(AppSpacing.xs))
        ShimmerBox(modifier = Modifier.width(84.dp).height(14.dp))
        Spacer(modifier = Modifier.height(AppSpacing.xxs))
        ShimmerBox(modifier = Modifier.width(64.dp).height(22.dp))
    }
}
