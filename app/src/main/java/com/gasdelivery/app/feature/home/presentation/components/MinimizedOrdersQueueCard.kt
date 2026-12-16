package com.gasdelivery.app.feature.home.presentation.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.RejectRedBorderDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedBorderLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedContainerDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedContainerLight
import com.gasdelivery.app.core.designsystem.theme.RejectRedContentDark
import com.gasdelivery.app.core.designsystem.theme.RejectRedContentLight
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.feature.order.presentation.components.itemSummaryText

/**
 * Single minimized/waiting incoming order card wrapping [AppCard] so the rider
 * can handle deliveries one order at a time and Accept, Reject, or Re-open popup
 * whenever ready.
 */
@Composable
fun MinimizedOrderQueueItemCard(
    order: Order,
    queuePosition: Int,
    hasActiveInProgressOrder: Boolean,
    activeOrderCode: String?,
    isBusy: Boolean,
    onReopenPopup: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onReopenPopup,
        modifier = modifier,
        borderColor = FlameOrange.copy(alpha = 0.35f),
        elevationDp = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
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
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$queuePosition",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = order.code,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "মিনিমাইজড • অপেক্ষমাণ (Waiting)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                MoneyText(
                    amount = order.totals.total,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${order.customer.name} • ${order.delivery.area.ifBlank { order.delivery.address }}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = order.itemSummaryText(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (hasActiveInProgressOrder && activeOrderCode != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(AppRadius.sm)
                ) {
                    Text(
                        text = "এই অর্ডার নিতে আগে চলমান অর্ডার $activeOrderCode শেষ করুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val acceptBg = if (isDarkSurface) AcceptGreenContainerDark else AcceptGreenContainerLight
            val acceptFg = if (isDarkSurface) AcceptGreenContentDark else AcceptGreenContentLight
            val acceptBorder = if (isDarkSurface) AcceptGreenBorderDark.copy(alpha = 0.5f) else AcceptGreenBorderLight
            val rejectBg = if (isDarkSurface) RejectRedContainerDark else RejectRedContainerLight
            val rejectFg = if (isDarkSurface) RejectRedContentDark else RejectRedContentLight
            val rejectBorder = if (isDarkSurface) RejectRedBorderDark.copy(alpha = 0.5f) else RejectRedBorderLight

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onAccept,
                    enabled = !hasActiveInProgressOrder && !isBusy,
                    shape = RoundedCornerShape(AppRadius.sm),
                    border = BorderStroke(1.dp, acceptBorder),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = acceptBg,
                        contentColor = acceptFg,
                        disabledContainerColor = acceptBg.copy(alpha = 0.45f),
                        disabledContentColor = acceptFg.copy(alpha = 0.45f)
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "গ্রহণ (Accept)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onReject,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(AppRadius.sm),
                    border = BorderStroke(1.dp, rejectBorder),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = rejectBg,
                        contentColor = rejectFg,
                        disabledContainerColor = rejectBg.copy(alpha = 0.45f),
                        disabledContentColor = rejectFg.copy(alpha = 0.45f)
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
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

                OutlinedButton(
                    onClick = onReopenPopup,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(AppRadius.sm),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Open popup",
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
