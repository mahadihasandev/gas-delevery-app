package com.gasdelivery.app.feature.customer.presentation.cart

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.BdPhoneValidationResult
import com.gasdelivery.app.core.common.util.Validators
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.EmptyState
import com.gasdelivery.app.core.designsystem.components.InlineErrorBannerCard
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.storage.SessionState
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.customer.presentation.components.CartItemCard
import com.gasdelivery.app.feature.customer.presentation.components.CartSummaryCard
import com.gasdelivery.app.feature.customer.presentation.components.CheckoutAddressCard
import com.gasdelivery.app.feature.customer.presentation.components.CheckoutGpsLocationCard
import com.gasdelivery.app.feature.customer.presentation.components.CheckoutPaymentCard
import com.gasdelivery.app.feature.customer.presentation.components.EmailVerificationBannerCard
import com.gasdelivery.app.feature.customer.presentation.components.EmptySwapNoticeCard
import com.gasdelivery.app.feature.customer.presentation.components.OrderPlacedSuccessCard
import com.gasdelivery.app.feature.location.service.LocationPermissionHelper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

@Composable
fun CustomerCartScreen(
    appContainer: AppContainer,
    onBrowseShop: () -> Unit,
    onRequireLogin: () -> Unit,
    onTrackOrder: (String) -> Unit,
    onShowSnackbar: (String) -> Unit,
    viewModel: CustomerCartViewModel = viewModel(
        factory = viewModelFactory {
            CustomerCartViewModel(
                cartManager = appContainer.cartManager,
                customerRepository = appContainer.customerRepository,
                authRepository = appContainer.authRepository,
                sessionManager = appContainer.sessionManager
            )
        }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cartState by appContainer.cartManager.state.collectAsStateWithLifecycle()
    val sessionState by appContainer.sessionManager.sessionState.collectAsStateWithLifecycle()
    val customer by appContainer.sessionManager.cachedCustomer.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showPhonePromptDialog by remember { mutableStateOf(false) }
    var dialogPhoneInput by remember { mutableStateOf("") }
    var dialogPhoneError by remember { mutableStateOf<String?>(null) }

    fun fetchCurrentGps() {
        viewModel.onEvent(CustomerCartEvent.GpsLocatingChanged(true))
        captureDeviceGpsLocation(
            context = context,
            onSuccess = { lat, lng ->
                scope.launch {
                    val (areaHint, addrHint) = reverseGeocodeHint(context, lat, lng)
                    viewModel.onEvent(
                        CustomerCartEvent.GpsLocationCaptured(
                            lat = lat,
                            lng = lng,
                            areaHint = areaHint,
                            addressHint = addrHint
                        )
                    )
                    appContainer.toastManager.success("Live GPS location pinned!")
                }
            },
            onFailure = { err ->
                viewModel.onEvent(CustomerCartEvent.GpsFailed(err))
                appContainer.toastManager.error(err)
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentGps()
        } else {
            viewModel.onEvent(
                CustomerCartEvent.GpsFailed(
                    "Location permission is required so your delivery man knows where to deliver."
                )
            )
        }
    }

    fun requestAndFetchGps() {
        if (LocationPermissionHelper.hasAnyLocation(context)) {
            fetchCurrentGps()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Automatically capture live GPS location as soon as the user enters the Cart screen
    LaunchedEffect(cartState.isEmpty) {
        if (!cartState.isEmpty && state.currentLat == null && !state.isLocatingGps) {
            requestAndFetchGps()
        }
    }

    LaunchedEffect(state.placedOrderCode) {
        state.placedOrderCode?.let { code ->
            appContainer.toastManager.success("Order $code placed! Waiting for delivery man.")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CustomerCartEffect.RequireLogin -> onRequireLogin()
                CustomerCartEffect.RequestCurrentGpsLocation -> requestAndFetchGps()
                CustomerCartEffect.PromptPhoneNumber -> {
                    dialogPhoneInput = state.phone
                    dialogPhoneError = null
                    showPhonePromptDialog = true
                }
                is CustomerCartEffect.ShowMessage -> appContainer.toastManager.info(effect.message.asString(context))
            }
        }
    }

    if (showPhonePromptDialog) {
        val isGoogleMissingPhone = customer?.phone.isNullOrBlank()
        AlertDialog(
            onDismissRequest = { showPhonePromptDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "মোবাইল নম্বর দিন (Phone Number)",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isGoogleMissingPhone) {
                            "অর্ডার নিশ্চিত ও ডেলিভারির সময় যোগাযোগের জন্য আপনার ১১ সংখ্যার মোবাইল নম্বর দিন।"
                        } else {
                            "সঠিক ১১ সংখ্যার বাংলাদেশি মোবাইল নম্বর দিন (যেমন: 017XXXXXXXX)।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = dialogPhoneInput,
                        onValueChange = {
                            dialogPhoneInput = it
                            dialogPhoneError = null
                        },
                        label = { Text("মোবাইল নম্বর *") },
                        placeholder = { Text("017XXXXXXXX") },
                        singleLine = true,
                        isError = dialogPhoneError != null,
                        supportingText = dialogPhoneError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(AppRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                AppButton(
                    text = "নিশ্চিত ও অর্ডার করুন",
                    fillWidth = false,
                    variant = AppButtonVariant.Success,
                    onClick = {
                        when (val result = Validators.validateBdPhone(dialogPhoneInput)) {
                            is BdPhoneValidationResult.Valid -> {
                                showPhonePromptDialog = false
                                viewModel.onEvent(CustomerCartEvent.ConfirmPhoneAndPlaceOrder(result.normalized))
                            }
                            BdPhoneValidationResult.Required -> {
                                dialogPhoneError = "মোবাইল নম্বর লিখুন।"
                            }
                            BdPhoneValidationResult.InvalidFormat -> {
                                dialogPhoneError = "সঠিক ১১ সংখ্যার নম্বর দিন (01XXXXXXXXX)।"
                            }
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showPhonePromptDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    val isSignedInCustomer = sessionState == SessionState.CustomerAuthenticated

    AnimatedContent(
        targetState = Pair(state.placedOrderCode, cartState.isEmpty),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "cart_screen_state",
        modifier = Modifier.fillMaxSize()
    ) { (placedCode, isEmpty) ->
        when {
            placedCode != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(AppSpacing.md),
                    contentAlignment = Alignment.Center
                ) {
                    OrderPlacedSuccessCard(
                        orderCode = placedCode,
                        onTrackOrder = {
                            viewModel.onEvent(CustomerCartEvent.DismissOrderSuccess)
                            onTrackOrder(placedCode)
                        },
                        onContinueShopping = {
                            viewModel.onEvent(CustomerCartEvent.DismissOrderSuccess)
                            onBrowseShop()
                        }
                    )
                }
            }

            isEmpty -> {
                EmptyState(
                    icon = Icons.Rounded.ShoppingCart,
                    title = stringResource(R.string.cart_empty_title),
                    message = stringResource(R.string.cart_empty_body),
                    actionLabel = stringResource(R.string.cart_browse_cta),
                    onAction = onBrowseShop
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(cartState.items, key = { "cart_${it.product.id}" }) { item ->
                        CartItemCard(
                            item = item,
                            onIncrement = { appContainer.cartManager.addProduct(item.product) },
                            onDecrement = { appContainer.cartManager.decrementProduct(item.product.id) },
                            onRemove = { appContainer.cartManager.removeProduct(item.product.id) }
                        )
                    }

                    if (cartState.emptyCylindersExpected > 0) {
                        item(key = "swap_notice") {
                            EmptySwapNoticeCard(emptyCylindersCount = cartState.emptyCylindersExpected)
                        }
                    }

                    // Mandatory Live Customer GPS Capture Card
                    item(key = "checkout_gps") {
                        CheckoutGpsLocationCard(
                            lat = state.currentLat,
                            lng = state.currentLng,
                            isLocating = state.isLocatingGps,
                            errorMessage = state.gpsError?.asString(),
                            enabled = !state.isSubmitting,
                            onCaptureGps = { viewModel.onEvent(CustomerCartEvent.RequestGpsCapture) }
                        )
                    }

                    item(key = "checkout_address") {
                        CheckoutAddressCard(
                            phone = state.phone,
                            phoneError = state.phoneError?.asString(),
                            address = state.address,
                            addressError = state.addressError?.asString(),
                            notes = state.notes,
                            enabled = !state.isSubmitting,
                            onPhoneChange = { viewModel.onEvent(CustomerCartEvent.PhoneChanged(it)) },
                            onAddressChange = { viewModel.onEvent(CustomerCartEvent.AddressChanged(it)) },
                            onNotesChange = { viewModel.onEvent(CustomerCartEvent.NotesChanged(it)) }
                        )
                    }

                    item(key = "checkout_payment") {
                        CheckoutPaymentCard(
                            selectedMethod = state.paymentMethod,
                            bkashTrxId = state.bkashTrxId,
                            bkashTrxError = state.bkashTrxError?.asString(),
                            bkashSender = state.bkashSender,
                            bkashSenderError = state.bkashSenderError?.asString(),
                            enabled = !state.isSubmitting,
                            onMethodSelected = { viewModel.onEvent(CustomerCartEvent.PaymentMethodSelected(it)) },
                            onBkashTrxChanged = { viewModel.onEvent(CustomerCartEvent.BkashTrxChanged(it)) },
                            onBkashSenderChanged = { viewModel.onEvent(CustomerCartEvent.BkashSenderChanged(it)) }
                        )
                    }

                    item(key = "cart_summary") {
                        CartSummaryCard(
                            subtotal = cartState.subtotal,
                            deliveryFee = cartState.deliveryFee,
                            total = cartState.total
                        )
                    }

                    item(key = "cart_error_and_cta") {
                        AnimatedVisibility(visible = state.generalError != null) {
                            state.generalError?.let { err ->
                                InlineErrorBannerCard(
                                    message = err.asString(),
                                    modifier = Modifier.padding(bottom = AppSpacing.sm)
                                )
                            }
                        }

                        AppButton(
                            text = if (isSignedInCustomer) {
                                stringResource(R.string.cart_place_order)
                            } else {
                                stringResource(R.string.cart_sign_in_to_order)
                            },
                            onClick = { viewModel.onEvent(CustomerCartEvent.PlaceOrder) },
                            isLoading = state.isSubmitting || state.isLocatingGps
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun captureDeviceGpsLocation(
    context: Context,
    onSuccess: (Double, Double) -> Unit,
    onFailure: (String) -> Unit
) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    val tokenSource = CancellationTokenSource()

    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
        .addOnSuccessListener { freshLoc ->
            if (freshLoc != null) {
                onSuccess(freshLoc.latitude, freshLoc.longitude)
            } else {
                client.lastLocation
                    .addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            onSuccess(lastLoc.latitude, lastLoc.longitude)
                        } else {
                            onFailure("Turn on GPS / Location Services on your phone and tap Capture again.")
                        }
                    }
                    .addOnFailureListener {
                        onFailure("Could not detect GPS location. Enable Location and try again.")
                    }
            }
        }
        .addOnFailureListener {
            client.lastLocation
                .addOnSuccessListener { lastLoc ->
                    if (lastLoc != null) {
                        onSuccess(lastLoc.latitude, lastLoc.longitude)
                    } else {
                        onFailure("Could not detect GPS location. Enable Location and try again.")
                    }
                }
                .addOnFailureListener {
                    onFailure("Could not detect GPS location. Enable Location and try again.")
                }
        }
}

private suspend fun reverseGeocodeHint(context: Context, lat: Double, lng: Double): Pair<String?, String?> =
    withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext Pair(null, null)
        runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(6_000L) {
                    suspendCancellableCoroutine { continuation ->
                        geocoder.getFromLocation(
                            lat,
                            lng,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<android.location.Address>) {
                                    if (continuation.isActive) {
                                        continuation.resume(addresses.firstOrNull())
                                    }
                                }

                                override fun onError(errorMessage: String?) {
                                    if (continuation.isActive) {
                                        continuation.resume(null)
                                    }
                                }
                            }
                        )
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
            }
            val area = addr?.subLocality?.takeIf { it.isNotBlank() }
                ?: addr?.locality?.takeIf { it.isNotBlank() }
                ?: addr?.subAdminArea?.takeIf { it.isNotBlank() }
            val line = addr?.getAddressLine(0)?.takeIf { it.isNotBlank() }
            Pair(area, line)
        }.getOrDefault(Pair(null, null))
    }
