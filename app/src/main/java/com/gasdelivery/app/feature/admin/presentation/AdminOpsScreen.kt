package com.gasdelivery.app.feature.admin.presentation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PriceChange
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.CompactSearchBar
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.InfoBlue
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.core.designsystem.theme.WarningAmber
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandOption
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminPaymentItem
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductItem
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveProductInput
import com.gasdelivery.app.feature.admin.domain.model.AdminUpdateCustomerInput

@Composable
fun AdminOpsScreen(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val availableSections = state.availableOpsSections()

    LaunchedEffect(state.activeOpsSection) {
        when (state.activeOpsSection) {
            AdminOpsSection.PRODUCTS -> {
                if (state.products.isEmpty() && !state.isLoadingProducts) {
                    onEvent(AdminDashboardEvent.RefreshProducts)
                }
            }
            AdminOpsSection.PAYMENTS -> {
                if (state.payments.isEmpty() && !state.isLoadingPayments) {
                    onEvent(AdminDashboardEvent.LoadPayments())
                }
            }
            AdminOpsSection.PRICES -> {
                if (state.prices.isEmpty() && !state.isLoadingPrices) {
                    onEvent(AdminDashboardEvent.RefreshPrices)
                }
            }
            AdminOpsSection.CUSTOMERS -> {
                if (state.customers.isEmpty() && !state.isLoadingCustomers) {
                    onEvent(AdminDashboardEvent.RefreshCustomers)
                }
            }
        }
    }

    if (availableSections.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(AppSpacing.md)
        ) {
            AppCard {
                Text(
                    text = "এই সেকশনের কোনো অনুমতি (bKash, দাম বা কাস্টমার) আপনার অ্যাকাউন্টে নেই।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    var accordionExpanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (accordionExpanded) 180f else 0f,
        label = "ops_accordion_chevron"
    )
    // Show the currently selected section first at the top of the accordion
    val orderedSections = remember(availableSections, state.activeOpsSection) {
        val current = availableSections.firstOrNull { it == state.activeOpsSection }
        if (current != null) listOf(current) + availableSections.filter { it != current }
        else availableSections
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Expandable Accordion Section Picker (selected item shown at top, no reload button)
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { accordionExpanded = !accordionExpanded }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = opsSectionIcon(state.activeOpsSection),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = state.activeOpsSection.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (accordionExpanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = accordionExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    orderedSections.forEach { section ->
                        val isSelected = state.activeOpsSection == section
                        Surface(
                            onClick = {
                                accordionExpanded = false
                                onEvent(AdminDashboardEvent.SelectOpsSection(section))
                            },
                            shape = RoundedCornerShape(AppRadius.md),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = opsSectionIcon(section),
                                    contentDescription = null,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = section.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        when (state.activeOpsSection) {
            AdminOpsSection.PRODUCTS -> AdminProductsPane(
                state = state,
                onEvent = onEvent,
                modifier = Modifier.weight(1f)
            )
            AdminOpsSection.PAYMENTS -> AdminPaymentsPane(
                state = state,
                onEvent = onEvent,
                modifier = Modifier.weight(1f)
            )
            AdminOpsSection.PRICES -> AdminDailyPricesContent(
                state = state,
                onEvent = onEvent,
                includeBottomNavPadding = false,
                modifier = Modifier.weight(1f)
            )
            AdminOpsSection.CUSTOMERS -> AdminCustomersPane(
                state = state,
                onEvent = onEvent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AdminPaymentsPane(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var rejectTarget by remember { mutableStateOf<AdminPaymentItem?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.paymentStatusFilter == "pending_verification",
                onClick = { onEvent(AdminDashboardEvent.LoadPayments("pending_verification")) },
                label = { Text("অপেক্ষমাণ (Pending)") }
            )
            FilterChip(
                selected = state.paymentStatusFilter == "all",
                onClick = { onEvent(AdminDashboardEvent.LoadPayments("all")) },
                label = { Text("সব পেমেন্ট (All)") }
            )
        }

        StateContent(
            isLoading = state.isLoadingPayments,
            errorMessage = if (state.payments.isEmpty()) state.paymentsError?.asString() else null,
            isEmpty = state.payments.isEmpty(),
            emptyIcon = Icons.Rounded.Payments,
            emptyTitle = "কোনো পেমেন্ট নেই",
            emptyMessage = if (state.paymentStatusFilter == "pending_verification") {
                "সব বিকাশ পেমেন্ট যাচাই করা হয়ে গেছে!"
            } else {
                "কোনো পেমেন্ট রেকর্ড পাওয়া যায়নি।"
            },
            onRetry = { onEvent(AdminDashboardEvent.LoadPayments()) },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.payments, key = { it.id }) { payment ->
                    val canReview = state.hasPermission("payments.verify") &&
                        payment.method == "bkash" &&
                        payment.status == "pending_verification"
                    val isBusy = state.reviewingPaymentId == payment.id

                    AppCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${payment.orderCode ?: "Payment #${payment.id}"} · ${payment.methodLabel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = payment.customerName ?: "Customer",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = Formatters.formatCurrency(payment.amount),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (!payment.bkashTrxId.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "TrxID: ${payment.bkashTrxId}" +
                                    (payment.bkashSenderPhone?.let { " · প্রেরক: $it" } ?: ""),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "স্ট্যাটাস: ${payment.statusLabel}" +
                                (payment.collectorName?.let { " · সংগ্রহকারী: $it" } ?: ""),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (canReview) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppButton(
                                    text = "যাচাই করুন (Verify)",
                                    onClick = { onEvent(AdminDashboardEvent.VerifyPayment(payment.id)) },
                                    isLoading = isBusy,
                                    leadingIcon = Icons.Rounded.CheckCircle,
                                    variant = AppButtonVariant.Success,
                                    modifier = Modifier.weight(1f)
                                )
                                AppButton(
                                    text = "বাতিল",
                                    onClick = {
                                        rejectReason = ""
                                        rejectTarget = payment
                                    },
                                    enabled = !isBusy,
                                    fillWidth = false,
                                    leadingIcon = Icons.Rounded.Close,
                                    variant = AppButtonVariant.Danger
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val target = rejectTarget
    if (target != null) {
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text("বিকাশ পেমেন্ট বাতিল করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TrxID: ${target.bkashTrxId ?: "-"}", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("বাতিলের কারণ") },
                        placeholder = { Text("যেমন: TrxID মেলেনি") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = rejectReason.trim().length >= 3,
                    onClick = {
                        val id = target.id
                        val reason = rejectReason.trim()
                        rejectTarget = null
                        onEvent(AdminDashboardEvent.RejectPayment(id, reason))
                    }
                ) {
                    Text("বাতিল নিশ্চিত করুন", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) { Text("ফিরে যান") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminProductsPane(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFormSheet by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<AdminProductItem?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactSearchBar(
                value = state.productSearch,
                onValueChange = { onEvent(AdminDashboardEvent.ProductSearchChanged(it)) },
                placeholder = "পণ্য বা SKU খুঁজুন...",
                onSearch = { onEvent(AdminDashboardEvent.RefreshProducts) },
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = {
                    editingProduct = null
                    showFormSheet = true
                },
                shape = RoundedCornerShape(AppRadius.md),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.height(40.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "যোগ",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White
                    )
                }
            }
        }

        StateContent(
            isLoading = state.isLoadingProducts,
            errorMessage = if (state.products.isEmpty()) state.productsError?.asString() else null,
            isEmpty = state.products.isEmpty(),
            emptyIcon = Icons.Rounded.Inventory2,
            emptyTitle = "কোনো পণ্য নেই",
            emptyMessage = "উপরের 'যোগ' বাটনে ট্যাপ করে নতুন পণ্য যোগ করুন।",
            onRetry = { onEvent(AdminDashboardEvent.RefreshProducts) },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.products, key = { it.id }) { product ->
                    val ctx = LocalContext.current
                    AppCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!product.imageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(ctx).data(product.imageUrl).crossfade(true).build(),
                                    contentDescription = product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(AppRadius.sm))
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = listOfNotNull(product.brandName, product.name).joinToString(" · "),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.typeLabel} · ${product.sku}" +
                                        (product.sizeKg?.let { " · ${Formatters.formatWeightKg(it)}" } ?: ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = Formatters.formatCurrency(product.currentPrice),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Switch(
                                    checked = product.isActive,
                                    enabled = state.togglingProductId != product.id,
                                    onCheckedChange = { onEvent(AdminDashboardEvent.ToggleProduct(product.id)) }
                                )
                                Text(
                                    text = if (product.isActive) "সক্রিয় (Active)" else "বন্ধ (Inactive)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (product.isActive) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    editingProduct = product
                                    showFormSheet = true
                                },
                                shape = RoundedCornerShape(AppRadius.md)
                            ) {
                                Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("এডিট (Edit)")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormSheet) {
        AdminProductFormBottomSheet(
            existing = editingProduct,
            brands = state.brands,
            isSaving = state.isSavingProduct,
            onDismiss = { showFormSheet = false },
            onSubmit = { input ->
                val target = editingProduct
                if (target == null) {
                    onEvent(AdminDashboardEvent.CreateProduct(input))
                } else {
                    onEvent(AdminDashboardEvent.UpdateProduct(target.id, input))
                }
                showFormSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminProductFormBottomSheet(
    existing: AdminProductItem?,
    brands: List<AdminBrandOption>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AdminSaveProductInput) -> Unit
) {
    val context = LocalContext.current
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var type by remember(existing) { mutableStateOf(existing?.type ?: "refill") }
    var brandId by remember(existing) { mutableStateOf(existing?.brandId) }
    var priceText by remember(existing) {
        mutableStateOf(existing?.let { Formatters.formatInputAmount(it.currentPrice) }.orEmpty())
    }
    var sizeText by remember(existing) {
        mutableStateOf(existing?.sizeKg?.let { Formatters.formatInputAmount(it) }.orEmpty())
    }
    var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
    var imageData by remember(existing) { mutableStateOf<String?>(null) }
    var encodedKb by remember(existing) { mutableStateOf<Int?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val encoded = AdminImageEncoder.encodeUriUnderKb(context, uri, 200)
            if (encoded != null) {
                imageData = encoded.dataUri
                encodedKb = encoded.sizeKb
                errorMsg = null
            } else {
                errorMsg = "ছবি পড়া যায়নি। অন্য একটি ছবি দিন।"
            }
        }
    }

    val productTypes = listOf(
        "refill" to "রিফিল (Refill)",
        "package" to "প্যাকেজ (Package)",
        "accessory" to "এক্সেসরিজ (Accessory)"
    )
    val weightPresets = listOf("12", "35", "45")
    val isAccessory = type == "accessory"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (existing == null) "নতুন পণ্য যোগ করুন (Add Product)" else "পণ্য এডিট করুন (Edit Product)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Type selector
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(productTypes) { (key, label) ->
                    FilterChip(
                        selected = type == key,
                        onClick = {
                            type = key
                            if (key == "accessory") sizeText = ""
                        },
                        label = { Text(label) }
                    )
                }
            }

            // Brand selector
            if (brands.isNotEmpty()) {
                Text(
                    text = "ব্র্যান্ড (Brand — Optional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = brandId == null,
                            onClick = { brandId = null },
                            label = { Text("কোনো ব্র্যান্ড নেই") }
                        )
                    }
                    items(brands, key = { it.id }) { brand ->
                        FilterChip(
                            selected = brandId == brand.id,
                            onClick = { brandId = brand.id },
                            label = { Text(brand.name) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("পণ্যের নাম (Product Name) *") },
                placeholder = { Text(if (isAccessory) "যেমন: 2-Burner Gas Stove" else "যেমন: 12 kg Refill") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it; errorMsg = null },
                    label = { Text("দাম (Price ৳) *") },
                    prefix = { Text("৳") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                if (!isAccessory) {
                    OutlinedTextField(
                        value = sizeText,
                        onValueChange = { sizeText = it },
                        label = { Text("ওজন (kg)") },
                        placeholder = { Text("12") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (!isAccessory) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(weightPresets) { kg ->
                        FilterChip(
                            selected = sizeText.trim() == kg,
                            onClick = { sizeText = kg },
                            label = { Text("$kg kg") }
                        )
                    }
                }
            }

            AppButton(
                text = when {
                    encodedKb != null -> "পণ্যের ছবি নির্বাচিত (${encodedKb} KB / <200 KB)"
                    !existing?.imageUrl.isNullOrBlank() -> "পণ্যের ছবি পরিবর্তন করুন (<200 KB)"
                    else -> "গ্যালারি থেকে পণ্যের ছবি দিন (<200 KB)"
                },
                onClick = { imagePicker.launch("image/*") },
                variant = AppButtonVariant.Outlined,
                leadingIcon = Icons.Rounded.Image
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("সংক্ষিপ্ত বিবরণ (Optional)") },
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )

            if (!errorMsg.isNullOrBlank()) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            AppButton(
                text = if (existing == null) "পণ্য তৈরি করুন (Create)" else "পরিবর্তন সেভ করুন (Save)",
                isLoading = isSaving,
                onClick = {
                    val trimmedName = name.trim()
                    val parsedPrice = priceText.trim().toDoubleOrNull()
                    val parsedSize = if (isAccessory) {
                        null
                    } else {
                        sizeText.trim().takeIf { it.isNotBlank() }?.toDoubleOrNull()
                    }
                    when {
                        trimmedName.isBlank() -> errorMsg = "পণ্যের নাম লিখুন।"
                        parsedPrice == null || parsedPrice <= 0.0 -> errorMsg = "সঠিক দাম লিখুন (0 এর বেশি)।"
                        !isAccessory && sizeText.isNotBlank() && (parsedSize == null || parsedSize <= 0.0) ->
                            errorMsg = "সঠিক ওজন (kg) লিখুন।"
                        else -> onSubmit(
                            AdminSaveProductInput(
                                brandId = brandId,
                                type = type,
                                name = trimmedName,
                                sku = null,
                                sizeKg = parsedSize,
                                description = description.trim().takeIf { it.isNotBlank() },
                                imageData = imageData,
                                currentPrice = parsedPrice,
                                isActive = existing?.isActive ?: true
                            )
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AdminCustomersPane(
    state: AdminDashboardUiState,
    onEvent: (AdminDashboardEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val canEditCustomer = state.hasPermission("customers.edit")
    var editingCustomer by remember { mutableStateOf<AdminCustomerItem?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        CompactSearchBar(
            value = state.customerSearch,
            onValueChange = { onEvent(AdminDashboardEvent.CustomerSearchChanged(it)) },
            placeholder = "নাম, ফোন, ইমেইল বা এলাকা খুঁজুন...",
            onSearch = { onEvent(AdminDashboardEvent.RefreshCustomers) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = 4.dp)
        )

        StateContent(
            isLoading = state.isLoadingCustomers,
            errorMessage = if (state.customers.isEmpty()) state.customersError?.asString() else null,
            isEmpty = state.customers.isEmpty(),
            emptyIcon = Icons.Rounded.People,
            emptyTitle = "কোনো কাস্টমার নেই",
            emptyMessage = "অন্য নাম বা ফোন নম্বর দিয়ে খুঁজুন।",
            onRetry = { onEvent(AdminDashboardEvent.RefreshCustomers) },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.customers, key = { it.id }) { customer ->
                    AdminCustomerCard(
                        customer = customer,
                        canEdit = canEditCustomer,
                        onEdit = { editingCustomer = customer },
                        onCall = { phone ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                            }
                        }
                    )
                }
            }
        }
    }

    editingCustomer?.let { target ->
        var name by remember(target.id) { mutableStateOf(target.name) }
        var phone by remember(target.id) { mutableStateOf(target.phone.orEmpty()) }
        var address by remember(target.id) { mutableStateOf(target.address.orEmpty()) }
        var area by remember(target.id) { mutableStateOf(target.area.orEmpty()) }
        var landmark by remember(target.id) { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { editingCustomer = null },
            title = { Text("কাস্টমার তথ্য আপডেট", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("নাম *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("ফোন নম্বর *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("ঠিকানা *") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("এলাকা (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it },
                        label = { Text("ল্যান্ডমার্ক (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.trim().isNotEmpty() && phone.trim().isNotEmpty() && address.trim().isNotEmpty(),
                    onClick = {
                        onEvent(
                            AdminDashboardEvent.UpdateCustomer(
                                customerId = target.id,
                                input = AdminUpdateCustomerInput(
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    address = address.trim(),
                                    area = area.trim().takeIf { it.isNotEmpty() },
                                    landmark = landmark.trim().takeIf { it.isNotEmpty() }
                                )
                            )
                        )
                        editingCustomer = null
                    }
                ) {
                    Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCustomer = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

private fun opsSectionIcon(section: AdminOpsSection) = when (section) {
    AdminOpsSection.PRICES -> Icons.Rounded.PriceChange
    AdminOpsSection.PRODUCTS -> Icons.Rounded.Inventory2
    AdminOpsSection.PAYMENTS -> Icons.Rounded.Payments
    AdminOpsSection.CUSTOMERS -> Icons.Rounded.People
}

@Composable
private fun AdminCustomerCard(
    customer: AdminCustomerItem,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onCall: (String) -> Unit
) {
    AppCard(contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customer.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = listOfNotNull(customer.phone, customer.email).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!customer.area.isNullOrBlank() || !customer.address.isNullOrBlank()) {
                    Text(
                        text = listOfNotNull(customer.area, customer.address).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (canEdit) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit customer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!customer.phone.isNullOrBlank()) {
                    IconButton(onClick = { onCall(customer.phone) }) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Call customer",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${customer.ordersCount} অর্ডার · ${Formatters.formatCurrency(customer.totalSpent)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (customer.googleConnected) {
                    Surface(
                        shape = RoundedCornerShape(AppRadius.pill),
                        color = InfoBlue.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, null, tint = InfoBlue, modifier = Modifier.size(12.dp))
                            Text("Google", style = MaterialTheme.typography.labelSmall, color = InfoBlue)
                        }
                    }
                }
                if (customer.hasPushToken) {
                    Surface(
                        shape = RoundedCornerShape(AppRadius.pill),
                        color = SuccessGreen.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, null, tint = SuccessGreen, modifier = Modifier.size(12.dp))
                            Text("Push", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                        }
                    }
                }
            }
        }
    }
}
