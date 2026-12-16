package com.gasdelivery.app.feature.order.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.InfoRow
import com.gasdelivery.app.core.designsystem.components.StatusChip
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.order.domain.model.OrderPayment

@Composable
fun OrderPaymentInfoCard(
    payment: OrderPayment,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Payments,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.order_payment_section),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(
                label = payment.status.localizedLabel(payment.statusLabel),
                tone = payment.status.toStatusTone(),
                showDot = false
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.sm))

        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            if (payment.method != null) {
                InfoRow(
                    label = stringResource(R.string.order_payment_method),
                    value = payment.method.localizedLabel()
                )
            }
            InfoRow(
                label = stringResource(R.string.order_payment_amount),
                value = Formatters.formatCurrency(payment.amount)
            )
            if (!payment.bkashTrxId.isNullOrBlank()) {
                InfoRow(
                    label = stringResource(R.string.order_payment_trx_id),
                    value = payment.bkashTrxId
                )
            }
            val collectedAt = Formatters.formatIsoDateTime(payment.collectedAt)
            if (collectedAt != null) {
                InfoRow(
                    label = stringResource(R.string.order_payment_collected_at),
                    value = collectedAt
                )
            }
            if (!payment.rejectionReason.isNullOrBlank()) {
                InfoRow(
                    label = stringResource(R.string.order_payment_rejection),
                    value = payment.rejectionReason,
                    valueColor = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
