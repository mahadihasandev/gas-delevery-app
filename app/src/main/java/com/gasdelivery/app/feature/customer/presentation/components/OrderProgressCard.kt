package com.gasdelivery.app.feature.customer.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.OrderTimeline

private data class TrackingWorkflowStage(
    val shortLabel: String,
    val title: String,
    val subtitle: String,
    val timestamp: String?
)

/**
 * Full 4-stage live delivery progress card wrapping [AppCard]:
 * 1. Order Placed -> 2. Assigned by Admin -> 3. Accepted by Delivery Man -> 4. Delivery Confirmed.
 */
@Composable
fun OrderProgressCard(
    status: OrderStatus,
    riderName: String?,
    timeline: OrderTimeline? = null,
    modifier: Modifier = Modifier
) {
    val activeStep = when (status) {
        OrderStatus.PENDING -> 0
        OrderStatus.ASSIGNED -> 1
        OrderStatus.OUT_FOR_DELIVERY -> 2
        OrderStatus.DELIVERED -> 3
        else -> -1
    }

    val resolvedRider = riderName?.takeIf { it.isNotBlank() } ?: "Delivery Man"

    val headline = when (status) {
        OrderStatus.PENDING -> stringResource(R.string.customer_tracking_waiting)
        OrderStatus.ASSIGNED -> stringResource(R.string.customer_tracking_assigned, resolvedRider)
        OrderStatus.OUT_FOR_DELIVERY -> stringResource(R.string.customer_tracking_on_way, resolvedRider)
        OrderStatus.DELIVERED -> stringResource(R.string.customer_tracking_delivered, resolvedRider)
        OrderStatus.CANCELLED -> stringResource(R.string.customer_tracking_cancelled)
        OrderStatus.UNKNOWN -> status.apiValue
    }

    val stages = listOf(
        TrackingWorkflowStage(
            shortLabel = "Placed",
            title = "Order Placed",
            subtitle = "Order received at dispatch dashboard",
            timestamp = timeline?.createdAt
        ),
        TrackingWorkflowStage(
            shortLabel = "Assigned",
            title = "Assigned by Admin",
            subtitle = if (activeStep >= 1) {
                if (activeStep == 1) "$resolvedRider assigned • waiting to accept" else "Assigned to $resolvedRider"
            } else {
                "Admin will assign a delivery man shortly"
            },
            timestamp = timeline?.assignedAt
        ),
        TrackingWorkflowStage(
            shortLabel = "Accepted",
            title = "Accepted by Delivery Man",
            subtitle = if (activeStep >= 2) {
                "$resolvedRider accepted & started live GPS delivery"
            } else {
                "Waiting for delivery man to accept assignment"
            },
            timestamp = timeline?.outForDeliveryAt
        ),
        TrackingWorkflowStage(
            shortLabel = "Confirmed",
            title = "Delivery Confirmed",
            subtitle = if (activeStep >= 3) {
                "Handover & payment confirmed by $resolvedRider"
            } else {
                "Delivery man will confirm upon handover"
            },
            timestamp = timeline?.deliveredAt
        )
    )

    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (activeStep >= 0) {
                // Compact 4-step visual indicator bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    stages.forEachIndexed { index, stage ->
                        val reached = index <= activeStep
                        val isConfirmedDone = status == OrderStatus.DELIVERED && index == 3
                        val circleColor by animateColorAsState(
                            targetValue = when {
                                isConfirmedDone -> SuccessGreen
                                reached -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            label = "step_color_$index"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "step_text_$index"
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(circleColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (reached) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stage.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                                color = textColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 0.6.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                )

                // Detailed live workflow rows with timestamps
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stages.forEachIndexed { index, stage ->
                        val reached = index <= activeStep
                        val isCurrent = index == activeStep
                        val dotColor = when {
                            status == OrderStatus.DELIVERED && index == 3 -> SuccessGreen
                            reached -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCurrent) 10.dp else 8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stage.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = stage.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Formatters.formatIsoTime(stage.timestamp)?.let { timeLabel ->
                                Text(
                                    text = timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
