package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.AssignedSkyContainerDark
import com.gasdelivery.app.core.designsystem.theme.AssignedSkyContainerLight
import com.gasdelivery.app.core.designsystem.theme.AssignedSkyContentDark
import com.gasdelivery.app.core.designsystem.theme.AssignedSkyContentLight
import com.gasdelivery.app.core.designsystem.theme.CancelledRoseContainerDark
import com.gasdelivery.app.core.designsystem.theme.CancelledRoseContainerLight
import com.gasdelivery.app.core.designsystem.theme.CancelledRoseContentDark
import com.gasdelivery.app.core.designsystem.theme.CancelledRoseContentLight
import com.gasdelivery.app.core.designsystem.theme.DeliveredEmeraldContainerDark
import com.gasdelivery.app.core.designsystem.theme.DeliveredEmeraldContainerLight
import com.gasdelivery.app.core.designsystem.theme.DeliveredEmeraldContentDark
import com.gasdelivery.app.core.designsystem.theme.DeliveredEmeraldContentLight
import com.gasdelivery.app.core.designsystem.theme.OutForDeliveryVioletContainerDark
import com.gasdelivery.app.core.designsystem.theme.OutForDeliveryVioletContainerLight
import com.gasdelivery.app.core.designsystem.theme.OutForDeliveryVioletContentDark
import com.gasdelivery.app.core.designsystem.theme.OutForDeliveryVioletContentLight
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContainerDark
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContainerLight
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContentDark
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContentLight

enum class StatusTone {
    Pending,
    Assigned,
    OutForDelivery,
    Delivered,
    Cancelled,
    Neutral
}

/**
 * High-contrast animated status pill for order, payment, and duty states.
 */
@Composable
fun StatusChip(
    label: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
    showDot: Boolean = true
) {
    val isDark = isSystemInDarkTheme()
    val (targetContainer, targetContent) = resolveColors(tone = tone, isDark = isDark)

    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(durationMillis = 240),
        label = "statusChipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = tween(durationMillis = 240),
        label = "statusChipContent"
    )

    val shape = RoundedCornerShape(AppRadius.pill)

    Row(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(1.dp, contentColor.copy(alpha = 0.25f)), shape)
            .padding(horizontal = AppSpacing.sm, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(contentColor)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun resolveColors(tone: StatusTone, isDark: Boolean): Pair<Color, Color> = when (tone) {
    StatusTone.Pending -> if (isDark) {
        PendingAmberContainerDark to PendingAmberContentDark
    } else {
        PendingAmberContainerLight to PendingAmberContentLight
    }

    StatusTone.Assigned -> if (isDark) {
        AssignedSkyContainerDark to AssignedSkyContentDark
    } else {
        AssignedSkyContainerLight to AssignedSkyContentLight
    }

    StatusTone.OutForDelivery -> if (isDark) {
        OutForDeliveryVioletContainerDark to OutForDeliveryVioletContentDark
    } else {
        OutForDeliveryVioletContainerLight to OutForDeliveryVioletContentLight
    }

    StatusTone.Delivered -> if (isDark) {
        DeliveredEmeraldContainerDark to DeliveredEmeraldContentDark
    } else {
        DeliveredEmeraldContainerLight to DeliveredEmeraldContentLight
    }

    StatusTone.Cancelled -> if (isDark) {
        CancelledRoseContainerDark to CancelledRoseContentDark
    } else {
        CancelledRoseContainerLight to CancelledRoseContentLight
    }

    StatusTone.Neutral -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
}
