package com.gasdelivery.app.core.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AnimatedGooglePlayBottomBar
import com.gasdelivery.app.core.designsystem.components.AnimatedNavTab
import com.gasdelivery.app.core.designsystem.components.AppLoadingState
import com.gasdelivery.app.core.designsystem.components.AppToastHost
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.components.BrandedHeaderSurface
import com.gasdelivery.app.core.designsystem.components.NotificationsBottomSheet
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.core.storage.AuthSessionEvent
import com.gasdelivery.app.core.storage.SessionState
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.admin.presentation.AdminAccountScreen
import com.gasdelivery.app.feature.admin.presentation.AdminBannersScreen
import com.gasdelivery.app.feature.admin.presentation.AdminBrandsScreen
import com.gasdelivery.app.feature.admin.presentation.AdminCategoriesScreen
import com.gasdelivery.app.feature.admin.presentation.AdminCreateOrderScreen
import com.gasdelivery.app.feature.admin.presentation.AdminDailyPricesScreen
import com.gasdelivery.app.feature.admin.presentation.AdminDashboardEffect
import com.gasdelivery.app.feature.admin.presentation.AdminDashboardEvent
import com.gasdelivery.app.feature.admin.presentation.AdminDashboardViewModel
import com.gasdelivery.app.feature.admin.presentation.AdminDealerPurchasesScreen
import com.gasdelivery.app.feature.admin.presentation.AdminImageEncoder
import com.gasdelivery.app.feature.admin.presentation.AdminOpsScreen
import com.gasdelivery.app.feature.admin.presentation.AdminOpsSection
import com.gasdelivery.app.feature.admin.presentation.AdminOrdersScreen
import com.gasdelivery.app.feature.admin.presentation.AdminOverviewScreen
import com.gasdelivery.app.feature.admin.presentation.AdminRidersMode
import com.gasdelivery.app.feature.admin.presentation.AdminRidersTrackingScreen
import com.gasdelivery.app.feature.admin.presentation.AdminSalesAccountsScreen
import com.gasdelivery.app.feature.auth.presentation.LoginScreen
import com.gasdelivery.app.feature.auth.presentation.RegisterScreen
import com.gasdelivery.app.feature.customer.presentation.cart.CustomerCartScreen
import com.gasdelivery.app.feature.customer.presentation.categories.CustomerCategoriesScreen
import com.gasdelivery.app.feature.customer.presentation.detail.ProductDetailScreen
import com.gasdelivery.app.feature.customer.presentation.orders.CustomerOrdersScreen
import com.gasdelivery.app.feature.customer.presentation.profile.CustomerProfileScreen
import com.gasdelivery.app.feature.customer.presentation.shop.CustomerShopScreen
import com.gasdelivery.app.feature.customer.presentation.shop.ShopCategoryFilter
import com.gasdelivery.app.feature.customer.presentation.tracking.CustomerOrderTrackingScreen
import com.gasdelivery.app.feature.history.presentation.HistoryScreen
import com.gasdelivery.app.feature.home.presentation.HomeScreen
import com.gasdelivery.app.feature.location.service.LocationPermissionHelper
import com.gasdelivery.app.feature.location.service.LocationTrackingService
import com.gasdelivery.app.feature.order.notification.FcmTokenSyncHelper
import com.gasdelivery.app.feature.order.notification.IncomingOrderNotifier
import com.gasdelivery.app.feature.order.presentation.OrderDetailScreen
import com.gasdelivery.app.feature.order.presentation.components.IncomingOrderPopupDialog
import com.gasdelivery.app.feature.profile.presentation.ProfileScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private enum class CustomerTab(
    val id: String,
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", AppRoute.CustomerShop, "হোম", Icons.Rounded.Home, Icons.Outlined.Home),
    CATEGORIES("categories", AppRoute.CustomerCategories, "ক্যাটাগরি", Icons.Rounded.GridView, Icons.Outlined.GridView),
    CART("cart", AppRoute.CustomerCart, "কার্ট", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    ORDERS("orders", AppRoute.CustomerOrders, "অর্ডার", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    PROFILE("profile", AppRoute.CustomerProfile, "প্রোফাইল", Icons.Rounded.Person, Icons.Outlined.Person)
}

private enum class RiderTab(
    val id: String,
    val route: AppRoute,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", AppRoute.Home, R.string.nav_today, Icons.Rounded.LocalShipping, Icons.Outlined.LocalShipping),
    HISTORY("history", AppRoute.History, R.string.nav_history, Icons.Rounded.History, Icons.Outlined.History),
    PROFILE("rider_profile", AppRoute.Profile, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person)
}

private enum class AdminTab(
    val id: String,
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    OVERVIEW("admin_overview", AppRoute.AdminOverview, "ড্যাশবোর্ড", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    ORDERS("admin_orders", AppRoute.AdminOrders, "অর্ডার", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    RIDERS("admin_riders", AppRoute.AdminRiders, "রাইডার", Icons.Rounded.LocalShipping, Icons.Outlined.LocalShipping),
    OPS("admin_ops", AppRoute.AdminOps, "অপস", Icons.Rounded.Payments, Icons.Outlined.Payments),
    ACCOUNT("admin_account", AppRoute.AdminAccount, "অ্যাকাউন্ট", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val sessionState by appContainer.sessionManager.sessionState.collectAsStateWithLifecycle()
    val cachedCustomer by appContainer.sessionManager.cachedCustomer.collectAsStateWithLifecycle()
    val cachedRider by appContainer.sessionManager.cachedRider.collectAsStateWithLifecycle()
    val cachedAdmin by appContainer.sessionManager.cachedAdmin.collectAsStateWithLifecycle()
    val isDarkMode by appContainer.themeManager.isDarkMode.collectAsStateWithLifecycle()
    val cartState by appContainer.cartManager.state.collectAsStateWithLifecycle()
    val notifications by appContainer.toastManager.notifications.collectAsStateWithLifecycle()
    val unreadNotifications = remember(notifications) { notifications.count { !it.isRead } }
    val incomingOrderState by appContainer.incomingOrderQueueManager.state.collectAsStateWithLifecycle()
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var isPopupActionSubmitting by remember { mutableStateOf(false) }

    if (sessionState is SessionState.Loading) {
        SessionHydrationSplash(modifier = modifier)
        return
    }

    val initialDestination = remember {
        when (sessionState) {
            SessionState.AdminAuthenticated -> AppRoute.AdminGraph
            SessionState.RiderAuthenticated -> AppRoute.MainGraph
            else -> AppRoute.CustomerGraph
        }
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var loginBannerMessage by remember { mutableStateOf<String?>(null) }
    var pendingCategoryFilter by remember { mutableStateOf<ShopCategoryFilter?>(null) }
    var pendingAdminOpsSection by remember { mutableStateOf<AdminOpsSection?>(null) }
    var pendingAdminRidersMode by remember { mutableStateOf<AdminRidersMode?>(null) }

    val riderNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled silently; fallback in-app toast & popup still work */ }

    // Ensure Android 13+ notification permission, channels & FCM push token sync for signed-in users
    LaunchedEffect(sessionState) {
        val isSignedIn = sessionState == SessionState.RiderAuthenticated ||
            sessionState == SessionState.CustomerAuthenticated ||
            sessionState == SessionState.AdminAuthenticated
        if (isSignedIn) {
            IncomingOrderNotifier.ensureAllChannels(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !LocationPermissionHelper.hasNotificationPermission(context)
            ) {
                riderNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            FcmTokenSyncHelper.syncCurrentToken(appContainer.authRepository)
            if (sessionState == SessionState.CustomerAuthenticated) {
                runCatching { appContainer.authRepository.refreshCustomerProfile() }
            }
            if (sessionState == SessionState.AdminAuthenticated) {
                runCatching { appContainer.authRepository.refreshAdminProfile() }
            }
        }
        if (sessionState != SessionState.RiderAuthenticated) {
            appContainer.incomingOrderQueueManager.clear()
        }
    }

    // Live polling watcher for newly assigned delivery orders while Rider is signed in
    LaunchedEffect(sessionState) {
        if (sessionState != SessionState.RiderAuthenticated) return@LaunchedEffect

        suspend fun pollIncomingOrders() {
            when (val result = appContainer.orderRepository.getActiveOrders()) {
                is AppResult.Success -> {
                    val newlyArrived = appContainer.incomingOrderQueueManager.syncOrders(result.data)
                    newlyArrived.forEach { order ->
                        IncomingOrderNotifier.notifyNewOrder(context, order)
                        val areaLabel = order.delivery.area.ifBlank { order.delivery.address }
                        appContainer.toastManager.info(
                            "New order assigned: ${order.code} ($areaLabel)"
                        )
                    }
                }
                is AppResult.Error -> Unit
            }
        }

        // Refresh immediately whenever an order is accepted/rejected/delivered
        val updatesJob = launch {
            appContainer.orderRepository.orderUpdates.collect {
                pollIncomingOrders()
            }
        }

        try {
            while (isActive) {
                pollIncomingOrders()
                delay(6_000L)
            }
        } finally {
            updatesJob.cancel()
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    LaunchedEffect(Unit) {
        appContainer.sessionManager.authEvents.collect { event ->
            when (event) {
                AuthSessionEvent.SessionExpired -> {
                    LocationTrackingService.stop(context)
                    loginBannerMessage = context.getString(R.string.error_unauthorized)
                    navController.navigate(AppRoute.Login) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val activeCustomerTab = when {
        currentDestination?.hasRoute<AppRoute.CustomerShop>() == true -> CustomerTab.HOME
        currentDestination?.hasRoute<AppRoute.CustomerCategories>() == true -> CustomerTab.CATEGORIES
        currentDestination?.hasRoute<AppRoute.CustomerCart>() == true -> CustomerTab.CART
        currentDestination?.hasRoute<AppRoute.CustomerOrders>() == true -> CustomerTab.ORDERS
        currentDestination?.hasRoute<AppRoute.CustomerProfile>() == true -> CustomerTab.PROFILE
        else -> null
    }

    val activeRiderTab = when {
        currentDestination?.hasRoute<AppRoute.Home>() == true -> RiderTab.TODAY
        currentDestination?.hasRoute<AppRoute.History>() == true -> RiderTab.HISTORY
        currentDestination?.hasRoute<AppRoute.Profile>() == true -> RiderTab.PROFILE
        else -> null
    }

    val activeAdminTab = when {
        currentDestination?.hasRoute<AppRoute.AdminOverview>() == true -> AdminTab.OVERVIEW
        currentDestination?.hasRoute<AppRoute.AdminOrders>() == true -> AdminTab.ORDERS
        currentDestination?.hasRoute<AppRoute.AdminRiders>() == true -> AdminTab.RIDERS
        currentDestination?.hasRoute<AppRoute.AdminOps>() == true -> AdminTab.OPS
        currentDestination?.hasRoute<AppRoute.AdminAccount>() == true -> AdminTab.ACCOUNT
        else -> null
    }

    val showMainChrome = activeCustomerTab != null || activeRiderTab != null || activeAdminTab != null

    fun navigateCustomerTab(route: AppRoute) {
        navController.navigate(route) {
            popUpTo<AppRoute.CustomerShop> { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateAdminTab(route: AppRoute) {
        navController.navigate(route) {
            popUpTo<AppRoute.AdminOverview> { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = activeCustomerTab != null || activeAdminTab != null,
        drawerContent = {
            if (activeAdminTab != null || sessionState == SessionState.AdminAuthenticated) {
                val activeAdminTag = when {
                    currentDestination?.hasRoute<AppRoute.AdminOverview>() == true -> "admin_overview"
                    currentDestination?.hasRoute<AppRoute.AdminOrders>() == true -> "admin_orders"
                    currentDestination?.hasRoute<AppRoute.AdminCreateOrder>() == true -> "admin_create_order"
                    currentDestination?.hasRoute<AppRoute.AdminPrices>() == true -> "admin_prices"
                    currentDestination?.hasRoute<AppRoute.AdminRiders>() == true -> "admin_riders_list"
                    currentDestination?.hasRoute<AppRoute.AdminOps>() == true -> "admin_ops_products"
                    currentDestination?.hasRoute<AppRoute.AdminBrands>() == true -> "admin_brands"
                    currentDestination?.hasRoute<AppRoute.AdminCategories>() == true -> "admin_categories"
                    currentDestination?.hasRoute<AppRoute.AdminBanners>() == true -> "admin_banners"
                    currentDestination?.hasRoute<AppRoute.AdminSalesAccounts>() == true -> "admin_sales_accounts"
                    currentDestination?.hasRoute<AppRoute.AdminDealerPurchases>() == true -> "admin_dealer_purchases"
                    currentDestination?.hasRoute<AppRoute.AdminAccount>() == true -> "admin_account"
                    else -> ""
                }
                AdminNavigationDrawerContent(
                    admin = cachedAdmin,
                    activeTag = activeAdminTag,
                    isDarkMode = isDarkMode,
                    onNavigateOverview = {
                        coroutineScope.launch { drawerState.close() }
                        navigateAdminTab(AppRoute.AdminOverview)
                    },
                    onNavigateOrders = {
                        coroutineScope.launch { drawerState.close() }
                        navigateAdminTab(AppRoute.AdminOrders)
                    },
                    onNavigateCreateOrder = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.AdminCreateOrder) { launchSingleTop = true }
                    },
                    onNavigateTracking = {
                        coroutineScope.launch { drawerState.close() }
                        pendingAdminRidersMode = AdminRidersMode.MAP
                        navigateAdminTab(AppRoute.AdminRiders)
                    },
                    onNavigateRiders = {
                        coroutineScope.launch { drawerState.close() }
                        pendingAdminRidersMode = AdminRidersMode.LIST
                        navigateAdminTab(AppRoute.AdminRiders)
                    },
                    onNavigatePrices = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.AdminPrices) { launchSingleTop = true }
                    },
                    onNavigateProducts = {
                        coroutineScope.launch { drawerState.close() }
                        pendingAdminOpsSection = AdminOpsSection.PRODUCTS
                        navigateAdminTab(AppRoute.AdminOps)
                    },
                    onNavigateBrands = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.AdminBrands) { launchSingleTop = true }
                    },
                    onNavigateCategories = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.AdminCategories) { launchSingleTop = true }
                    },
                    onNavigateBanners = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.AdminBanners) { launchSingleTop = true }
                    },
                    onNavigateSalesAccounts = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.AdminSalesAccounts) { launchSingleTop = true }
                    },
                    onNavigateDealerPurchases = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.AdminDealerPurchases) { launchSingleTop = true }
                    },
                    onNavigatePayments = {
                        coroutineScope.launch { drawerState.close() }
                        pendingAdminOpsSection = AdminOpsSection.PAYMENTS
                        navigateAdminTab(AppRoute.AdminOps)
                    },
                    onNavigateCustomers = {
                        coroutineScope.launch { drawerState.close() }
                        pendingAdminOpsSection = AdminOpsSection.CUSTOMERS
                        navigateAdminTab(AppRoute.AdminOps)
                    },
                    onNavigateAccount = {
                        coroutineScope.launch { drawerState.close() }
                        navigateAdminTab(AppRoute.AdminAccount)
                    },
                    onToggleDarkMode = {
                        val nextDark = !isDarkMode
                        coroutineScope.launch { appContainer.themeManager.toggle() }
                        appContainer.toastManager.info(if (nextDark) "Dark Mode enabled" else "Light Mode enabled")
                    },
                    onSignOutClick = {
                        coroutineScope.launch {
                            drawerState.close()
                            appContainer.authRepository.logoutAdmin()
                            appContainer.toastManager.info("Signed out")
                            navController.navigate(AppRoute.CustomerGraph) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            } else {
                AppNavigationDrawerContent(
                    customer = cachedCustomer,
                    cartCount = cartState.totalItemCount,
                    isDarkMode = isDarkMode,
                    activeRouteTag = activeCustomerTab?.id.orEmpty(),
                    onNavigateHome = {
                        coroutineScope.launch { drawerState.close() }
                        pendingCategoryFilter = ShopCategoryFilter.ALL
                        navigateCustomerTab(AppRoute.CustomerShop)
                    },
                    onSelectCategoryFilter = { filter ->
                        coroutineScope.launch { drawerState.close() }
                        pendingCategoryFilter = filter
                        navController.navigate(AppRoute.CustomerShop) {
                            popUpTo<AppRoute.CustomerShop> { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onNavigateCategories = {
                        coroutineScope.launch { drawerState.close() }
                        navigateCustomerTab(AppRoute.CustomerCategories)
                    },
                    onNavigateCart = {
                        coroutineScope.launch { drawerState.close() }
                        navigateCustomerTab(AppRoute.CustomerCart)
                    },
                    onNavigateOrders = {
                        coroutineScope.launch { drawerState.close() }
                        navigateCustomerTab(AppRoute.CustomerOrders)
                    },
                    onNavigateProfile = {
                        coroutineScope.launch { drawerState.close() }
                        navigateCustomerTab(AppRoute.CustomerProfile)
                    },
                    onToggleDarkMode = {
                        val nextDark = !isDarkMode
                        coroutineScope.launch { appContainer.themeManager.toggle() }
                        appContainer.toastManager.info(if (nextDark) "Dark Mode enabled" else "Light Mode enabled")
                    },
                    onSignInClick = {
                        coroutineScope.launch { drawerState.close() }
                        navController.navigate(AppRoute.Login)
                    },
                    onSignOutClick = {
                        coroutineScope.launch {
                            drawerState.close()
                            appContainer.authRepository.logoutCustomer()
                            appContainer.toastManager.info("Signed out")
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                if (activeCustomerTab == CustomerTab.HOME) {
                    BrandedHeaderSurface {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { coroutineScope.launch { drawerState.open() } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = stringResource(R.string.drawer_open_menu)
                                    )
                                }
                            },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(35.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(FlameOrange, FlameAmber)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            },
                            actions = {
                                HeaderActionCluster(
                                    unreadCount = unreadNotifications,
                                    isDarkMode = isDarkMode,
                                    onNotificationsClick = { showNotificationsSheet = true },
                                    onToggleTheme = { coroutineScope.launch { appContainer.themeManager.toggle() } },
                                    showAvatar = true,
                                    userName = cachedCustomer?.name,
                                    avatarUrl = cachedCustomer?.avatarUrl,
                                    onAvatarClick = { navigateCustomerTab(AppRoute.CustomerProfile) }
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                    }
                } else if (activeCustomerTab != null) {
                    val title = when (activeCustomerTab) {
                        CustomerTab.CATEGORIES -> stringResource(R.string.nav_categories)
                        CustomerTab.CART -> stringResource(R.string.cart_title)
                        CustomerTab.ORDERS -> stringResource(R.string.customer_orders_title)
                        CustomerTab.PROFILE -> stringResource(R.string.nav_profile)
                        CustomerTab.HOME -> stringResource(R.string.app_name)
                    }
                    BrandedHeaderSurface {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { coroutineScope.launch { drawerState.open() } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = stringResource(R.string.drawer_open_menu)
                                    )
                                }
                            },
                            title = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            actions = {
                                HeaderActionCluster(
                                    unreadCount = unreadNotifications,
                                    isDarkMode = isDarkMode,
                                    onNotificationsClick = { showNotificationsSheet = true },
                                    onToggleTheme = { coroutineScope.launch { appContainer.themeManager.toggle() } },
                                    showAvatar = activeCustomerTab != CustomerTab.PROFILE,
                                    userName = cachedCustomer?.name,
                                    avatarUrl = cachedCustomer?.avatarUrl,
                                    onAvatarClick = { navigateCustomerTab(AppRoute.CustomerProfile) }
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                    }
                } else if (activeRiderTab != null) {
                    val isOnDuty = cachedRider?.isOnDuty == true
                    BrandedHeaderSurface {
                        TopAppBar(
                            title = {
                                if (activeRiderTab == RiderTab.TODAY) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isOnDuty) {
                                                        com.gasdelivery.app.core.designsystem.theme.SuccessGreen.copy(alpha = 0.16f)
                                                    } else {
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalShipping,
                                                contentDescription = null,
                                                tint = if (isOnDuty) {
                                                    com.gasdelivery.app.core.designsystem.theme.SuccessGreen
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "ডেলিভারি পার্টনার (Partner)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isOnDuty) {
                                                                com.gasdelivery.app.core.designsystem.theme.SuccessGreen
                                                            } else {
                                                                MaterialTheme.colorScheme.outline
                                                            }
                                                        )
                                                )
                                                Text(
                                                    text = if (isOnDuty) "অনলাইন • জিপিএস চালু (Online)" else "অফলাইন • শুরু করতে ট্যাপ করুন",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isOnDuty) {
                                                        com.gasdelivery.app.core.designsystem.theme.SuccessGreen
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = when (activeRiderTab) {
                                            RiderTab.HISTORY -> stringResource(R.string.history_title)
                                            RiderTab.PROFILE -> stringResource(R.string.profile_title)
                                            RiderTab.TODAY -> stringResource(R.string.app_name)
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            actions = {
                                HeaderActionCluster(
                                    unreadCount = unreadNotifications,
                                    isDarkMode = isDarkMode,
                                    onNotificationsClick = { showNotificationsSheet = true },
                                    onToggleTheme = { coroutineScope.launch { appContainer.themeManager.toggle() } },
                                    showAvatar = activeRiderTab != RiderTab.PROFILE,
                                    userName = cachedRider?.name,
                                    avatarUrl = cachedRider?.avatarUrl,
                                    onAvatarClick = {
                                        navController.navigate(AppRoute.Profile) {
                                            popUpTo<AppRoute.Home> { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                    }
                } else if (activeAdminTab != null) {
                    val adminTitle = when (activeAdminTab) {
                        AdminTab.OVERVIEW -> "অ্যাডমিন ড্যাশবোর্ড"
                        AdminTab.ORDERS -> "অর্ডার ও ডিসপ্যাচ"
                        AdminTab.RIDERS -> "রাইডার ও লাইভ ম্যাপ"
                        AdminTab.OPS -> "পণ্য, দাম ও বিকাশ"
                        AdminTab.ACCOUNT -> "ড্যাশবোর্ড অ্যাকাউন্ট"
                    }
                    BrandedHeaderSurface {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { coroutineScope.launch { drawerState.open() } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = stringResource(R.string.drawer_open_menu)
                                    )
                                }
                            },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    if (activeAdminTab == AdminTab.OVERVIEW) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(FlameOrange, FlameAmber)
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AdminPanelSettings,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = adminTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            },
                            actions = {
                                HeaderActionCluster(
                                    unreadCount = unreadNotifications,
                                    isDarkMode = isDarkMode,
                                    onNotificationsClick = { showNotificationsSheet = true },
                                    onToggleTheme = { coroutineScope.launch { appContainer.themeManager.toggle() } },
                                    showAvatar = activeAdminTab != AdminTab.ACCOUNT,
                                    userName = cachedAdmin?.name,
                                    avatarUrl = cachedAdmin?.avatarUrl,
                                    onAvatarClick = { navigateAdminTab(AppRoute.AdminAccount) }
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                    }
                }
            },
            bottomBar = {
                when {
                    activeCustomerTab != null -> {
                        val navTabs = CustomerTab.entries.map { tab ->
                            AnimatedNavTab(
                                id = tab.id,
                                label = tab.label,
                                selectedIcon = tab.selectedIcon,
                                unselectedIcon = tab.unselectedIcon,
                                badgeCount = if (tab == CustomerTab.CART) cartState.totalItemCount else 0
                            )
                        }
                        AnimatedGooglePlayBottomBar(
                            tabs = navTabs,
                            selectedTabId = activeCustomerTab.id,
                            onSelectTab = { selected ->
                                val target = CustomerTab.entries.first { it.id == selected.id }
                                if (target != activeCustomerTab) {
                                    navigateCustomerTab(target.route)
                                }
                            }
                        )
                    }

                    activeRiderTab != null -> {
                        val waitingCount = incomingOrderState.minimizedOrders.size
                        val navTabs = RiderTab.entries.map { tab ->
                            AnimatedNavTab(
                                id = tab.id,
                                label = stringResource(tab.labelRes),
                                selectedIcon = tab.selectedIcon,
                                unselectedIcon = tab.unselectedIcon,
                                badgeCount = if (tab == RiderTab.TODAY) waitingCount else 0
                            )
                        }
                        AnimatedGooglePlayBottomBar(
                            tabs = navTabs,
                            selectedTabId = activeRiderTab.id,
                            onSelectTab = { selected ->
                                val target = RiderTab.entries.first { it.id == selected.id }
                                if (target != activeRiderTab) {
                                    navController.navigate(target.route) {
                                        popUpTo<AppRoute.Home> { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }

                    activeAdminTab != null -> {
                        val navTabs = AdminTab.entries.map { tab ->
                            AnimatedNavTab(
                                id = tab.id,
                                label = tab.label,
                                selectedIcon = tab.selectedIcon,
                                unselectedIcon = tab.unselectedIcon
                            )
                        }
                        AnimatedGooglePlayBottomBar(
                            tabs = navTabs,
                            selectedTabId = activeAdminTab.id,
                            onSelectTab = { selected ->
                                val target = AdminTab.entries.first { it.id == selected.id }
                                if (target != activeAdminTab) {
                                    navigateAdminTab(target.route)
                                }
                            }
                        )
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->
            // Preserve the last main-chrome Scaffold padding so exiting tab screens
            // (e.g. Home -> ProductDetail) stay anchored in place and NEVER jump upward
            // during the navigation transition when the shared TopAppBar hides.
            var lastMainChromePadding by remember { mutableStateOf(PaddingValues(0.dp)) }
            if (showMainChrome) {
                lastMainChromePadding = innerPadding
            }
            val mainTabModifier = Modifier
                .fillMaxSize()
                .padding(lastMainChromePadding)
                .consumeWindowInsets(lastMainChromePadding)

            NavHost(
                navController = navController,
                startDestination = initialDestination,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { fadeIn(animationSpec = tween(180)) },
                exitTransition = { fadeOut(animationSpec = tween(150)) },
                popEnterTransition = { fadeIn(animationSpec = tween(180)) },
                popExitTransition = { fadeOut(animationSpec = tween(150)) }
            ) {
                composable<AppRoute.Login> {
                    LoginScreen(
                        appContainer = appContainer,
                        initialBannerMessage = loginBannerMessage,
                        onConsumeBannerMessage = { loginBannerMessage = null },
                        onNavigateBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.CustomerGraph) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onNavigateToRegister = { navController.navigate(AppRoute.Register) },
                        onLoginSuccess = { role ->
                            when {
                                role.isDashboardStaff -> {
                                    val label = if (role == AppUserRole.ADMIN) "Admin" else "Manager"
                                    appContainer.toastManager.success("Signed in — $label Dashboard activated")
                                    navController.navigate(AppRoute.AdminGraph) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                role == AppUserRole.RIDER -> {
                                    appContainer.toastManager.success("Signed in — Delivery Mode activated")
                                    navController.navigate(AppRoute.MainGraph) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                else -> {
                                    appContainer.toastManager.success("Welcome back!")
                                    if (!navController.popBackStack()) {
                                        navController.navigate(AppRoute.CustomerGraph) {
                                            popUpTo(navController.graph.id) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                        }
                    )
                }

                composable<AppRoute.Register> {
                    RegisterScreen(
                        appContainer = appContainer,
                        onNavigateBack = { navController.popBackStack() },
                        onRegistered = { message ->
                            navController.navigate(AppRoute.CustomerGraph) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                            appContainer.toastManager.success(message)
                        }
                    )
                }

                navigation<AppRoute.CustomerGraph>(startDestination = AppRoute.CustomerShop) {
                    composable<AppRoute.CustomerShop> {
                        Box(modifier = mainTabModifier) {
                            CustomerShopScreen(
                                appContainer = appContainer,
                                initialCategoryFilter = pendingCategoryFilter,
                                onConsumeInitialFilters = { pendingCategoryFilter = null },
                                onProductClick = { productId ->
                                    navController.navigate(AppRoute.ProductDetail(productId))
                                },
                                onOpenCart = { navigateCustomerTab(AppRoute.CustomerCart) },
                                onOpenOrders = { navigateCustomerTab(AppRoute.CustomerOrders) }
                            )
                        }
                    }

                    composable<AppRoute.CustomerCategories> {
                        Box(modifier = mainTabModifier) {
                            CustomerCategoriesScreen(
                                appContainer = appContainer,
                                onSelectCategory = { filter ->
                                    pendingCategoryFilter = filter
                                    navController.navigate(AppRoute.CustomerShop) {
                                        popUpTo<AppRoute.CustomerShop> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                onProductClick = { productId ->
                                    navController.navigate(AppRoute.ProductDetail(productId))
                                },
                                onOpenCart = { navigateCustomerTab(AppRoute.CustomerCart) }
                            )
                        }
                    }

                    composable<AppRoute.CustomerCart> {
                        Box(modifier = mainTabModifier) {
                            CustomerCartScreen(
                                appContainer = appContainer,
                                onBrowseShop = {
                                    navController.navigate(AppRoute.CustomerShop) {
                                        popUpTo<AppRoute.CustomerShop> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                onRequireLogin = { navController.navigate(AppRoute.Login) },
                                onTrackOrder = { code ->
                                    navController.navigate(AppRoute.CustomerOrderTracking(code))
                                },
                                onShowSnackbar = { msg ->
                                    appContainer.toastManager.info(msg)
                                }
                            )
                        }
                    }

                    composable<AppRoute.CustomerOrders> {
                        Box(modifier = mainTabModifier) {
                            CustomerOrdersScreen(
                                appContainer = appContainer,
                                onRegisterClick = { navController.navigate(AppRoute.Register) },
                                onLoginSuccess = { role ->
                                    when {
                                        role.isDashboardStaff -> {
                                            val label = if (role == AppUserRole.ADMIN) "Admin" else "Manager"
                                            appContainer.toastManager.success("Signed in — $label Dashboard activated")
                                            navController.navigate(AppRoute.AdminGraph) {
                                                popUpTo(navController.graph.id) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                        role == AppUserRole.RIDER -> {
                                            appContainer.toastManager.success("Signed in — Delivery Mode activated")
                                            navController.navigate(AppRoute.MainGraph) {
                                                popUpTo(navController.graph.id) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                        else -> {
                                            appContainer.toastManager.success("Welcome back!")
                                        }
                                    }
                                },
                                onOpenTracking = { code ->
                                    navController.navigate(AppRoute.CustomerOrderTracking(code))
                                },
                                onBrowseShop = {
                                    navController.navigate(AppRoute.CustomerShop) {
                                        popUpTo<AppRoute.CustomerShop> { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }

                    composable<AppRoute.CustomerProfile> {
                        Box(modifier = mainTabModifier) {
                            CustomerProfileScreen(
                                appContainer = appContainer,
                                onRegisterClick = { navController.navigate(AppRoute.Register) },
                                onLoginSuccess = { role ->
                                    when {
                                        role.isDashboardStaff -> {
                                            val label = if (role == AppUserRole.ADMIN) "Admin" else "Manager"
                                            appContainer.toastManager.success("Signed in — $label Dashboard activated")
                                            navController.navigate(AppRoute.AdminGraph) {
                                                popUpTo(navController.graph.id) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                        role == AppUserRole.RIDER -> {
                                            appContainer.toastManager.success("Signed in — Delivery Mode activated")
                                            navController.navigate(AppRoute.MainGraph) {
                                                popUpTo(navController.graph.id) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                        else -> {
                                            appContainer.toastManager.success("Welcome back!")
                                        }
                                    }
                                },
                                onShowSnackbar = { msg ->
                                    appContainer.toastManager.info(msg)
                                }
                            )
                        }
                    }
                }

                composable<AppRoute.ProductDetail>(
                    enterTransition = {
                        slideInHorizontally(
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                        ) { fullWidth -> fullWidth }
                    },
                    exitTransition = {
                        slideOutHorizontally(
                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                        ) { fullWidth -> -fullWidth / 5 }
                    },
                    popEnterTransition = {
                        slideInHorizontally(
                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                        ) { fullWidth -> -fullWidth / 5 }
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                        ) { fullWidth -> fullWidth }
                    }
                ) { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.ProductDetail>()
                    ProductDetailScreen(
                        productId = route.productId,
                        appContainer = appContainer,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenCart = { navigateCustomerTab(AppRoute.CustomerCart) },
                        onProductClick = { nextId ->
                            navController.navigate(AppRoute.ProductDetail(nextId))
                        },
                        onAddedSnackbar = { msg ->
                            appContainer.toastManager.success(msg)
                        }
                    )
                }

                composable<AppRoute.CustomerOrderTracking> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.CustomerOrderTracking>()
                    CustomerOrderTrackingScreen(
                        orderCode = route.orderCode,
                        appContainer = appContainer,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                navigation<AppRoute.MainGraph>(startDestination = AppRoute.Home) {
                    composable<AppRoute.Home> {
                        Box(modifier = mainTabModifier) {
                            HomeScreen(
                                appContainer = appContainer,
                                onOrderClick = { code -> navController.navigate(AppRoute.OrderDetail(code)) },
                                onShowSnackbar = { msg -> appContainer.toastManager.info(msg) }
                            )
                        }
                    }

                    composable<AppRoute.History> {
                        Box(modifier = mainTabModifier) {
                            HistoryScreen(
                                appContainer = appContainer,
                                onOrderClick = { code -> navController.navigate(AppRoute.OrderDetail(code)) },
                                onShowSnackbar = { msg -> appContainer.toastManager.info(msg) }
                            )
                        }
                    }

                    composable<AppRoute.Profile> {
                        Box(modifier = mainTabModifier) {
                            ProfileScreen(
                                appContainer = appContainer,
                                onLoggedOut = {
                                    navController.navigate(AppRoute.CustomerGraph) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onShowSnackbar = { msg -> appContainer.toastManager.info(msg) }
                            )
                        }
                    }
                }

                composable<AppRoute.OrderDetail> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.OrderDetail>()
                    OrderDetailScreen(
                        orderCode = route.orderCode,
                        appContainer = appContainer,
                        onNavigateBack = { navController.popBackStack() },
                        onDeliveredSuccess = { message ->
                            navController.popBackStack()
                            appContainer.toastManager.success(message)
                        }
                    )
                }

                navigation<AppRoute.AdminGraph>(startDestination = AppRoute.AdminOverview) {
                    composable<AppRoute.AdminOverview> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        Box(modifier = mainTabModifier) {
                            AdminOverviewScreen(
                                state = adminState,
                                onEvent = adminVm::onEvent,
                                onOpenOrdersWithStatus = { status ->
                                    adminVm.onEvent(AdminDashboardEvent.LoadOrders(status = status))
                                    navigateAdminTab(AppRoute.AdminOrders)
                                },
                                onOpenRiders = {
                                    adminVm.onEvent(AdminDashboardEvent.RefreshRiders)
                                    navigateAdminTab(AppRoute.AdminRiders)
                                },
                                onOpenDailyPrices = {
                                    navController.navigate(AppRoute.AdminPrices) { launchSingleTop = true }
                                },
                                onOpenOpsSection = { section ->
                                    adminVm.onEvent(AdminDashboardEvent.SelectOpsSection(section))
                                    navigateAdminTab(AppRoute.AdminOps)
                                }
                            )
                        }
                    }

                    composable<AppRoute.AdminOrders> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        Box(modifier = mainTabModifier) {
                            AdminOrdersScreen(
                                state = adminState,
                                onEvent = adminVm::onEvent
                            )
                        }
                    }

                    composable<AppRoute.AdminRiders> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        LaunchedEffect(pendingAdminRidersMode) {
                            pendingAdminRidersMode?.let { mode ->
                                adminVm.onEvent(AdminDashboardEvent.SelectRidersMode(mode))
                                pendingAdminRidersMode = null
                            }
                        }
                        Box(modifier = mainTabModifier) {
                            AdminRidersTrackingScreen(
                                state = adminState,
                                onEvent = adminVm::onEvent
                            )
                        }
                    }

                    composable<AppRoute.AdminOps> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        LaunchedEffect(pendingAdminOpsSection) {
                            pendingAdminOpsSection?.let { section ->
                                adminVm.onEvent(AdminDashboardEvent.SelectOpsSection(section))
                                pendingAdminOpsSection = null
                            }
                        }
                        Box(modifier = mainTabModifier) {
                            AdminOpsScreen(
                                state = adminState,
                                onEvent = adminVm::onEvent
                            )
                        }
                    }

                    composable<AppRoute.AdminAccount> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        val avatarContext = LocalContext.current
                        var isUploadingAdminAvatar by remember { mutableStateOf(false) }
                        Box(modifier = mainTabModifier) {
                            AdminAccountScreen(
                                state = adminState,
                                isDarkMode = isDarkMode,
                                onToggleDarkMode = { enabled ->
                                    coroutineScope.launch { appContainer.themeManager.setDarkMode(enabled) }
                                },
                                onEvent = adminVm::onEvent,
                                onLogout = { adminVm.onEvent(AdminDashboardEvent.Logout) },
                                isUploadingAvatar = isUploadingAdminAvatar,
                                onUploadAvatarUri = { uri ->
                                    if (!isUploadingAdminAvatar) {
                                        coroutineScope.launch {
                                            isUploadingAdminAvatar = true
                                            val encoded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                AdminImageEncoder.encodeUriUnderKb(avatarContext, uri, maxKb = 200)
                                            }
                                            if (encoded == null) {
                                                appContainer.toastManager.error("ছবি কনভার্ট করা যায়নি। অন্য ছবি দিন।")
                                            } else {
                                                when (val res = appContainer.authRepository.uploadProfileAvatar(encoded.dataUri)) {
                                                    is AppResult.Success -> {
                                                        appContainer.toastManager.success("প্রোফাইল ছবি আপলোড হয়েছে (${encoded.sizeKb} KB)")
                                                    }
                                                    is AppResult.Error -> {
                                                        appContainer.toastManager.error(res.error.toUiText().asString(avatarContext))
                                                    }
                                                }
                                            }
                                            isUploadingAdminAvatar = false
                                        }
                                    }
                                }
                            )
                        }
                    }

                    composable<AppRoute.AdminCreateOrder> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        AdminCreateOrderScreen(
                            state = adminState,
                            onEvent = adminVm::onEvent,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<AppRoute.AdminPrices> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        AdminDailyPricesScreen(
                            state = adminState,
                            onEvent = adminVm::onEvent,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<AppRoute.AdminBrands> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        AdminBrandsScreen(
                            state = adminState,
                            onEvent = adminVm::onEvent,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<AppRoute.AdminCategories> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        AdminCategoriesScreen(
                            state = adminState,
                            onEvent = adminVm::onEvent,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<AppRoute.AdminBanners> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        AdminBannersScreen(
                            state = adminState,
                            onEvent = adminVm::onEvent,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable<AppRoute.AdminSalesAccounts> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        AdminSalesAccountsScreen(
                            state = adminState,
                            onEvent = adminVm::onEvent,
                            onNavigateBack = { navController.popBackStack() },
                            onOpenDealerPurchases = {
                                navController.navigate(AppRoute.AdminDealerPurchases) { launchSingleTop = true }
                            }
                        )
                    }

                    composable<AppRoute.AdminDealerPurchases> { backStackEntry ->
                        val adminVm = rememberAdminDashboardViewModel(
                            backStackEntry = backStackEntry,
                            navController = navController,
                            appContainer = appContainer
                        )
                        val adminState by adminVm.uiState.collectAsStateWithLifecycle()
                        AdminDealerPurchasesScreen(
                            state = adminState,
                            onEvent = adminVm::onEvent,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    if (sessionState == SessionState.RiderAuthenticated) {
        val popupOrder = incomingOrderState.currentPopupOrder
        if (popupOrder != null) {
            IncomingOrderPopupDialog(
                order = popupOrder,
                queuedCount = incomingOrderState.popupQueue.size,
                activeInProgressOrder = incomingOrderState.activeInProgressOrder,
                isSubmitting = isPopupActionSubmitting,
                onAccept = {
                    if (isPopupActionSubmitting) return@IncomingOrderPopupDialog
                    coroutineScope.launch {
                        isPopupActionSubmitting = true
                        when (val res = appContainer.orderRepository.startDelivery(popupOrder.code)) {
                            is AppResult.Success -> {
                                appContainer.incomingOrderQueueManager.markHandled(popupOrder.code)
                                if (LocationPermissionHelper.hasAnyLocation(context)) {
                                    LocationTrackingService.start(context)
                                }
                                appContainer.toastManager.success("Order ${popupOrder.code} accepted — delivery started!")
                                navController.navigate(AppRoute.OrderDetail(popupOrder.code)) {
                                    launchSingleTop = true
                                }
                            }
                            is AppResult.Error -> {
                                appContainer.toastManager.error(res.error.toUiText().asString(context))
                            }
                        }
                        isPopupActionSubmitting = false
                    }
                },
                onReject = {
                    if (isPopupActionSubmitting) return@IncomingOrderPopupDialog
                    coroutineScope.launch {
                        isPopupActionSubmitting = true
                        when (val res = appContainer.orderRepository.rejectOrder(popupOrder.code)) {
                            is AppResult.Success -> {
                                appContainer.incomingOrderQueueManager.markHandled(popupOrder.code)
                                appContainer.toastManager.info("Order ${popupOrder.code} rejected and returned to dispatch.")
                            }
                            is AppResult.Error -> {
                                appContainer.toastManager.error(res.error.toUiText().asString(context))
                            }
                        }
                        isPopupActionSubmitting = false
                    }
                },
                onMinimize = {
                    appContainer.incomingOrderQueueManager.minimize(popupOrder.code)
                    appContainer.toastManager.info(
                        "Order ${popupOrder.code} minimized to your waiting list."
                    )
                }
            )
        }
    }

    if (showNotificationsSheet) {
        NotificationsBottomSheet(
            notifications = notifications,
            onMarkAllRead = { appContainer.toastManager.markAllRead() },
            onClearAll = { appContainer.toastManager.clearHistory() },
            onDismiss = { showNotificationsSheet = false }
        )
    }

    AppToastHost(
        toastManager = appContainer.toastManager,
        modifier = Modifier.align(Alignment.TopCenter)
    )
    }
}

@Composable
private fun HeaderActionCluster(
    unreadCount: Int,
    isDarkMode: Boolean,
    onNotificationsClick: () -> Unit,
    onToggleTheme: () -> Unit,
    showAvatar: Boolean,
    userName: String?,
    avatarUrl: String?,
    onAvatarClick: () -> Unit
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Row(
            modifier = Modifier.padding(end = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderNotificationBellButton(
                unreadCount = unreadCount,
                onClick = onNotificationsClick
            )
            HeaderThemeToggleButton(
                isDarkMode = isDarkMode,
                onClick = onToggleTheme
            )
            if (showAvatar) {
                HeaderUserAvatarButton(
                    userName = userName,
                    avatarUrl = avatarUrl,
                    onClick = onAvatarClick
                )
            }
        }
    }
}

@Composable
private fun HeaderNotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 18.dp),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (unreadCount > 0) {
            BadgedBox(
                badge = {
                    Badge {
                        Text(if (unreadCount > 9) "9+" else unreadCount.toString())
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Notifications",
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            Icon(
                imageVector = Icons.Rounded.Notifications,
                contentDescription = "Notifications",
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun HeaderThemeToggleButton(
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 18.dp),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription = "Toggle Theme",
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun HeaderUserAvatarButton(
    userName: String?,
    avatarUrl: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initials = remember(userName) {
        userName
            ?.trim()
            ?.split(Regex("\\s+"))
            ?.filter { it.isNotBlank() }
            ?.take(2)
            ?.joinToString("") { it.first().uppercase() }
            ?.takeIf { it.isNotBlank() }
    }
    var imageLoaded by remember(avatarUrl) { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
        modifier = modifier.size(34.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (!imageLoaded) {
                if (initials != null) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = stringResource(R.string.nav_profile),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(avatarUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = userName ?: stringResource(R.string.nav_profile),
                    contentScale = ContentScale.Crop,
                    onSuccess = { imageLoaded = true },
                    onError = { imageLoaded = false },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }
}

@Composable
private fun rememberAdminDashboardViewModel(
    backStackEntry: androidx.navigation.NavBackStackEntry,
    navController: NavHostController,
    appContainer: AppContainer
): AdminDashboardViewModel {
    val context = LocalContext.current
    val parentEntry = remember(backStackEntry) {
        navController.getBackStackEntry<AppRoute.AdminGraph>()
    }
    val adminVm: AdminDashboardViewModel = viewModel(
        viewModelStoreOwner = parentEntry,
        factory = viewModelFactory {
            AdminDashboardViewModel(
                adminRepository = appContainer.adminRepository,
                authRepository = appContainer.authRepository,
                sessionManager = appContainer.sessionManager
            )
        }
    )
    LaunchedEffect(adminVm) {
        adminVm.effects.collect { effect ->
            when (effect) {
                is AdminDashboardEffect.ShowSuccess -> appContainer.toastManager.success(effect.message)
                is AdminDashboardEffect.ShowError -> appContainer.toastManager.error(effect.message.asString(context))
                AdminDashboardEffect.OrderCreated -> {
                    navController.popBackStack()
                }
                AdminDashboardEffect.LoggedOut -> {
                    appContainer.toastManager.info("Signed out")
                    navController.navigate(AppRoute.CustomerGraph) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }
    return adminVm
}

@Composable
private fun SessionHydrationSplash(modifier: Modifier = Modifier) {
    AppLoadingState(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        message = stringResource(R.string.app_name),
        subtitle = "Preparing your LPG delivery experience…"
    )
}
