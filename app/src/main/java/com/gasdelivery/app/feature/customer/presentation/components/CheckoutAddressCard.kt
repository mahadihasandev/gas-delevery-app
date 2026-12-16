package com.gasdelivery.app.feature.customer.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppTextField
import com.gasdelivery.app.core.designsystem.theme.AppSpacing

@Composable
fun CheckoutAddressCard(
    phone: String,
    phoneError: String?,
    address: String,
    addressError: String?,
    notes: String,
    enabled: Boolean,
    onPhoneChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier,
        elevationDp = 0.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = stringResource(R.string.cart_delivery_details),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            AppTextField(
                value = phone,
                onValueChange = onPhoneChange,
                label = stringResource(R.string.login_phone_label),
                placeholder = stringResource(R.string.login_phone_placeholder),
                errorMessage = phoneError,
                enabled = enabled,
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
            )

            AppTextField(
                value = address,
                onValueChange = onAddressChange,
                label = stringResource(R.string.register_address_label),
                placeholder = stringResource(R.string.register_address_placeholder),
                errorMessage = addressError,
                enabled = enabled,
                singleLine = false,
                leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            AppTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = stringResource(R.string.cart_notes_label),
                placeholder = stringResource(R.string.cart_notes_placeholder),
                enabled = enabled,
                singleLine = false,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
        }
    }
}
