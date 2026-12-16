package com.gasdelivery.app.feature.customer.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.MoneyText
import com.gasdelivery.app.core.designsystem.components.StatusChip
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.OrderStatus

@Composable
fun CustomerOrderCard(
    order: Order,
    onClick: () -> Unit,
    onTrackClick: () -> Unit,
    onReorderClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isActive = order.status in setOf(
        OrderStatus.PENDING,
        OrderStatus.ASSIGNED,
        OrderStatus.OUT_FOR_DELIVERY
    )
    val itemsSummary = order.items.joinToString(", ") { "${it.quantity}× ${it.name}" }

    AppCard(
        onClick = onClick,
        modifier = modifier.animateContentSize()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.code,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusChip(
                    label = order.statusLabel,
                    tone = order.status.toStatusTone()
                )
            }

            if (itemsSummary.isNotBlank()) {
                Text(
                    text = itemsSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = order.delivery.address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    MoneyText(
                        amount = order.totals.total,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = order.paymentStatusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isActive) {
                    AppButton(
                        text = stringResource(R.string.customer_track_live),
                        onClick = onTrackClick,
                        fillWidth = false
                    )
                } else if (onReorderClick != null) {
                    AppButton(
                        text = stringResource(R.string.customer_reorder),
                        onClick = onReorderClick,
                        fillWidth = false,
                        variant = AppButtonVariant.Outlined
                    )
                }
            }
        }
    }
}
