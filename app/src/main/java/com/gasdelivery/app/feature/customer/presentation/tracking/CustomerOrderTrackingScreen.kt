package com.gasdelivery.app.feature.customer.presentation.tracking

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.customer.presentation.components.LiveRiderMapCard
import com.gasdelivery.app.feature.customer.presentation.components.OrderProgressCard
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.presentation.components.OrderItemsCard
import com.gasdelivery.app.feature.order.presentation.components.OrderPaymentInfoCard

@Composable
fun CustomerOrderTrackingScreen(
    orderCode: String,
    appContainer: AppContainer,
    onNavigateBack: () -> Unit,
    viewModel: CustomerOrderTrackingViewModel = viewModel(
        key = "customer_track_$orderCode",
        factory = viewModelFactory {
            CustomerOrderTrackingViewModel(
                orderCode = orderCode,
                customerRepository = appContainer.customerRepository
            )
        }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CustomerOrderTrackingEffect.ShowMessage -> {
                    appContainer.toastManager.info(effect.message.asString(context))
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(stringResource(R.string.customer_tracking_cancel_btn)) },
            text = { Text(stringResource(R.string.customer_tracking_cancel_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        viewModel.onEvent(CustomerOrderTrackingEvent.CancelOrder)
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = orderCode,
                onNavigateBack = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        StateContent(
            isLoading = state.isLoading,
            errorMessage = if (state.order == null) state.error?.asString() else null,
            onRetry = { viewModel.onEvent(CustomerOrderTrackingEvent.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val order = state.order ?: return@StateContent
            val tracking = state.tracking

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "progress") {
                    OrderProgressCard(
                        status = tracking?.status ?: order.status,
                        riderName = tracking?.rider?.name ?: order.rider?.name,
                        timeline = order.timeline
                    )
                }

                if (tracking != null && (tracking.trackingActive || tracking.destination.lat != null)) {
                    item(key = "live_map") {
                        LiveRiderMapCard(
                            tracking = tracking,
                            onCallRider = { phone ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                }
                            }
                        )
                    }
                }

                item(key = "items") {
                    OrderItemsCard(order = order)
                }

                order.payment?.let { payment ->
                    item(key = "payment_info") {
                        OrderPaymentInfoCard(payment = payment)
                    }
                }

                if (order.status == OrderStatus.PENDING) {
                    item(key = "cancel_btn") {
                        AppButton(
                            text = stringResource(R.string.customer_tracking_cancel_btn),
                            onClick = { showCancelDialog = true },
                            isLoading = state.isCancelling,
                            variant = AppButtonVariant.Outlined
                        )
                    }
                }
            }
        }
    }
}
