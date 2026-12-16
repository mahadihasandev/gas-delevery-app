package com.gasdelivery.app.feature.customer.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppSegmentedControl
import com.gasdelivery.app.core.designsystem.components.AppTextField
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod

@Composable
fun CheckoutPaymentCard(
    selectedMethod: PaymentMethod,
    bkashTrxId: String,
    bkashTrxError: String?,
    bkashSender: String,
    bkashSenderError: String?,
    enabled: Boolean,
    onMethodSelected: (PaymentMethod) -> Unit,
    onBkashTrxChanged: (String) -> Unit,
    onBkashSenderChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier.animateContentSize(),
        elevationDp = 0.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = stringResource(R.string.cart_payment_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            AppSegmentedControl(
                options = listOf(PaymentMethod.CASH, PaymentMethod.BKASH),
                selected = selectedMethod,
                onSelect = onMethodSelected,
                labelProvider = { method ->
                    when (method) {
                        PaymentMethod.CASH -> stringResource(R.string.cart_payment_cod)
                        PaymentMethod.BKASH -> stringResource(R.string.cart_payment_bkash)
                    }
                }
            )

            Text(
                text = if (selectedMethod == PaymentMethod.CASH) {
                    stringResource(R.string.cart_cod_hint)
                } else {
                    stringResource(R.string.cart_bkash_hint)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(
                visible = selectedMethod == PaymentMethod.BKASH,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    AppTextField(
                        value = bkashTrxId,
                        onValueChange = onBkashTrxChanged,
                        label = stringResource(R.string.deliver_bkash_trx_label),
                        placeholder = stringResource(R.string.deliver_bkash_trx_placeholder),
                        errorMessage = bkashTrxError,
                        enabled = enabled,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Next
                        )
                    )
                    AppTextField(
                        value = bkashSender,
                        onValueChange = onBkashSenderChanged,
                        label = stringResource(R.string.deliver_bkash_sender_label),
                        placeholder = stringResource(R.string.deliver_bkash_sender_placeholder),
                        errorMessage = bkashSenderError,
                        enabled = enabled,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        )
                    )
                }
            }
        }
    }
}
