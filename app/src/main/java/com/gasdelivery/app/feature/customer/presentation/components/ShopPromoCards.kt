package com.gasdelivery.app.feature.customer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gasdelivery.app.R
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.DeepNavy
import com.gasdelivery.app.core.designsystem.theme.DeepNavyMid
import com.gasdelivery.app.core.designsystem.theme.DeepNavyScrim
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.core.designsystem.theme.TealAccent
import com.gasdelivery.app.core.designsystem.theme.TealLight
import com.gasdelivery.app.feature.customer.presentation.shop.ShopCategoryFilter

/**
 * 4-tile elevated category strip directly below the hero banner.
 */
@Composable
fun QuickCategoryTileRow(
    selectedCategory: ShopCategoryFilter,
    onSelectCategory: (ShopCategoryFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickCategoryTile(
            label = "রিফিল",
            imageRes = R.drawable.prod_bashundhara_refill,
            selected = selectedCategory == ShopCategoryFilter.REFILLS,
            onClick = { onSelectCategory(ShopCategoryFilter.REFILLS) },
            modifier = Modifier.weight(1f)
        )
        QuickCategoryTile(
            label = "প্যাকেজ",
            imageRes = R.drawable.prod_omera_package,
            selected = selectedCategory == ShopCategoryFilter.PACKAGES,
            onClick = { onSelectCategory(ShopCategoryFilter.PACKAGES) },
            modifier = Modifier.weight(1f)
        )
        QuickCategoryTile(
            label = "চুলা",
            imageRes = R.drawable.prod_stove_double,
            selected = selectedCategory == ShopCategoryFilter.ACCESSORIES,
            onClick = { onSelectCategory(ShopCategoryFilter.ACCESSORIES) },
            modifier = Modifier.weight(1f)
        )
        QuickCategoryTile(
            label = "পাইপ ও রেগ",
            imageRes = R.drawable.prod_regulator,
            selected = false,
            onClick = { onSelectCategory(ShopCategoryFilter.ACCESSORIES) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickCategoryTile(
    label: String,
    @DrawableRes imageRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(AppRadius.md),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 0.9.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            }
        ),
        shadowElevation = if (selected) 0.5.dp else 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

/**
 * Subtle single-row LPG trust & service promise strip wrapping [AppCard].
 */
@Composable
fun LpgTrustStripCard(
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier,
        elevationDp = 0.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrustPillItem(
                icon = Icons.Rounded.Bolt,
                label = "৩০ মি. ডেলিভারি",
                tint = FlameOrange,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            )
            TrustPillItem(
                icon = Icons.Rounded.VerifiedUser,
                label = "সিলকৃত ভালভ",
                tint = TealAccent,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            )
            TrustPillItem(
                icon = Icons.Rounded.Payments,
                label = "ক্যাশ ও বিকাশ",
                tint = SuccessGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TrustPillItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Warm cream-linen editorial promo banner card wrapping [AppCard], matching the OfficePro
 * "Special Offer" card aesthetic with rich espresso typography and warm brown pill CTA.
 */
@Composable
fun PromoOfferCard(
    onOrderRefillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val gradientStart = if (isDark) Color(0xFF2B2019) else Color(0xFFF6EFE7)
    val gradientEnd = if (isDark) Color(0xFF39291F) else Color(0xFFECE0D2)
    val titleColor = if (isDark) Color(0xFFF7F2EC) else DeepNavy
    val subtitleColor = if (isDark) Color(0xFFD6C7BA) else Color(0xFF6B5D52)

    AppCard(
        onClick = onOrderRefillClick,
        containerColor = gradientStart,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.18f),
        elevationDp = 0.5.dp,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(gradientStart, gradientEnd)
                    )
                )
        ) {
            // Subtle warm espresso & caramel atmospheric radial glow
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FlameOrange.copy(alpha = if (isDark) 0.22f else 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.15f),
                        radius = size.height * 1.15f
                    ),
                    radius = size.height * 1.15f,
                    center = Offset(size.width * 0.88f, size.height * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FlameAmber.copy(alpha = if (isDark) 0.14f else 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.95f),
                        radius = size.height * 0.9f
                    ),
                    radius = size.height * 0.9f,
                    center = Offset(size.width * 0.12f, size.height * 0.95f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.md, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                Column(
                    modifier = Modifier.weight(1.35f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.12f),
                        shape = RoundedCornerShape(AppRadius.pill),
                        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "আজকের লাইভ রেট (LIVE RATE)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = "৭টি ব্র্যান্ড • বদল ও সাশ্রয়",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor
                    )

                    Text(
                        text = "বাসায় বসেই খালি সিলিন্ডার বদলে পূর্ণ গ্যাস নিন",
                        style = MaterialTheme.typography.labelSmall,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(AppRadius.pill),
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "রিফিল অর্ডার (Order Refill)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(width = 96.dp, height = 84.dp)
                        .clip(RoundedCornerShape(AppRadius.md))
                        .border(
                            width = 1.2.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(AppRadius.md)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.prod_cylinder_yellow),
                        contentDescription = "LPG Cylinders",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * Editorial footer setup banner card wrapping [AppCard] with subtle warm-flame gradient surface.
 */
@Composable
fun CompleteSetupBannerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startTint = MaterialTheme.colorScheme.primaryContainer
    val endTint = MaterialTheme.colorScheme.surface

    AppCard(
        onClick = onClick,
        containerColor = startTint,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
        elevationDp = 2.dp,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(startTint, endTint)))
                .padding(AppSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.prod_omera_package),
                        contentDescription = "Complete Setup",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(AppRadius.md))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                RoundedCornerShape(AppRadius.md)
                            )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "নতুন সংযোগ (NEW CONNECTION)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "সম্পূর্ণ কিচেন সেটআপ (Kitchen Setup)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "নতুন সিলিন্ডার + রেগুলেটর + গ্যাসের চুলা",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(FlameOrange, FlameAmber))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Visual 2-column full-bleed category grid card wrapping [AppCard]:
 * Image fills full width and height edge-to-edge with a rich midnight-navy bottom gradient scrim.
 */
@Composable
fun VisualCategoryCard(
    title: String,
    subtitle: String,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageUrl: String? = null
) {
    val context = LocalContext.current
    AppCard(
        onClick = onClick,
        modifier = modifier,
        elevationDp = 2.5.dp,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl?.takeIf { it.isNotBlank() } ?: imageRes)
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = imageRes),
                error = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.45f to DeepNavyScrim.copy(alpha = 0.58f),
                                1.0f to DeepNavyScrim.copy(alpha = 0.90f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
