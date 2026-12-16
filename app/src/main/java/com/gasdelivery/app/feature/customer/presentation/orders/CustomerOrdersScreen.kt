package com.gasdelivery.app.feature.customer.presentation.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppSegmentedControl
import com.gasdelivery.app.core.designsystem.components.AppLoadingState
import com.gasdelivery.app.core.designsystem.components.EmptyState
import com.gasdelivery.app.core.designsystem.components.ErrorState
import com.gasdelivery.app.core.designsystem.components.ShimmerBox
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.core.storage.SessionState
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.auth.presentation.LoginScreen
import com.gasdelivery.app.feature.customer.presentation.components.CustomerOrderCard
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerOrdersScreen(
    appContainer: AppContainer,
    onRegisterClick: () -> Unit,
    onLoginSuccess: (AppUserRole) -> Unit,
    onOpenTracking: (String) -> Unit,
    onBrowseShop: () -> Unit,
    viewModel: CustomerOrdersViewModel = viewModel(
        factory = viewModelFactory {
            CustomerOrdersViewModel(
                customerRepository = appContainer.customerRepository,
                sessionManager = appContainer.sessionManager
            )
        }
    )
) {
    val sessionState by appContainer.sessionManager.sessionState.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sessionState) {
        if (sessionState == SessionState.CustomerAuthenticated) {
            viewModel.onEvent(CustomerOrdersEvent.OnScreenVisible)
        }
    }

    if (sessionState != SessionState.CustomerAuthenticated) {
        LoginScreen(
            appContainer = appContainer,
            onNavigateBack = null,
            onNavigateToRegister = onRegisterClick,
            onLoginSuccess = onLoginSuccess
        )
        return
    }

    val tabs = listOf(CustomerOrdersTab.ACTIVE, CustomerOrdersTab.PAST)
    val pagerState = rememberPagerState(
        initialPage = tabs.indexOf(state.selectedTab).coerceAtLeast(0),
        pageCount = { tabs.size }
    )
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        val currentTab = tabs[pagerState.currentPage]
        if (currentTab != state.selectedTab) {
            viewModel.onEvent(CustomerOrdersEvent.SelectTab(currentTab))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppSegmentedControl(
            options = tabs,
            selected = tabs[pagerState.currentPage],
            onSelect = { tab ->
                viewModel.onEvent(CustomerOrdersEvent.SelectTab(tab))
                val idx = tabs.indexOf(tab).coerceAtLeast(0)
                scope.launch { pagerState.animateScrollToPage(idx) }
            },
            labelProvider = { tab ->
                when (tab) {
                    CustomerOrdersTab.ACTIVE -> stringResource(R.string.customer_orders_active)
                    CustomerOrdersTab.PAST -> stringResource(R.string.customer_orders_past)
                }
            },
            height = 38.dp,
            pagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
            modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm)
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { pageIndex ->
            val pageTab = tabs[pageIndex]
            val pageOrders = state.orders.filter { order ->
                val isTerminal = order.status == OrderStatus.DELIVERED || order.status == OrderStatus.CANCELLED
                if (pageTab == CustomerOrdersTab.ACTIVE) !isTerminal else isTerminal
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.onEvent(CustomerOrdersEvent.Refresh) },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    state.isLoading -> {
                        AppLoadingState(
                            message = "Loading your orders…",
                            subtitle = "Checking live delivery status"
                        )
                    }

                    state.error != null && state.orders.isEmpty() -> {
                        ErrorState(
                            message = state.error?.asString() ?: stringResource(R.string.error_generic),
                            actionLabel = stringResource(R.string.retry),
                            onRetry = { viewModel.onEvent(CustomerOrdersEvent.Retry) }
                        )
                    }

                    pageOrders.isEmpty() -> {
                        EmptyState(
                            title = stringResource(R.string.empty_title),
                            message = stringResource(R.string.customer_orders_empty),
                            actionLabel = stringResource(R.string.cart_browse_cta),
                            onAction = onBrowseShop
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(AppSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                        ) {
                            items(pageOrders, key = { it.code }) { order ->
                                CustomerOrderCard(
                                    order = order,
                                    onClick = { onOpenTracking(order.code) },
                                    onTrackClick = { onOpenTracking(order.code) },
                                    onReorderClick = onBrowseShop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
