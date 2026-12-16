package com.gasdelivery.app.core.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PropaneTank
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.gasdelivery.app.core.designsystem.theme.DeepNavyMid
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.TealLight
import com.gasdelivery.app.core.storage.CachedCustomerSession
import com.gasdelivery.app.feature.customer.presentation.shop.ShopCategoryFilter

@Composable
fun AppNavigationDrawerContent(
    customer: CachedCustomerSession?,
    cartCount: Int,
    isDarkMode: Boolean,
    activeRouteTag: String,
    onNavigateHome: () -> Unit,
    onSelectCategoryFilter: (ShopCategoryFilter) -> Unit,
    onNavigateCategories: () -> Unit,
    onNavigateCart: () -> Unit,
    onNavigateOrders: () -> Unit,
    onNavigateProfile: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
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
            // Branded Midnight-Navy LPG drawer header with subtle radial flame glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DeepNavy, DeepNavyMid)))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(FlameOrange.copy(alpha = 0.30f), Color.Transparent),
                            center = Offset(size.width * 0.90f, size.height * 0.12f),
                            radius = size.height * 1.1f
                        ),
                        radius = size.height * 1.1f,
                        center = Offset(size.width * 0.90f, size.height * 0.12f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(TealLight.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.92f),
                            radius = size.height * 0.85f
                        ),
                        radius = size.height * 0.85f,
                        center = Offset(size.width * 0.12f, size.height * 0.92f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(FlameOrange, FlameAmber))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.drawer_tagline),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    if (customer != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!customer.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(customer.avatarUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = customer.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = customer.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = customer.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.drawer_guest_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Section: Shop LPG
            DrawerSectionHeader(title = stringResource(R.string.drawer_section_shop))

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.drawer_home), style = MaterialTheme.typography.bodyMedium) },
                selected = activeRouteTag == "home",
                onClick = onNavigateHome,
                icon = { Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(20.dp)) },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.shop_category_refills), style = MaterialTheme.typography.bodyMedium) },
                selected = false,
                onClick = { onSelectCategoryFilter(ShopCategoryFilter.REFILLS) },
                icon = { Icon(Icons.Rounded.PropaneTank, contentDescription = null, modifier = Modifier.size(20.dp)) },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.shop_category_packages), style = MaterialTheme.typography.bodyMedium) },
                selected = false,
                onClick = { onSelectCategoryFilter(ShopCategoryFilter.PACKAGES) },
                icon = { Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(20.dp)) },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.shop_category_accessories), style = MaterialTheme.typography.bodyMedium) },
                selected = false,
                onClick = { onSelectCategoryFilter(ShopCategoryFilter.ACCESSORIES) },
                icon = { Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(20.dp)) },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.drawer_categories), style = MaterialTheme.typography.bodyMedium) },
                selected = activeRouteTag == "categories",
                onClick = onNavigateCategories,
                icon = { Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(20.dp)) },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp, horizontal = 14.dp))

            // Section: Account
            DrawerSectionHeader(title = stringResource(R.string.drawer_section_account))

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.nav_cart), style = MaterialTheme.typography.bodyMedium) },
                selected = activeRouteTag == "cart",
                onClick = onNavigateCart,
                icon = { Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp)) },
                badge = {
                    if (cartCount > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(cartCount.toString())
                        }
                    }
                },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.customer_orders_title), style = MaterialTheme.typography.bodyMedium) },
                selected = activeRouteTag == "orders",
                onClick = onNavigateOrders,
                icon = { Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp)) },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.nav_profile), style = MaterialTheme.typography.bodyMedium) },
                selected = activeRouteTag == "profile",
                onClick = onNavigateProfile,
                icon = { Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(20.dp)) },
                shape = RoundedCornerShape(AppRadius.md),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp, horizontal = 14.dp))

            // Dark mode switch row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp),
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
                        text = stringResource(R.string.drawer_dark_mode),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { onToggleDarkMode() }
                )
            }

            if (customer == null) {
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = stringResource(R.string.drawer_sign_in_staff),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    selected = false,
                    onClick = onSignInClick,
                    icon = { Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
                )
            } else {
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = stringResource(R.string.profile_logout),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    selected = false,
                    onClick = onSignOutClick,
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(AppRadius.md),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 1.dp).height(44.dp)
                )
            }
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
}
