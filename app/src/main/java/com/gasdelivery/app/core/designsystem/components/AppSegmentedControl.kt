package com.gasdelivery.app.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Tactile, clearly-changeable sliding segmented tab bar:
 * - Distinct recessed track with subtle dividers between unselected tabs so users immediately
 *   recognize every slot is switchable.
 * - Elevated orange sliding pill indicator that smoothly glides on tap, follows horizontal
 *   finger drag directly on the bar, and optionally syncs live with a HorizontalPager.
 */
@Composable
fun <T> AppSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelProvider: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    subtitleProvider: (@Composable (T) -> String?)? = null,
    iconProvider: ((T) -> ImageVector?)? = null,
    height: Dp = if (subtitleProvider != null) 44.dp else 40.dp,
    pagerPosition: Float? = null
) {
    if (options.isEmpty()) return

    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    val count = options.size
    val trackShape = RoundedCornerShape(AppRadius.md)
    val thumbShape = RoundedCornerShape(AppRadius.sm)

    var isDragging by remember { mutableStateOf(false) }
    var dragPosition by remember(selectedIndex) { mutableFloatStateOf(selectedIndex.toFloat()) }

    val targetPos = when {
        isDragging -> dragPosition
        pagerPosition != null -> pagerPosition.coerceIn(0f, (count - 1).coerceAtLeast(0).toFloat())
        else -> selectedIndex.toFloat()
    }

    val animatedPosition by animateFloatAsState(
        targetValue = targetPos,
        animationSpec = if (isDragging || pagerPosition != null) {
            spring(stiffness = Spring.StiffnessHigh, dampingRatio = Spring.DampingRatioNoBouncy)
        } else {
            spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy)
        },
        label = "sliding_tab_pos"
    )

    val displayPosition = if (isDragging || pagerPosition != null) targetPos else animatedPosition
    val highlightedIndex = displayPosition.roundToInt().coerceIn(0, count - 1)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f),
                shape = trackShape
            )
            .padding(3.dp)
            .pointerInput(options, enabled, selectedIndex) {
                if (!enabled || count <= 1) return@pointerInput
                val segmentWidthPx = size.width.toFloat() / count
                if (segmentWidthPx <= 0f) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragPosition = ((offset.x / segmentWidthPx) - 0.5f)
                            .coerceIn(0f, (count - 1).toFloat())
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragPosition = (dragPosition + dragAmount / segmentWidthPx)
                            .coerceIn(0f, (count - 1).toFloat())
                    },
                    onDragEnd = {
                        val snapped = dragPosition.roundToInt().coerceIn(0, count - 1)
                        isDragging = false
                        if (snapped != selectedIndex) {
                            onSelect(options[snapped])
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                    }
                )
            }
    ) {
        val totalWidthPx = constraints.maxWidth.toFloat()
        val segmentWidthDp = maxWidth / count
        val segmentWidthPx = totalWidthPx / count

        // Subtle vertical dividers between unselected segments so tabs look clearly switchable
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until count) {
                Spacer(modifier = Modifier.weight(1f))
                if (i < count - 1) {
                    val hideDivider = abs(displayPosition - i) < 0.65f || abs(displayPosition - (i + 1)) < 0.65f
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(16.dp)
                            .background(
                                if (hideDivider) Color.Transparent
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            )
                    )
                }
            }
        }

        // Elevated sliding active thumb
        Surface(
            shape = thumbShape,
            color = MaterialTheme.colorScheme.primary,
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.22f)),
            shadowElevation = 2.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .width(segmentWidthDp)
                .fillMaxHeight()
                .offset { IntOffset((displayPosition * segmentWidthPx).roundToInt(), 0) }
        ) {}

        // Interactive tab labels on top of the sliding thumb
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, option ->
                val isActive = index == highlightedIndex
                val contentColor by animateColorAsState(
                    targetValue = if (isActive) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    },
                    animationSpec = tween(durationMillis = 150),
                    label = "segment_text_$index"
                )
                val subColor by animateColorAsState(
                    targetValue = if (isActive) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(durationMillis = 150),
                    label = "segment_sub_$index"
                )
                val icon = iconProvider?.invoke(option)
                val subtitle = subtitleProvider?.invoke(option)
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(thumbShape)
                        .clickable(
                            enabled = enabled,
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(option) }
                        )
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!subtitle.isNullOrBlank()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (icon != null) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = contentColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = labelProvider(option),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = subColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (icon != null) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = labelProvider(option),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                color = contentColor,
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
