package com.gasdelivery.app.feature.admin.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminCreateOrderInput
import com.gasdelivery.app.feature.admin.domain.model.AdminCreateOrderItemInput

@Composable
fun AdminCreateOrderScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var deliveryFeeText by remember { mutableStateOf("0") }
    var discountText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var selectedRiderId by remember { mutableStateOf<Long?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var productSearch by remember { mutableStateOf("") }
    var productTypeFilter by remember { mutableStateOf("all") }
    var lastLookedUpDigits by remember { mutableStateOf("") }
    val quantities = remember { mutableStateMapOf<Long, Int>() }

    LaunchedEffect(Unit) {
        onEvent(AdminDashboardEvent.ClearCustomerLookup)
        if (state.prices.isEmpty()) onEvent(AdminDashboardEvent.RefreshPrices)
        if (state.activeRiders.isEmpty()) onEvent(AdminDashboardEvent.LoadOrders())
    }

    DisposableEffect(Unit) {
        onDispose { onEvent(AdminDashboardEvent.ClearCustomerLookup) }
    }

    // Auto-fill returning customer details when phone lookup succeeds
    LaunchedEffect(state.customerLookupResult) {
        val found = state.customerLookupResult
        if (found != null) {
            name = found.name
            address = found.address
            area = found.area.orEmpty()
            landmark = found.landmark.orEmpty()
        }
    }

    val filteredProducts = remember(state.prices, productSearch, productTypeFilter) {
        val q = productSearch.trim().lowercase()
        state.prices.filter { p ->
            val typeOk = productTypeFilter == "all" || p.type == productTypeFilter
            val queryOk = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.brandName.orEmpty().lowercase().contains(q)
            typeOk && queryOk
        }
    }

    val subtotal = state.prices.sumOf { p -> (quantities[p.id] ?: 0) * p.currentPrice }
    val deliveryFee = deliveryFeeText.trim().toDoubleOrNull() ?: 0.0
    val discount = discountText.trim().toDoubleOrNull() ?: 0.0
    val total = (subtotal + deliveryFee - discount).coerceAtLeast(0.0)
    val selectedItemCount = quantities.values.sum()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "নতুন ফোন অর্ডার (New Order)",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "customer_card") {
                    AppCard {
                        Text(
                            text = "১. কাস্টমার ও ঠিকানা (Customer)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                formError = null
                                val digits = it.filter { c -> c.isDigit() }
                                if (digits.length < 11) {
                                    lastLookedUpDigits = ""
                                    if (state.customerLookupResult != null) {
                                        onEvent(AdminDashboardEvent.ClearCustomerLookup)
                                    }
                                } else if (digits != lastLookedUpDigits) {
                                    lastLookedUpDigits = digits
                                    onEvent(AdminDashboardEvent.LookupCustomerByPhone(digits))
                                }
                            },
                            label = { Text("মোবাইল নম্বর (Phone) *") },
                            placeholder = { Text("017XXXXXXXX") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            trailingIcon = {
                                IconButton(onClick = {
                                    val digits = phone.filter { c -> c.isDigit() }
                                    lastLookedUpDigits = digits
                                    onEvent(AdminDashboardEvent.LookupCustomerByPhone(digits))
                                }) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Lookup")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (state.customerLookupResult != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "পুরনো কাস্টমার পাওয়া গেছে — তথ্য অটো-ফিল হয়েছে!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; formError = null },
                            label = { Text("কাস্টমারের নাম (Name) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it; formError = null },
                            label = { Text("ডেলিভারি ঠিকানা (Address) *") },
                            singleLine = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = area,
                                onValueChange = { area = it },
                                label = { Text("এলাকা (Area)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = landmark,
                                onValueChange = { landmark = it },
                                label = { Text("ল্যান্ডমার্ক") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item(key = "products_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "২. পণ্য নির্বাচন করুন (${selectedItemCount}টি নির্বাচিত)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = productSearch,
                            onValueChange = { productSearch = it },
                            placeholder = { Text("ব্র্যান্ড বা পণ্য খুঁজুন...") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            shape = RoundedCornerShape(AppRadius.md),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val typeChips = listOf(
                            "all" to "সব",
                            "refill" to "রিফিল",
                            "package" to "প্যাকেজ",
                            "accessory" to "এক্সেসরিজ"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(typeChips) { (key, label) ->
                                FilterChip(
                                    selected = productTypeFilter == key,
                                    onClick = { productTypeFilter = key },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }

                items(filteredProducts, key = { it.id }) { product ->
                    val qty = quantities[product.id] ?: 0
                    AppCard(contentPadding = PaddingValues(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = listOfNotNull(product.brandName, product.name).joinToString(" · "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.typeLabel} · ${Formatters.formatCurrency(product.currentPrice)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (qty > 1) quantities[product.id] = qty - 1
                                        else quantities.remove(product.id)
                                    },
                                    enabled = qty > 0
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                                }
                                Text(
                                    text = "$qty",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = {
                                        formError = null
                                        quantities[product.id] = qty + 1
                                    }
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                item(key = "rider_and_fees") {
                    AppCard {
                        Text(
                            text = "৩. রাইডার ও চার্জ (Optional)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedRiderId == null,
                                    onClick = { selectedRiderId = null },
                                    label = { Text("পরে দিন (Pending)") }
                                )
                            }
                            items(state.activeRiders, key = { it.id }) { rider ->
                                FilterChip(
                                    selected = selectedRiderId == rider.id,
                                    onClick = { selectedRiderId = rider.id },
                                    label = { Text(rider.name + if (rider.isOnDuty) " • অন" else "") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = deliveryFeeText,
                                onValueChange = { deliveryFeeText = it },
                                label = { Text("ডেলিভারি ফি (৳)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = discountText,
                                onValueChange = { discountText = it },
                                label = { Text("ডিসকাউন্ট (৳)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("নোট (Optional)") },
                            singleLine = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Surface(tonalElevation = 0.dp, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!formError.isNullOrBlank()) {
                        Text(
                            text = formError.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("মোট বিল (Total)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = Formatters.formatCurrency(total),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    AppButton(
                        text = "অর্ডার নিশ্চিত করুন (Create Order)",
                        isLoading = state.isCreatingOrder,
                        onClick = {
                            val selectedItems = quantities.entries
                                .filter { it.value > 0 }
                                .map { AdminCreateOrderItemInput(productId = it.key, quantity = it.value) }
                            when {
                                phone.trim().length < 7 -> formError = "সঠিক মোবাইল নম্বর দিন।"
                                name.trim().isBlank() -> formError = "কাস্টমারের নাম দিন।"
                                address.trim().isBlank() -> formError = "ডেলিভারি ঠিকানা দিন।"
                                selectedItems.isEmpty() -> formError = "কমপক্ষে একটি পণ্য নির্বাচন করুন।"
                                else -> onEvent(
                                    AdminDashboardEvent.CreatePhoneOrder(
                                        AdminCreateOrderInput(
                                            customerName = name.trim(),
                                            customerPhone = phone.trim(),
                                            deliveryAddress = address.trim(),
                                            deliveryArea = area.trim().takeIf { it.isNotBlank() },
                                            deliveryLandmark = landmark.trim().takeIf { it.isNotBlank() },
                                            items = selectedItems,
                                            deliveryFee = deliveryFee,
                                            discount = discount,
                                            riderId = selectedRiderId,
                                            notes = notes.trim().takeIf { it.isNotBlank() }
                                        )
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
