package com.gasdelivery.app.feature.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.InfoRow
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen

@Composable
fun ProfileSettingsCard(
    appVersionLabel: String,
    isLocationActive: Boolean,
    isLoggingOut: Boolean,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            InfoRow(
                label = stringResource(R.string.profile_location_tracking),
                value = stringResource(
                    if (isLocationActive) {
                        R.string.profile_location_active
                    } else {
                        R.string.profile_location_inactive
                    }
                ),
                leadingIcon = Icons.Rounded.LocationOn,
                valueColor = if (isLocationActive) {
                    SuccessGreen
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            InfoRow(
                label = stringResource(R.string.profile_app_version),
                value = appVersionLabel,
                leadingIcon = Icons.Rounded.Info
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.lg))

        AppButton(
            text = stringResource(R.string.profile_logout),
            onClick = onLogoutClick,
            isLoading = isLoggingOut,
            leadingIcon = Icons.AutoMirrored.Rounded.Logout,
            variant = AppButtonVariant.Danger
        )
    }
}
