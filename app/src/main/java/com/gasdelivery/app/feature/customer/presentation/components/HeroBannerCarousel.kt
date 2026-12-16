package com.gasdelivery.app.feature.customer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.DeepNavy
import com.gasdelivery.app.core.designsystem.theme.DeepNavyScrim
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.feature.customer.domain.model.HomeBanner
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class HeroBannerAction {
    ORDER_REFILL,
    VIEW_PACKAGES,
    VIEW_ACCESSORIES,
    TRACK_ORDERS,
    NONE;

    companion object {
        fun fromApi(value: String?): HeroBannerAction = when (value?.lowercase()) {
            "refill" -> ORDER_REFILL
            "package" -> VIEW_PACKAGES
            "accessories" -> VIEW_ACCESSORIES
            "orders" -> TRACK_ORDERS
            else -> NONE
        }
    }
}

private data class ResolvedBannerSlide(
    val id: Long,
    val tag: String?,
    val title: String,
    val subtitle: String?,
    val ctaLabel: String?,
    val imageUrl: String?,
    @param:DrawableRes val fallbackDrawable: Int,
    val action: HeroBannerAction
)

/**
 * Full-width edge-to-edge auto-sliding hero banner loaded from the Laravel backend
 * (with seamless local fallback), automatically advancing every 5 seconds.
 */
@Composable
fun HeroBannerCarousel(
    banners: List<HomeBanner>,
    onActionClick: (HeroBannerAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val fallbackTag1 = stringResource(R.string.banner_1_tag)
    val fallbackTitle1 = stringResource(R.string.banner_1_title)
    val fallbackSub1 = stringResource(R.string.banner_1_subtitle)
    val fallbackCta1 = stringResource(R.string.banner_1_cta)

    val fallbackTag2 = stringResource(R.string.banner_2_tag)
    val fallbackTitle2 = stringResource(R.string.banner_2_title)
    val fallbackSub2 = stringResource(R.string.banner_2_subtitle)
    val fallbackCta2 = stringResource(R.string.banner_2_cta)

    val fallbackTag3 = stringResource(R.string.banner_3_tag)
    val fallbackTitle3 = stringResource(R.string.banner_3_title)
    val fallbackSub3 = stringResource(R.string.banner_3_subtitle)
    val fallbackCta3 = stringResource(R.string.banner_3_cta)

    val slides = remember(banners) {
        if (banners.isNotEmpty()) {
            banners.mapIndexed { idx, banner ->
                val fallback = when (banner.actionType.lowercase()) {
                    "package" -> R.drawable.prod_omera_package
                    "accessories" -> R.drawable.prod_stove_double
                    else -> if (idx % 2 == 0) R.drawable.prod_bashundhara_refill else R.drawable.prod_omera_package
                }
                ResolvedBannerSlide(
                    id = banner.id,
                    tag = banner.tag,
                    title = banner.title,
                    subtitle = banner.subtitle,
                    ctaLabel = banner.ctaLabel,
                    imageUrl = banner.imageUrl.takeIf { it.isNotBlank() },
                    fallbackDrawable = fallback,
                    action = HeroBannerAction.fromApi(banner.actionType)
                )
            }
        } else {
            listOf(
                ResolvedBannerSlide(
                    id = -1L,
                    tag = fallbackTag1,
                    title = fallbackTitle1,
                    subtitle = fallbackSub1,
                    ctaLabel = fallbackCta1,
                    imageUrl = null,
                    fallbackDrawable = R.drawable.prod_bashundhara_refill,
                    action = HeroBannerAction.ORDER_REFILL
                ),
                ResolvedBannerSlide(
                    id = -2L,
                    tag = fallbackTag2,
                    title = fallbackTitle2,
                    subtitle = fallbackSub2,
                    ctaLabel = fallbackCta2,
                    imageUrl = null,
                    fallbackDrawable = R.drawable.prod_omera_package,
                    action = HeroBannerAction.VIEW_PACKAGES
                ),
                ResolvedBannerSlide(
                    id = -3L,
                    tag = fallbackTag3,
                    title = fallbackTitle3,
                    subtitle = fallbackSub3,
                    ctaLabel = fallbackCta3,
                    imageUrl = null,
                    fallbackDrawable = R.drawable.prod_stove_double,
                    action = HeroBannerAction.TRACK_ORDERS
                )
            )
        }
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val slideProgress = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Auto-slide smoothly every 5 seconds; only pauses while the user is actively dragging
    // (never keyed on isScrollInProgress, which would cancel animateScrollToPage mid-flight)
    LaunchedEffect(slides.size, isDragged) {
        if (slides.size <= 1 || isDragged) {
            slideProgress.snapTo(0f)
            return@LaunchedEffect
        }
        while (isActive) {
            slideProgress.snapTo(0f)
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = BANNER_AUTO_SLIDE_MS, easing = LinearEasing)
            )
            val nextPage = (pagerState.settledPage + 1) % slides.size
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(204.dp)
        ) { page ->
            val slide = slides[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(enabled = slide.action != HeroBannerAction.NONE) {
                        onActionClick(slide.action)
                    }
            ) {
                // Full-width edge-to-edge backend image via Coil with local fallback
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(slide.imageUrl ?: slide.fallbackDrawable)
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = slide.fallbackDrawable),
                    error = painterResource(id = slide.fallbackDrawable),
                    contentDescription = slide.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Rich midnight-navy cinematic scrim for crisp readability on any uploaded banner image
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to DeepNavyScrim.copy(alpha = 0.86f),
                                    0.58f to DeepNavyScrim.copy(alpha = 0.50f),
                                    1.0f to DeepNavyScrim.copy(alpha = 0.14f)
                                )
                            )
                        )
                )

                val resolvedCtaLabel = slide.ctaLabel?.takeIf { it.isNotBlank() } ?: when (slide.action) {
                    HeroBannerAction.ORDER_REFILL -> "অর্ডার করুন"
                    HeroBannerAction.VIEW_PACKAGES -> "প্যাকেজ দেখুন"
                    HeroBannerAction.VIEW_ACCESSORIES -> "এক্সেসরিজ দেখুন"
                    HeroBannerAction.TRACK_ORDERS -> "ট্র্যাক করুন"
                    HeroBannerAction.NONE -> null
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(
                            start = AppSpacing.md,
                            end = AppSpacing.md,
                            top = AppSpacing.sm,
                            bottom = 24.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!slide.tag.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(AppRadius.pill)
                        ) {
                            Text(
                                text = slide.tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(0.84f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (!slide.subtitle.isNullOrBlank()) {
                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        if (!resolvedCtaLabel.isNullOrBlank() && slide.action != HeroBannerAction.NONE) {
                            Surface(
                                onClick = { onActionClick(slide.action) },
                                color = FlameOrange,
                                shape = RoundedCornerShape(AppRadius.pill),
                                shadowElevation = 0.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = resolvedCtaLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Smooth expanding pill indicators with live 5s progress fill at bottom center
        if (slides.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { index ->
                    val selected = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 28.dp else 7.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "hero_dot_w"
                    )
                    val dotTrackColor by animateColorAsState(
                        targetValue = if (selected) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.45f),
                        label = "hero_dot_c"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotTrackColor)
                            .clickable {
                                coroutineScope.launch {
                                    slideProgress.snapTo(0f)
                                    pagerState.animateScrollToPage(
                                        page = index,
                                        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
                                    )
                                }
                            }
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(slideProgress.value.coerceIn(0.15f, 1f))
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(FlameAmber, Color.White)))
                            )
                        }
                    }
                    if (index < slides.lastIndex) {
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
            }
        }
    }
}

private const val BANNER_AUTO_SLIDE_MS = 5000
