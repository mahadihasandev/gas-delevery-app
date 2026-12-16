package com.gasdelivery.app.feature.order.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.PropaneTank
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.InfoRow
import com.gasdelivery.app.core.designsystem.components.MoneyText
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.order.domain.model.Order

@Composable
fun OrderItemsCard(
    order: Order,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalGasStation,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.order_items_section),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.sm))

        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val unitQty = stringResource(
                            R.string.order_unit_qty_format,
                            Formatters.formatCurrency(item.unitPrice),
                            item.quantity
                        )
                        val subtitle = if (item.typeLabel.isNotBlank()) {
                            "${item.typeLabel} • $unitQty"
                        } else {
                            unitQty
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    MoneyText(
                        amount = item.lineTotal,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(AppSpacing.md))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Spacer(modifier = Modifier.height(AppSpacing.sm))

        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            InfoRow(
                label = stringResource(R.string.order_subtotal),
                value = Formatters.formatCurrency(order.totals.subtotal)
            )
            InfoRow(
                label = stringResource(R.string.order_delivery_fee),
                value = Formatters.formatCurrency(order.totals.deliveryFee)
            )
            if (order.totals.discount > 0.0) {
                InfoRow(
                    label = stringResource(R.string.order_discount),
                    value = "-${Formatters.formatCurrency(order.totals.discount)}",
                    valueColor = MaterialTheme.colorScheme.tertiary
                )
            }
            InfoRow(
                label = stringResource(R.string.order_total),
                value = Formatters.formatCurrency(order.totals.total),
                labelStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                valueStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                labelColor = MaterialTheme.colorScheme.onSurface
            )
            if (order.totals.amountPaid > 0.0) {
                InfoRow(
                    label = stringResource(R.string.order_amount_paid),
                    value = Formatters.formatCurrency(order.totals.amountPaid)
                )
            }
            InfoRow(
                label = stringResource(R.string.order_amount_due),
                value = Formatters.formatCurrency(order.totals.amountDue),
                labelStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                valueStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                labelColor = MaterialTheme.colorScheme.primary,
                valueColor = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.md))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Spacer(modifier = Modifier.height(AppSpacing.sm))

        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            InfoRow(
                label = stringResource(R.string.order_empty_expected),
                value = order.emptyCylindersExpected.toString(),
                leadingIcon = Icons.Rounded.PropaneTank,
                valueStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            if (order.emptyCylindersReceived != null) {
                InfoRow(
                    label = stringResource(R.string.order_empty_received),
                    value = order.emptyCylindersReceived.toString(),
                    leadingIcon = Icons.Rounded.PropaneTank,
                    valueStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}
