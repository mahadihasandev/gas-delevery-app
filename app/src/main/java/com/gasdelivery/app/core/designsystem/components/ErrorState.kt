package com.gasdelivery.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing

enum class ErrorStateKind {
    NO_INTERNET,
    LOW_NETWORK,
    SERVER_ERROR,
    GENERIC
}

/**
 * Reusable Error State component wrapping [AppCard] used everywhere across the app.
 * Automatically classifies No Internet, Low/Slow Network, and Server Errors into
 * distinct icons, badges, titles, and recovery actions.
 */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    kind: ErrorStateKind? = null,
    actionLabel: String? = stringResource(R.string.retry),
    onRetry: (() -> Unit)? = null
) {
    val resolvedKind = kind ?: inferErrorKind(message)
    val style = errorVisualStyle(resolvedKind)

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(AppSpacing.md),
        contentAlignment = Alignment.Center
    ) {
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = style.accentColor.copy(alpha = 0.28f),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Soft concentric icon halo
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(style.accentColor.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(style.accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = style.icon,
                            contentDescription = null,
                            tint = style.accentColor,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = style.accentColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(AppRadius.pill)
                ) {
                    Text(
                        text = style.badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = style.accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title ?: style.defaultTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = message.ifBlank { style.defaultMessage },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (actionLabel != null && onRetry != null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    AppButton(
                        text = actionLabel,
                        onClick = onRetry,
                        leadingIcon = Icons.Rounded.Refresh,
                        variant = AppButtonVariant.Primary,
                        fillWidth = false
                    )
                }
            }
        }
    }
}

/**
 * Compact inline error card wrapping [AppCard] for form submissions (Login, Register, Cart Checkout).
 */
@Composable
fun InlineErrorBannerCard(
    message: String,
    modifier: Modifier = Modifier,
    kind: ErrorStateKind? = null
) {
    val resolvedKind = kind ?: inferErrorKind(message)
    val style = errorVisualStyle(resolvedKind)

    AppCard(
        modifier = modifier,
        containerColor = style.accentColor.copy(alpha = 0.10f),
        borderColor = style.accentColor.copy(alpha = 0.35f),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.accentColor,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = style.defaultTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = style.accentColor
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private data class ErrorVisualStyle(
    val icon: ImageVector,
    val badge: String,
    val defaultTitle: String,
    val defaultMessage: String,
    val accentColor: Color
)

@Composable
private fun errorVisualStyle(kind: ErrorStateKind): ErrorVisualStyle = when (kind) {
    ErrorStateKind.NO_INTERNET -> ErrorVisualStyle(
        icon = Icons.Rounded.WifiOff,
        badge = "NO INTERNET",
        defaultTitle = "No Internet Connection",
        defaultMessage = "Please check your Wi-Fi or mobile data and try again.",
        accentColor = Color(0xFFD97706)
    )
    ErrorStateKind.LOW_NETWORK -> ErrorVisualStyle(
        icon = Icons.Rounded.NetworkCheck,
        badge = "LOW NETWORK",
        defaultTitle = "Low or Slow Network",
        defaultMessage = "Your connection is too slow right now. Move to a stronger signal and retry.",
        accentColor = Color(0xFFE65100)
    )
    ErrorStateKind.SERVER_ERROR -> ErrorVisualStyle(
        icon = Icons.Rounded.CloudOff,
        badge = "SERVER ERROR",
        defaultTitle = "Server Error",
        defaultMessage = "Our server is temporarily unavailable. Please try again in a moment.",
        accentColor = MaterialTheme.colorScheme.error
    )
    ErrorStateKind.GENERIC -> ErrorVisualStyle(
        icon = Icons.Rounded.ErrorOutline,
        badge = "ERROR",
        defaultTitle = stringResource(R.string.unable_to_load),
        defaultMessage = stringResource(R.string.error_generic),
        accentColor = MaterialTheme.colorScheme.error
    )
}

fun inferErrorKind(message: String): ErrorStateKind {
    val lower = message.lowercase()
    return when {
        lower.contains("no internet") || lower.contains("offline") || lower.contains("wi-fi") ->
            ErrorStateKind.NO_INTERNET
        lower.contains("low") || lower.contains("slow") || lower.contains("timed out") || lower.contains("timeout") ->
            ErrorStateKind.LOW_NETWORK
        lower.contains("server") || lower.contains("http 5") || lower.contains("(5") || lower.contains("unavailable") ->
            ErrorStateKind.SERVER_ERROR
        else -> ErrorStateKind.GENERIC
    }
}
