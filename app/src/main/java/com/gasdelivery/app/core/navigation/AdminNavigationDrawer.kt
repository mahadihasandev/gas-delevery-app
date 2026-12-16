package com.gasdelivery.app.core.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PriceChange
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.DeepNavy
import com.gasdelivery.app.core.designsystem.theme.DeepNavyMid
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.TealLight
import com.gasdelivery.app.core.storage.CachedAdminSession

@Composable
fun AdminNavigationDrawerContent(
    admin: CachedAdminSession?,
    activeTag: String,
    isDarkMode: Boolean,
    onNavigateOverview: () -> Unit,
    onNavigateOrders: () -> Unit,
    onNavigateCreateOrder: () -> Unit,
    onNavigateTracking: () -> Unit,
    onNavigateRiders: () -> Unit,
    onNavigatePrices: () -> Unit,
    onNavigateProducts: () -> Unit,
    onNavigateBrands: () -> Unit,
    onNavigateCategories: () -> Unit,
    onNavigateBanners: () -> Unit,
    onNavigateSalesAccounts: () -> Unit,
    onNavigateDealerPurchases: () -> Unit,
    onNavigatePayments: () -> Unit,
    onNavigateCustomers: () -> Unit,
    onNavigateAccount: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSignOutClick: () -> Unit
) {
    fun has(perm: String): Boolean = admin?.hasPermission(perm) == true

    ModalDrawerSheet(
        modifier = Modifier.fillMaxWidth(0.80f),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = AppSpacing.lg)
        ) {
            // Branded Midnight-Navy + Flame Orange header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DeepNavy, DeepNavyMid)))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(FlameOrange.copy(alpha = 0.34f), Color.Transparent),
                            center = Offset(size.width * 0.90f, size.height * 0.14f),
                            radius = size.height * 1.1f
                        ),
                        radius = size.height * 1.1f,
                        center = Offset(size.width * 0.90f, size.height * 0.14f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(TealLight.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.90f),
                            radius = size.height * 0.85f
                        ),
                        radius = size.height * 0.85f,
                        center = Offset(size.width * 0.12f, size.height * 0.90f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val initial = admin?.name?.trim()?.firstOrNull()?.uppercase() ?: "A"
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(FlameOrange, FlameAmber))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            if (!admin?.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(admin?.avatarUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = admin?.name ?: "Admin",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = admin?.name ?: "Admin",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = admin?.email ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(AppRadius.pill),
                        color = FlameOrange.copy(alpha = 0.28f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${admin?.roleLabel ?: "Admin"} ড্যাশবোর্ড · গ্যাস ডেলিভারি",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Group 1: Operations & Dispatch
            AdminDrawerSectionLabel("অপারেশন ও অর্ডার (Operations)")
            if (has("dashboard.view")) {
                AdminDrawerRow("ওভারভিউ (Overview)", Icons.Rounded.Dashboard, activeTag == "admin_overview", onNavigateOverview)
            }
            if (has("orders.view")) {
                AdminDrawerRow("অর্ডার ও ডিসপ্যাচ (Orders)", Icons.AutoMirrored.Rounded.ReceiptLong, activeTag == "admin_orders", onNavigateOrders)
            }
            if (has("orders.create")) {
                AdminDrawerRow("+ নতুন ফোন অর্ডার (New Order)", Icons.Rounded.AddShoppingCart, activeTag == "admin_create_order", onNavigateCreateOrder)
            }
            if (has("riders.view")) {
                AdminDrawerRow("রাইডার ও ক্যাশ (Riders & Cash)", Icons.Rounded.LocalShipping, activeTag == "admin_riders_list", onNavigateRiders)
            }
            if (has("tracking.view")) {
                AdminDrawerRow("লাইভ জিপিএস ম্যাপ (Live Map)", Icons.Rounded.Map, activeTag == "admin_riders_map", onNavigateTracking)
            }

            // Group 2: Catalog & App Content
            val hasCatalogAccess = has("prices.manage") || has("products.manage") ||
                has("brands.manage") || has("categories.manage") || has("banners.manage")
            if (hasCatalogAccess) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
                AdminDrawerSectionLabel("ক্যাটালগ ও অ্যাপ কনটেন্ট (Catalog)")
                if (has("prices.manage")) {
                    AdminDrawerRow("আজকের রিফিল দাম (Daily Prices)", Icons.Rounded.PriceChange, activeTag == "admin_prices", onNavigatePrices)
                }
                if (has("products.manage")) {
                    AdminDrawerRow("পণ্য (Products)", Icons.Rounded.Inventory2, activeTag == "admin_ops_products", onNavigateProducts)
                }
                if (has("brands.manage")) {
                    AdminDrawerRow("গ্যাস ব্র্যান্ড (Gas Brands)", Icons.Rounded.LocalOffer, activeTag == "admin_brands", onNavigateBrands)
                }
                if (has("categories.manage")) {
                    AdminDrawerRow("ক্যাটাগরি (Categories)", Icons.Rounded.Category, activeTag == "admin_categories", onNavigateCategories)
                }
                if (has("banners.manage")) {
                    AdminDrawerRow("হোম ব্যানার (Home Banners)", Icons.Rounded.ViewCarousel, activeTag == "admin_banners", onNavigateBanners)
                }
            }

            // Group 3: Accounts, Payments, Customers & Team
            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            AdminDrawerSectionLabel("হিসাব, পেমেন্ট ও টিম (Accounts & Team)")
            if (has("dashboard.view")) {
                AdminDrawerRow(
                    label = "অ্যাকাউন্টস ও বিক্রি (Accounts)",
                    icon = Icons.Rounded.AccountBalance,
                    selected = activeTag == "admin_sales_accounts",
                    onClick = onNavigateSalesAccounts
                )
                AdminDrawerRow(
                    label = "ডিলার ক্রয় ও লাভ-ক্ষতি (Dealer P/L)",
                    icon = Icons.Rounded.TrendingUp,
                    selected = activeTag == "admin_dealer_purchases",
                    onClick = onNavigateDealerPurchases
                )
            }
            if (has("payments.view")) {
                AdminDrawerRow("বিকাশ পেমেন্ট (bKash)", Icons.Rounded.Payments, activeTag == "admin_ops_payments", onNavigatePayments)
            }
            if (has("customers.view")) {
                AdminDrawerRow("কাস্টমার (Customers)", Icons.Rounded.People, activeTag == "admin_ops_customers", onNavigateCustomers)
            }
            AdminDrawerRow(
                label = if (has("employees.manage")) "কর্মী ও প্রোফাইল (Team & Profile)" else "আমার প্রোফাইল (My Profile)",
                icon = Icons.Rounded.ManageAccounts,
                selected = activeTag == "admin_account",
                onClick = onNavigateAccount
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))

            // Dark Mode toggle row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "ডার্ক মোড (Dark Mode)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(checked = isDarkMode, onCheckedChange = { onToggleDarkMode() })
            }

            // Sign Out
            NavigationDrawerItem(
                label = {
                    Text(
                        text = "লগআউট করুন (Sign Out)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                },
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                },
                selected = false,
                onClick = onSignOutClick,
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )
        }
    }
}

@Composable
private fun AdminDrawerSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 3.dp)
    )
}

@Composable
private fun AdminDrawerRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
        },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(AppRadius.md),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(42.dp)
    )
}
