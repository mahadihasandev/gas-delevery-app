package com.gasdelivery.app.feature.customer.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.feature.customer.domain.model.GasBrand
import kotlinx.coroutines.launch

/**
 * Tactile, unmistakably-scrollable horizontal Brand Tab Slider directly below the
 * Order Refill promo banner:
 * - Elevated pill tabs with animated active state
 * - Left/right edge gradient fades + tappable scroll arrow buttons (`‹` / `›`)
 * - Animated "Swipe →" affordance cue when more brands lie off-screen
 * - Live sliding capsule progress bar track underneath showing exact scroll position
 */
@Composable
fun BrandFilterSlider(
    brands: List<GasBrand>,
    totalProductsCount: Int,
    selectedBrandId: Long?,
    isAllSelected: Boolean,
    onSelectAll: () -> Unit,
    onSelectBrand: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val bgColor = MaterialTheme.colorScheme.background

    val canScrollBackward by remember { derivedStateOf { listState.canScrollBackward } }
    val canScrollForward by remember { derivedStateOf { listState.canScrollForward } }
    val scrollFraction by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val totalItems = info.totalItemsCount
            val visibleItems = info.visibleItemsInfo.size
            val maxFirstIndex = (totalItems - visibleItems).coerceAtLeast(1)
            if (totalItems <= visibleItems) {
                0f
            } else {
                val raw = listState.firstVisibleItemIndex.toFloat() / maxFirstIndex.toFloat()
                raw.coerceIn(0f, 1f)
            }
        }
    }

    val nudgeTransition = rememberInfiniteTransition(label = "slider_nudge")
    val arrowNudgeX by nudgeTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_nudge_x"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Header row with clear "Slide" affordance cue
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(AppRadius.pill))
                        .background(Brush.verticalGradient(listOf(FlameOrange, FlameAmber)))
                )
                Text(
                    text = "গ্যাস ব্র্যান্ড (Gas Brands)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            AnimatedVisibility(
                visible = canScrollForward || canScrollBackward,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (canScrollForward) "স্লাইড করুন (Slide)" else "পেছনে স্লাইড",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (canScrollForward) Icons.Rounded.ChevronRight else Icons.Rounded.ChevronLeft,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(16.dp)
                            .offset(x = if (canScrollForward) arrowNudgeX.dp else (-arrowNudgeX).dp)
                    )
                }
            }
        }

        // Scrollable pill strip with edge fade gradients + tappable scroll arrows
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(
                    start = AppSpacing.md,
                    end = 42.dp,
                    top = 2.dp,
                    bottom = 2.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "brand_all") {
                    BrandSliderPill(
                        label = "সব ($totalProductsCount)",
                        selected = isAllSelected,
                        showFlameDot = isAllSelected,
                        onClick = onSelectAll
                    )
                }
                items(brands, key = { "brand_${it.id}" }) { brand ->
                    val selected = selectedBrandId == brand.id
                    BrandSliderPill(
                        label = brand.name.substringBefore(" ("),
                        selected = selected,
                        showFlameDot = selected,
                        onClick = { onSelectBrand(brand.id) }
                    )
                }
            }

            // Left fade + previous chevron arrow when scrolled right
            androidx.compose.animation.AnimatedVisibility(
                visible = canScrollBackward,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .height(42.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(bgColor, bgColor.copy(alpha = 0.78f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Surface(
                        onClick = {
                            scope.launch {
                                val prev = (listState.firstVisibleItemIndex - 2).coerceAtLeast(0)
                                listState.animateScrollToItem(prev)
                            }
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 0.5.dp,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Slide left",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Right fade + next chevron arrow when more brands are off-screen
            androidx.compose.animation.AnimatedVisibility(
                visible = canScrollForward,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(42.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, bgColor.copy(alpha = 0.82f), bgColor)
                            )
                        ),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Surface(
                        onClick = {
                            scope.launch {
                                val next = (listState.firstVisibleItemIndex + 2)
                                    .coerceAtMost(brands.size)
                                listState.animateScrollToItem(next)
                            }
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 0.5.dp,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Slide right",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Live horizontal scroll track + gliding indicator thumb
        if (canScrollForward || canScrollBackward) {
            val trackWidth = 64.dp
            val thumbWidth = 24.dp
            val maxOffset = trackWidth - thumbWidth
            val thumbOffset by animateDpAsState(
                targetValue = maxOffset * scrollFraction,
                animationSpec = tween(durationMillis = 120),
                label = "slider_thumb_offset"
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(trackWidth)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = thumbOffset)
                            .width(thumbWidth)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandSliderPill(
    label: String,
    selected: Boolean,
    showFlameDot: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(180),
        label = "brand_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(180),
        label = "brand_pill_fg"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(AppRadius.pill),
        color = containerColor,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showFlameDot) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
