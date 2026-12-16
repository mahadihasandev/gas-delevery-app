package com.gasdelivery.app.feature.order.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PropaneTank
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.MoneyText
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenBorderDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenBorderLight
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContainerDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContainerLight
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContentDark
import com.gasdelivery.app.core.designsystem.theme.AcceptGreenContentLight
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.DeepNavy
import com.gasdelivery.app.core.designsystem.theme.DeepNavyMid
import com.gasdelivery.app.core.designsystem.theme.ErrorRed
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContainerLight
import com.gasdelivery.app.core.designsystem.theme.PendingAmberContentLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedBorderDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedBorderLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedContainerDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedContainerLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedContentDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedContentLight
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod

/**
 * High-attention popup shown to the delivery rider when a new order is assigned.
 * Offers Accept, Reject, and Minimize (which moves the order into the waiting queue
 * so the rider can complete one delivery at a time).
 */
@Composable
fun IncomingOrderPopupDialog(
    order: Order,
    queuedCount: Int,
    activeInProgressOrder: Order?,
    isSubmitting: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMinimize: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "incoming_order_pulse")
    val bellScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bell_scale"
    )

    val canAcceptNow = activeInProgressOrder == null && !isSubmitting

    Dialog(
        onDismissRequest = {
            if (!isSubmitting) onMinimize()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            AppCard(
                elevationDp = 2.dp,
                contentPadding = PaddingValues(0.dp),
                borderColor = FlameOrange.copy(alpha = 0.45f)
            ) {
                // Top Midnight-Navy Alert Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(DeepNavy, DeepNavyMid)))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(FlameOrange.copy(alpha = 0.34f), Color.Transparent),
                                center = Offset(size.width * 0.9f, size.height * 0.15f),
                                radius = size.height * 1.3f
                            ),
                            radius = size.height * 1.3f,
                            center = Offset(size.width * 0.9f, size.height * 0.15f)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.md, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .scale(bellScale)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(FlameOrange, FlameAmber))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "নতুন অর্ডার এসেছে (NEW ORDER)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFFFD8A8)
                                    )
                                    Text(
                                        text = order.code,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }

                            if (queuedCount > 1) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(AppRadius.pill)
                                ) {
                                    Text(
                                        text = "+${queuedCount - 1} waiting",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MoneyText(
                                amount = order.totals.total,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Surface(
                                color = FlameOrange.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(AppRadius.pill),
                                border = BorderStroke(0.8.dp, FlameAmber.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = when (order.paymentMethod) {
                                        PaymentMethod.BKASH -> "বিকাশ (bKash)"
                                        PaymentMethod.CASH, null -> "ক্যাশ অন ডেলিভারি (Cash)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Body Details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Customer info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.customer.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = order.customer.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Delivery address
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            if (order.delivery.area.isNotBlank()) {
                                Text(
                                    text = order.delivery.area,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = order.delivery.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Items & empty cylinder swap summary
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(AppRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PropaneTank,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = order.itemSummaryText(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (order.emptyCylindersExpected > 0) {
                                    Text(
                                        text = "খালি সিলিন্ডার ফেরত: ${order.emptyCylindersExpected} টি",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // One-order-at-a-time guidance when rider already has an active delivery
                    if (activeInProgressOrder != null) {
                        Surface(
                            color = PendingAmberContainerLight,
                            shape = RoundedCornerShape(AppRadius.md),
                            border = BorderStroke(1.dp, PendingAmberContentLight.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = PendingAmberContentLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "বর্তমানে ${activeInProgressOrder.code} ডেলিভারি চলছে। একসাথে একটি অর্ডার করতে 'মিনিমাইজ' চাপুন।",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = PendingAmberContentLight
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                    val acceptBg = if (isDarkSurface) AcceptGreenContainerDark else AcceptGreenContainerLight
                    val acceptFg = if (isDarkSurface) AcceptGreenContentDark else AcceptGreenContentLight
                    val acceptBorder = if (isDarkSurface) AcceptGreenBorderDark.copy(alpha = 0.5f) else AcceptGreenBorderLight
                    val rejectBg = if (isDarkSurface) RejectRedContainerDark else RejectRedContainerLight
                    val rejectFg = if (isDarkSurface) RejectRedContentDark else RejectRedContentLight
                    val rejectBorder = if (isDarkSurface) RejectRedBorderDark.copy(alpha = 0.5f) else RejectRedBorderLight

                    // Primary Accept Button (Light Green)
                    Button(
                        onClick = onAccept,
                        enabled = canAcceptNow,
                        shape = RoundedCornerShape(AppRadius.md),
                        border = BorderStroke(1.dp, acceptBorder),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = acceptBg,
                            contentColor = acceptFg,
                            disabledContainerColor = acceptBg.copy(alpha = 0.45f),
                            disabledContentColor = acceptFg.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = acceptFg
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Processing…", fontWeight = FontWeight.Bold, maxLines = 1)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeInProgressOrder != null) {
                                    "আগে ${activeInProgressOrder.code} শেষ করুন"
                                } else {
                                    "গ্রহণ করুন (Accept)"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Secondary Row: Reject (Light Red) + Minimize
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onReject,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(AppRadius.md),
                            border = BorderStroke(1.dp, rejectBorder),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = rejectBg,
                                contentColor = rejectFg,
                                disabledContainerColor = rejectBg.copy(alpha = 0.45f),
                                disabledContentColor = rejectFg.copy(alpha = 0.45f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "বাতিল (Reject)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = onMinimize,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(AppRadius.md),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "মিনিমাইজ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
