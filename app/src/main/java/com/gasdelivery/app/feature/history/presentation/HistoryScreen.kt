package com.gasdelivery.app.feature.history.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.designsystem.components.EmptyState
import com.gasdelivery.app.core.designsystem.components.OrderCard
import com.gasdelivery.app.core.designsystem.components.OrderListSkeleton
import com.gasdelivery.app.core.designsystem.components.SectionHeader
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.order.presentation.components.itemSummaryText
import com.gasdelivery.app.feature.order.presentation.components.localizedLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    appContainer: AppContainer,
    onOrderClick: (String) -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel(
        factory = viewModelFactory { HistoryViewModel(appContainer.orderRepository) }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (state.currentPage == 0) {
            viewModel.onEvent(HistoryEvent.LoadInitial)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HistoryEffect.ShowMessage -> {
                    val msg = when (val m = effect.message) {
                        is UiText.Dynamic -> m.value
                        is UiText.Resource -> context.getString(m.resId, *m.args.toTypedArray())
                    }
                    onShowSnackbar(msg)
                }
            }
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            totalItems > 0 && lastVisible >= totalItems - 3
        }
    }

    LaunchedEffect(shouldLoadMore, state.hasMore, state.isLoadingMore) {
        if (shouldLoadMore && state.hasMore && !state.isLoadingMore && !state.isLoading) {
            viewModel.onEvent(HistoryEvent.LoadMore)
        }
    }

    val resolvedError = state.errorMessage?.let { msg ->
        when (msg) {
            is UiText.Dynamic -> msg.value
            is UiText.Resource -> stringResource(msg.resId, *msg.args.toTypedArray())
        }
    }

    StateContent(
        isLoading = state.isLoading,
        errorMessage = resolvedError,
        isEmpty = !state.isLoading && state.orders.isEmpty(),
        emptyMessage = stringResource(R.string.history_empty),
        onRetry = { viewModel.onEvent(HistoryEvent.LoadInitial) },
        modifier = modifier,
        loadingContent = {
            Column(modifier = Modifier.padding(AppSpacing.md)) {
                OrderListSkeleton(itemCount = 4)
            }
        }
    ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.onEvent(HistoryEvent.Refresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.orders.isEmpty()) {
                EmptyState(
                    icon = Icons.Rounded.History,
                    title = stringResource(R.string.history_title),
                    message = stringResource(R.string.history_empty),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = { viewModel.onEvent(HistoryEvent.Refresh) }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    state.dayGroups.forEach { group ->
                        item(key = "day_${group.dayKey}") {
                            val title = if (group.dayKey == "unknown") {
                                stringResource(R.string.history_title)
                            } else {
                                Formatters.formatDayDisplay(
                                    dayKey = group.dayKey,
                                    todayLabel = stringResource(R.string.history_day_today),
                                    yesterdayLabel = stringResource(R.string.history_day_yesterday)
                                )
                            }
                            SectionHeader(
                                title = title,
                                count = group.orders.size,
                                modifier = Modifier.padding(top = AppSpacing.xs)
                            )
                        }

                        items(
                            items = group.orders,
                            key = { "history_${it.code}" }
                        ) { order ->
                            val timestamp = order.timeline.deliveredAt
                                ?: order.timeline.cancelledAt
                                ?: order.timeline.createdAt
                            OrderCard(
                                code = order.code,
                                statusLabel = order.status.localizedLabel(order.statusLabel),
                                statusTone = order.status.toStatusTone(),
                                customerName = order.customer.name,
                                area = order.delivery.area,
                                address = order.delivery.address,
                                itemSummary = order.itemSummaryText(),
                                totalAmount = order.totals.total,
                                paymentLabel = order.paymentStatus.localizedLabel(order.paymentStatusLabel),
                                paymentTone = order.paymentStatus.toStatusTone(),
                                timeLabel = Formatters.formatIsoTime(timestamp),
                                onClick = { onOrderClick(order.code) }
                            )
                        }
                    }

                    if (state.isLoadingMore) {
                        item(key = "loading_more") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = AppSpacing.md),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = stringResource(R.string.history_loading_more),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = AppSpacing.xs)
                                )
                            }
                        }
                    } else if (state.loadMoreError != null) {
                        item(key = "load_more_error") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = AppSpacing.xs),
                                contentAlignment = Alignment.Center
                            ) {
                                TextButton(onClick = { viewModel.onEvent(HistoryEvent.LoadMore) }) {
                                    Text(
                                        text = "${stringResource(R.string.history_load_more_error)} ${stringResource(R.string.retry)}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
