package com.gasdelivery.app.feature.order.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppSegmentedControl
import com.gasdelivery.app.core.designsystem.components.AppTextField
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import com.gasdelivery.app.feature.order.presentation.DeliverSheetState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliverOrderBottomSheet(
    order: Order,
    state: DeliverSheetState,
    onDismiss: () -> Unit,
    onPaymentMethodSelect: (PaymentMethod) -> Unit,
    onAmountChange: (String) -> Unit,
    onTrxIdChange: (String) -> Unit,
    onSenderChange: (String) -> Unit,
    onIncrementCylinders: () -> Unit,
    onDecrementCylinders: () -> Unit,
    onNotesChange: (String) -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md)
                .padding(bottom = AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
                Text(
                    text = stringResource(R.string.deliver_sheet_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.deliver_sheet_subtitle,
                        order.code,
                        Formatters.formatCurrency(order.totals.amountDue)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = state.generalError != null) {
                Text(
                    text = state.generalError?.asString().orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(AppSpacing.sm)
                )
            }

            AnimatedVisibility(visible = state.isAlreadyPaid || state.hasUpfrontBkashPending) {
                val bannerText = when {
                    state.isAlreadyPaid -> "Payment already verified (${Formatters.formatCurrency(order.totals.amountPaid)}). Just confirm empty cylinders & hand over."
                    else -> "Customer submitted bKash upfront (TrxID: ${state.existingBkashTrxId.orEmpty()}). Keep bKash selected to confirm delivery without collecting cash, or switch to Cash if paid in hand."
                }
                Text(
                    text = bannerText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(AppSpacing.sm)
                )
            }

            if (!state.isAlreadyPaid) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(
                        text = stringResource(R.string.deliver_payment_method_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AppSegmentedControl(
                        options = listOf(PaymentMethod.CASH, PaymentMethod.BKASH),
                        selected = state.paymentMethod,
                        onSelect = onPaymentMethodSelect,
                        enabled = !state.isSubmitting,
                        labelProvider = { it.localizedLabel() }
                    )
                }

                if (!state.useExistingPayment) {
                    AppTextField(
                        value = state.amountInput,
                        onValueChange = onAmountChange,
                        label = stringResource(R.string.deliver_amount_label),
                        placeholder = stringResource(R.string.deliver_amount_placeholder),
                        errorMessage = state.amountError?.asString(),
                        enabled = !state.isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        )
                    )

                    AnimatedVisibility(
                        visible = state.paymentMethod == PaymentMethod.BKASH,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            AppTextField(
                                value = state.bkashTrxId,
                                onValueChange = onTrxIdChange,
                                label = stringResource(R.string.deliver_bkash_trx_label),
                                placeholder = stringResource(R.string.deliver_bkash_trx_placeholder),
                                errorMessage = state.trxIdError?.asString(),
                                enabled = !state.isSubmitting,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    keyboardType = KeyboardType.Ascii,
                                    imeAction = ImeAction.Next
                                )
                            )

                            AppTextField(
                                value = state.bkashSender,
                                onValueChange = onSenderChange,
                                label = stringResource(R.string.deliver_bkash_sender_label),
                                placeholder = stringResource(R.string.deliver_bkash_sender_placeholder),
                                errorMessage = state.senderError?.asString(),
                                enabled = !state.isSubmitting,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                )
                            )

                            if (state.bkashSender != order.customer.phone) {
                                AssistChip(
                                    onClick = { onSenderChange(order.customer.phone) },
                                    enabled = !state.isSubmitting,
                                    label = {
                                        Text(
                                            text = stringResource(
                                                R.string.deliver_use_customer_phone,
                                                order.customer.phone
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            EmptyCylindersStepperRow(
                count = state.emptyCylindersReceived,
                expected = order.emptyCylindersExpected,
                enabled = !state.isSubmitting,
                onIncrement = onIncrementCylinders,
                onDecrement = onDecrementCylinders
            )

            AppTextField(
                value = state.riderNotes,
                onValueChange = onNotesChange,
                label = stringResource(R.string.deliver_notes_label),
                placeholder = stringResource(R.string.deliver_notes_placeholder),
                errorMessage = state.notesError?.asString(),
                enabled = !state.isSubmitting,
                singleLine = false,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )

            Spacer(modifier = Modifier.height(AppSpacing.xxs))

            AppButton(
                text = stringResource(R.string.deliver_confirm_button),
                onClick = onConfirm,
                isLoading = state.isSubmitting,
                leadingIcon = Icons.Rounded.CheckCircle,
                variant = AppButtonVariant.Success
            )
        }
    }
}

@Composable
private fun EmptyCylindersStepperRow(
    count: Int,
    expected: Int,
    enabled: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = MaterialTheme.shapes.medium
            )
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.deliver_empty_cylinders_label),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.deliver_empty_expected_hint, expected),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            FilledIconButton(
                onClick = onDecrement,
                enabled = enabled && count > 0,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.deliver_decrease_cylinders)
                )
            }

            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            FilledIconButton(
                onClick = onIncrement,
                enabled = enabled,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.deliver_increase_cylinders)
                )
            }
        }
    }
}
