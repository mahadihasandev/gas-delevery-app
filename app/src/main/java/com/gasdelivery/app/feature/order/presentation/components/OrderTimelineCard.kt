package com.gasdelivery.app.feature.order.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.OrderTimeline

private data class TimelineStep(
    val title: String,
    val timestamp: String?,
    val isError: Boolean = false
)

@Composable
fun OrderTimelineCard(
    timeline: OrderTimeline,
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    val steps = buildList {
        add(TimelineStep(stringResource(R.string.order_timeline_created), timeline.createdAt))
        add(TimelineStep(stringResource(R.string.order_timeline_assigned), timeline.assignedAt))
        add(
            TimelineStep(
                stringResource(R.string.order_timeline_out_for_delivery),
                timeline.outForDeliveryAt
            )
        )
        if (status == OrderStatus.CANCELLED || !timeline.cancelledAt.isNullOrBlank()) {
            add(
                TimelineStep(
                    stringResource(R.string.order_timeline_cancelled),
                    timeline.cancelledAt,
                    isError = true
                )
            )
        } else {
            add(TimelineStep(stringResource(R.string.order_timeline_delivered), timeline.deliveredAt))
        }
    }

    AppCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.order_timeline_section),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.md))

        Column {
            steps.forEachIndexed { index, step ->
                val formattedTime = Formatters.formatIsoDateTime(step.timestamp)
                val completed = formattedTime != null
                val dotColor = when {
                    step.isError && completed -> MaterialTheme.colorScheme.error
                    completed -> SuccessGreen
                    else -> MaterialTheme.colorScheme.outline
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        if (index < steps.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(26.dp)
                                    .background(
                                        if (completed) dotColor.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(AppSpacing.sm))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (completed) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (completed) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        if (formattedTime != null) {
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
