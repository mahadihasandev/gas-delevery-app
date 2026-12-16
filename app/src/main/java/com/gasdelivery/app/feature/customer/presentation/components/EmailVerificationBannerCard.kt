package com.gasdelivery.app.feature.customer.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.WarningAmber

@Composable
fun EmailVerificationBannerCard(
    email: String,
    isResending: Boolean,
    isChecking: Boolean,
    onResendClick: () -> Unit,
    onCheckVerifiedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MarkEmailUnread,
                    contentDescription = null,
                    tint = WarningAmber
                )
                Text(
                    text = stringResource(R.string.customer_verify_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = stringResource(R.string.customer_verify_body, email),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
            ) {
                AppButton(
                    text = stringResource(R.string.customer_verify_resend),
                    onClick = onResendClick,
                    isLoading = isResending,
                    variant = AppButtonVariant.Outlined,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    text = stringResource(R.string.customer_verify_check),
                    onClick = onCheckVerifiedClick,
                    isLoading = isChecking,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
