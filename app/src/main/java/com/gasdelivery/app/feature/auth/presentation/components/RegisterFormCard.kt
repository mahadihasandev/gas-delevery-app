package com.gasdelivery.app.feature.auth.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppTextField
import com.gasdelivery.app.core.designsystem.components.InlineErrorBannerCard
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.feature.auth.presentation.RegisterEvent
import com.gasdelivery.app.feature.auth.presentation.RegisterUiState

@Composable
fun RegisterFormCard(
    state: RegisterUiState,
    onEvent: (RegisterEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            Text(
                text = stringResource(R.string.register_title),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(R.string.register_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = state.generalError != null) {
                state.generalError?.let { err ->
                    InlineErrorBannerCard(message = err.asString())
                }
            }

            AppTextField(
                value = state.name,
                onValueChange = { onEvent(RegisterEvent.NameChanged(it)) },
                label = stringResource(R.string.register_name_label),
                placeholder = stringResource(R.string.register_name_placeholder),
                errorMessage = state.nameError?.asString(),
                enabled = !state.isSubmitting,
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            AppTextField(
                value = state.email,
                onValueChange = { onEvent(RegisterEvent.EmailChanged(it)) },
                label = stringResource(R.string.login_email_label),
                placeholder = stringResource(R.string.login_email_placeholder),
                errorMessage = state.emailError?.asString(),
                enabled = !state.isSubmitting,
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
            )

            AppTextField(
                value = state.phone,
                onValueChange = { onEvent(RegisterEvent.PhoneChanged(it)) },
                label = stringResource(R.string.login_phone_label),
                placeholder = stringResource(R.string.login_phone_placeholder),
                errorMessage = state.phoneError?.asString(),
                enabled = !state.isSubmitting,
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
            )

            OptionalLiveLocationCard(
                selectedLocation = if (state.lat != null && state.lng != null) {
                    CapturedLiveLocation(
                        lat = state.lat,
                        lng = state.lng,
                        address = state.address.takeIf { it.isNotBlank() },
                        area = state.area.takeIf { it.isNotBlank() }
                    )
                } else {
                    null
                },
                enabled = !state.isSubmitting,
                onLocationCaptured = { loc ->
                    onEvent(
                        RegisterEvent.LiveLocationSelected(
                            lat = loc.lat,
                            lng = loc.lng,
                            address = loc.address,
                            area = loc.area
                        )
                    )
                },
                onLocationCleared = { onEvent(RegisterEvent.ClearLiveLocation) }
            )

            AppTextField(
                value = state.address,
                onValueChange = { onEvent(RegisterEvent.AddressChanged(it)) },
                label = stringResource(R.string.register_address_label),
                placeholder = stringResource(R.string.register_address_placeholder),
                enabled = !state.isSubmitting,
                leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            AppTextField(
                value = state.area,
                onValueChange = { onEvent(RegisterEvent.AreaChanged(it)) },
                label = stringResource(R.string.register_area_label),
                placeholder = stringResource(R.string.register_area_placeholder),
                enabled = !state.isSubmitting,
                leadingIcon = { Icon(Icons.Rounded.LocationCity, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            AppTextField(
                value = state.password,
                onValueChange = { onEvent(RegisterEvent.PasswordChanged(it)) },
                label = stringResource(R.string.login_password_label),
                placeholder = stringResource(R.string.login_password_placeholder),
                errorMessage = state.passwordError?.asString(),
                enabled = !state.isSubmitting,
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { onEvent(RegisterEvent.TogglePasswordVisibility) }) {
                        Icon(
                            imageVector = if (state.isPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null
                        )
                    }
                },
                visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
            )

            AppButton(
                text = stringResource(R.string.register_submit),
                onClick = { onEvent(RegisterEvent.Submit) },
                isLoading = state.isSubmitting
            )
        }
    }
}
