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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.order.domain.model.OrderCustomer

/**
 * Polished customer contact card wrapping [AppCard] with initials avatar and quick call actions.
 */
@Composable
fun CustomerContactCard(
    customer: OrderCustomer,
    onCallClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val initials = customer.name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "C" }

    AppCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.order_customer_section),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = customer.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = customer.phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            AppButton(
                text = stringResource(R.string.order_call_customer),
                onClick = { onCallClick(customer.phone) },
                leadingIcon = Icons.Rounded.Call,
                variant = AppButtonVariant.Secondary,
                modifier = Modifier.weight(1f),
                fillWidth = false
            )
            if (!customer.altPhone.isNullOrBlank()) {
                AppButton(
                    text = stringResource(R.string.order_call_alt),
                    onClick = { onCallClick(customer.altPhone) },
                    leadingIcon = Icons.Rounded.Call,
                    variant = AppButtonVariant.Outlined,
                    modifier = Modifier.weight(1f),
                    fillWidth = false
                )
            }
        }
    }
}
