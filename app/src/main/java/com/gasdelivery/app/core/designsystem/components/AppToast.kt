package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ToastType {
    SUCCESS,
    ERROR,
    INFO
}

data class AppToastMessage(
    val id: Long = System.nanoTime(),
    val message: String,
    val type: ToastType = ToastType.INFO,
    val durationMs: Long = 2600L
)

data class AppNotificationItem(
    val id: Long = System.nanoTime(),
    val title: String,
    val message: String,
    val type: ToastType = ToastType.INFO,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

/**
 * App-wide reactive Toast + Header Notification Inbox controller registered in AppContainer.
 * Every toast is automatically logged into the header notification bell feed with unread badge count.
 */
class ToastManager {
    private val _currentToast = MutableStateFlow<AppToastMessage?>(null)
    val currentToast: StateFlow<AppToastMessage?> = _currentToast.asStateFlow()

    private val _notifications = MutableStateFlow(
        listOf(
            AppNotificationItem(
                title = "Welcome to GasDelivery",
                message = "Order 12 kg refills from 7 LPG brands with live GPS rider tracking.",
                type = ToastType.INFO,
                isRead = false
            )
        )
    )
    val notifications: StateFlow<List<AppNotificationItem>> = _notifications.asStateFlow()

    fun show(
        message: String,
        type: ToastType = ToastType.INFO,
        durationMs: Long = 2600L,
        title: String? = null
    ) {
        if (message.isBlank()) return
        val id = System.nanoTime()
        _currentToast.value = AppToastMessage(
            id = id,
            message = message,
            type = type,
            durationMs = durationMs
        )
        val resolvedTitle = title ?: when (type) {
            ToastType.SUCCESS -> "Update"
            ToastType.ERROR -> "Alert"
            ToastType.INFO -> "Notification"
        }
        _notifications.update { current ->
            val item = AppNotificationItem(
                id = id,
                title = resolvedTitle,
                message = message,
                type = type,
                isRead = false
            )
            (listOf(item) + current).take(30)
        }
    }

    fun success(message: String, title: String? = null) = show(message, ToastType.SUCCESS, title = title)
    fun error(message: String, title: String? = null) = show(message, ToastType.ERROR, durationMs = 3400L, title = title)
    fun info(message: String, title: String? = null) = show(message, ToastType.INFO, title = title)

    fun dismiss() {
        _currentToast.value = null
    }

    fun markAllRead() {
        _notifications.update { list -> list.map { it.copy(isRead = true) } }
    }

    fun clearHistory() {
        _notifications.value = emptyList()
    }
}

/**
 * Floating top animated Toast notification host mounted once at the root of AppNavHost.
 */
@Composable
fun AppToastHost(
    toastManager: ToastManager,
    modifier: Modifier = Modifier
) {
    val toast by toastManager.currentToast.collectAsStateWithLifecycle()

    LaunchedEffect(toast?.id) {
        val active = toast ?: return@LaunchedEffect
        delay(active.durationMs)
        if (toastManager.currentToast.value?.id == active.id) {
            toastManager.dismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = toast != null,
            enter = slideInVertically(
                initialOffsetY = { -it - 40 },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it - 40 }) + fadeOut()
        ) {
            toast?.let { active ->
                val accent = toastAccentColor(active.type)
                val icon = toastIcon(active.type)

                Surface(
                    onClick = { toastManager.dismiss() },
                    shape = RoundedCornerShape(AppRadius.lg),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    shadowElevation = 3.dp,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = active.message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .size(17.dp)
                                .clickable { toastManager.dismiss() }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Header Notifications inbox bottom sheet opened by tapping the header bell button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    notifications: List<AppNotificationItem>,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    LaunchedEffect(Unit) {
        onMarkAllRead()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md)
                .padding(bottom = AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Clear all")
                    }
                }
            }

            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppSpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "You're all caught up",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Order updates, rider acceptance & delivery confirmations will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        NotificationItemCard(item = item)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

/**
 * Single notification item card wrapping [AppCard].
 */
@Composable
private fun NotificationItemCard(
    item: AppNotificationItem,
    modifier: Modifier = Modifier
) {
    val accent = toastAccentColor(item.type)
    val icon = toastIcon(item.type)
    val timeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date(item.createdAtMillis))

    AppCard(
        modifier = modifier,
        elevationDp = 0.dp,
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        contentPadding = PaddingValues(12.dp),
        containerColor = if (!item.isRead) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = item.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun toastAccentColor(type: ToastType) = when (type) {
    ToastType.SUCCESS -> SuccessGreen
    ToastType.ERROR -> MaterialTheme.colorScheme.error
    ToastType.INFO -> MaterialTheme.colorScheme.primary
}

private fun toastIcon(type: ToastType) = when (type) {
    ToastType.SUCCESS -> Icons.Rounded.CheckCircle
    ToastType.ERROR -> Icons.Rounded.ErrorOutline
    ToastType.INFO -> Icons.Rounded.Info
}
