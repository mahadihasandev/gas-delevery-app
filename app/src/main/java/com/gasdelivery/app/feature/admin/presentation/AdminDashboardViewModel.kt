package com.gasdelivery.app.feature.admin.presentation

import androidx.lifecycle.viewModelScope
import com.gasdelivery.app.core.common.base.BaseViewModel
import com.gasdelivery.app.core.common.base.UiEffect
import com.gasdelivery.app.core.common.base.UiEvent
import com.gasdelivery.app.core.common.base.UiState
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.storage.CachedAdminSession
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.admin.domain.model.AdminBannerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandItem
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandOption
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoryItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCreateOrderInput
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerLookup
import com.gasdelivery.app.feature.admin.domain.model.AdminDashboardOverview
import com.gasdelivery.app.feature.admin.domain.model.AdminDealerPurchasesPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminManualSaleInput
import com.gasdelivery.app.feature.admin.domain.model.AdminPaymentItem
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductItem
import com.gasdelivery.app.feature.admin.domain.model.AdminRecordDealerPurchaseInput
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderItem
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderOption
import com.gasdelivery.app.feature.admin.domain.model.AdminSalesAccountsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveAccountInput
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveBannerInput
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveCategoryInput
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveProductInput
import com.gasdelivery.app.feature.admin.domain.model.AdminStaffAccount
import com.gasdelivery.app.feature.admin.domain.model.AdminTrackingPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminUpdateCustomerInput
import com.gasdelivery.app.feature.admin.domain.model.AdminUpdateProfileInput
import com.gasdelivery.app.feature.admin.domain.repository.AdminRepository
import com.gasdelivery.app.feature.auth.data.dto.toCachedSession
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.order.domain.model.Order
import kotlinx.coroutines.launch

enum class AdminRidersMode {
    LIST,
    MAP
}

enum class AdminOpsSection(val permission: String, val label: String) {
    PRICES("prices.manage", "দাম (Prices)"),
    PRODUCTS("products.manage", "পণ্য (Products)"),
    PAYMENTS("payments.view", "বিকাশ (bKash)"),
    CUSTOMERS("customers.view", "কাস্টমার (Customers)")
}

data class AdminDashboardUiState(
    val admin: CachedAdminSession? = null,
    val hideAmounts: Boolean = false,

    // Overview
    val isLoadingOverview: Boolean = true,
    val overview: AdminDashboardOverview? = null,
    val overviewError: UiText? = null,

    // Orders
    val isLoadingOrders: Boolean = false,
    val orders: List<Order> = emptyList(),
    val activeRiders: List<AdminRiderOption> = emptyList(),
    val selectedOrderStatus: String = "all",
    val orderSearch: String = "",
    val ordersError: UiText? = null,
    val submittingOrderCode: String? = null,

    // Riders & Live Tracking
    val ridersMode: AdminRidersMode = AdminRidersMode.LIST,
    val isLoadingRiders: Boolean = false,
    val riders: List<AdminRiderItem> = emptyList(),
    val ridersError: UiText? = null,
    val settlingRiderId: Long? = null,
    val pinningRiderId: Long? = null,
    val isLoadingTracking: Boolean = false,
    val tracking: AdminTrackingPayload? = null,
    val trackingError: UiText? = null,

    // Ops (Prices, Products, Payments, Customers)
    val activeOpsSection: AdminOpsSection = AdminOpsSection.PRICES,
    val isLoadingProducts: Boolean = false,
    val products: List<AdminProductItem> = emptyList(),
    val brands: List<AdminBrandOption> = emptyList(),
    val productSearch: String = "",
    val productsError: UiText? = null,
    val isSavingProduct: Boolean = false,
    val togglingProductId: Long? = null,

    val isLoadingPayments: Boolean = false,
    val paymentStatusFilter: String = "pending_verification",
    val payments: List<AdminPaymentItem> = emptyList(),
    val paymentsError: UiText? = null,
    val reviewingPaymentId: Long? = null,

    val isLoadingPrices: Boolean = false,
    val prices: List<AdminPriceItem> = emptyList(),
    val priceDrafts: Map<Long, String> = emptyMap(),
    val pricesError: UiText? = null,
    val isSavingPrices: Boolean = false,

    val isLoadingCustomers: Boolean = false,
    val customers: List<AdminCustomerItem> = emptyList(),
    val customerSearch: String = "",
    val customersError: UiText? = null,

    // Account & Staff Management
    val isSavingProfile: Boolean = false,
    val isLoadingAccounts: Boolean = false,
    val accounts: List<AdminStaffAccount> = emptyList(),
    val accountRoleFilter: String = "all",
    val defaultsByRole: Map<String, List<String>> = emptyMap(),
    val allowedByRole: Map<String, List<String>> = emptyMap(),
    val permissionLabels: Map<String, String> = emptyMap(),
    val accountsError: UiText? = null,
    val isSavingAccount: Boolean = false,
    val busyAccountId: Long? = null,
    val isLoggingOut: Boolean = false,

    // Phone Order creation
    val isCreatingOrder: Boolean = false,
    val customerLookupResult: AdminCustomerLookup? = null,

    // Brands
    val isLoadingBrands: Boolean = false,
    val brandItems: List<AdminBrandItem> = emptyList(),
    val brandsError: UiText? = null,
    val busyBrandId: Long? = null,
    val isSavingBrand: Boolean = false,

    // Categories
    val isLoadingCategories: Boolean = false,
    val categoryItems: List<AdminCategoryItem> = emptyList(),
    val categoryBrands: List<AdminBrandOption> = emptyList(),
    val categoriesError: UiText? = null,
    val busyCategoryId: Long? = null,
    val isSavingCategory: Boolean = false,

    // Banners
    val isLoadingBanners: Boolean = false,
    val bannerItems: List<AdminBannerItem> = emptyList(),
    val bannersError: UiText? = null,
    val busyBannerId: Long? = null,
    val isSavingBanner: Boolean = false,

    // Sales Accounts Ledger (Today / This Month / All Time)
    val isLoadingSalesAccounts: Boolean = false,
    val salesAccounts: AdminSalesAccountsPayload? = null,
    val salesAccountsError: UiText? = null,
    val isRecordingManualSale: Boolean = false,

    // Dealer Van Purchases & Buy-vs-Sell Profit/Loss
    val isLoadingDealerPurchases: Boolean = false,
    val dealerPurchases: AdminDealerPurchasesPayload? = null,
    val dealerPurchasesError: UiText? = null,
    val isSavingDealerPurchase: Boolean = false,
    val busyDealerPurchaseId: Long? = null
) : UiState {
    fun hasPermission(permission: String): Boolean = admin?.hasPermission(permission) == true

    fun availableOpsSections(): List<AdminOpsSection> =
        AdminOpsSection.entries.filter { hasPermission(it.permission) }
}

sealed interface AdminDashboardEvent : UiEvent {
    data object ToggleHideAmounts : AdminDashboardEvent
    data object RefreshOverview : AdminDashboardEvent
    data class LoadOrders(val status: String? = null, val search: String? = null) : AdminDashboardEvent
    data class OrderSearchChanged(val query: String) : AdminDashboardEvent
    data class AssignRider(val orderCode: String, val riderId: Long) : AdminDashboardEvent
    data class CancelOrder(val orderCode: String, val reason: String) : AdminDashboardEvent

    data class SelectRidersMode(val mode: AdminRidersMode) : AdminDashboardEvent
    data object RefreshRiders : AdminDashboardEvent
    data object RefreshTracking : AdminDashboardEvent
    data class SettleRiderCash(val riderId: Long, val notes: String?) : AdminDashboardEvent
    data class SetRiderLocation(val riderId: Long, val lat: Double, val lng: Double) : AdminDashboardEvent

    data class SelectOpsSection(val section: AdminOpsSection) : AdminDashboardEvent
    data class LoadPayments(val status: String? = null) : AdminDashboardEvent
    data class VerifyPayment(val paymentId: Long) : AdminDashboardEvent
    data class RejectPayment(val paymentId: Long, val reason: String) : AdminDashboardEvent

    data object RefreshPrices : AdminDashboardEvent
    data class PriceDraftChanged(val productId: Long, val text: String) : AdminDashboardEvent
    data object SaveAllPrices : AdminDashboardEvent

    data class ProductSearchChanged(val query: String) : AdminDashboardEvent
    data object RefreshProducts : AdminDashboardEvent
    data class CreateProduct(val input: AdminSaveProductInput) : AdminDashboardEvent
    data class UpdateProduct(val productId: Long, val input: AdminSaveProductInput) : AdminDashboardEvent
    data class ToggleProduct(val productId: Long) : AdminDashboardEvent

    data class CustomerSearchChanged(val query: String) : AdminDashboardEvent
    data object RefreshCustomers : AdminDashboardEvent

    data class UpdateOwnProfile(val input: AdminUpdateProfileInput) : AdminDashboardEvent
    data class LoadAccounts(val role: String? = null) : AdminDashboardEvent
    data class CreateAccount(val input: AdminSaveAccountInput) : AdminDashboardEvent
    data class UpdateAccount(val accountId: Long, val input: AdminSaveAccountInput) : AdminDashboardEvent
    data class ToggleAccount(val accountId: Long) : AdminDashboardEvent
    data class DeleteAccount(val accountId: Long) : AdminDashboardEvent

    data class LookupCustomerByPhone(val phone: String) : AdminDashboardEvent
    data object ClearCustomerLookup : AdminDashboardEvent
    data class CreatePhoneOrder(val input: AdminCreateOrderInput) : AdminDashboardEvent
    data class UpdateCustomer(val customerId: Long, val input: AdminUpdateCustomerInput) : AdminDashboardEvent

    data object RefreshBrands : AdminDashboardEvent
    data class CreateBrand(val name: String) : AdminDashboardEvent
    data class RenameBrand(val brandId: Long, val name: String) : AdminDashboardEvent
    data class ToggleBrand(val brandId: Long) : AdminDashboardEvent
    data class DeleteBrand(val brandId: Long) : AdminDashboardEvent

    data object RefreshCategories : AdminDashboardEvent
    data class CreateCategory(val input: AdminSaveCategoryInput) : AdminDashboardEvent
    data class UpdateCategory(val categoryId: Long, val input: AdminSaveCategoryInput) : AdminDashboardEvent
    data class ToggleCategory(val categoryId: Long) : AdminDashboardEvent
    data class DeleteCategory(val categoryId: Long) : AdminDashboardEvent

    data object RefreshBanners : AdminDashboardEvent
    data class CreateBanner(val input: AdminSaveBannerInput) : AdminDashboardEvent
    data class ToggleBanner(val bannerId: Long) : AdminDashboardEvent
    data class DeleteBanner(val bannerId: Long) : AdminDashboardEvent

    data object RefreshSalesAccounts : AdminDashboardEvent
    data class RecordManualSale(val input: AdminManualSaleInput) : AdminDashboardEvent

    data object RefreshDealerPurchases : AdminDashboardEvent
    data class RecordDealerPurchase(val input: AdminRecordDealerPurchaseInput) : AdminDashboardEvent
    data class PayDealerPurchaseDue(val purchaseId: Long, val amount: Double? = null) : AdminDashboardEvent
    data class DeleteDealerPurchase(val purchaseId: Long) : AdminDashboardEvent

    data object Logout : AdminDashboardEvent
}

sealed interface AdminDashboardEffect : UiEffect {
    data class ShowSuccess(val message: String) : AdminDashboardEffect
    data class ShowError(val message: UiText) : AdminDashboardEffect
    data object OrderCreated : AdminDashboardEffect
    data object LoggedOut : AdminDashboardEffect
}

class AdminDashboardViewModel(
    private val adminRepository: AdminRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : BaseViewModel<AdminDashboardUiState, AdminDashboardEvent, AdminDashboardEffect>(
    run {
        val initialAdmin = sessionManager.cachedAdmin.value
        val initialOps = initialAdmin?.let { c ->
            AdminOpsSection.entries.firstOrNull { c.hasPermission(it.permission) }
        } ?: AdminOpsSection.PRICES
        AdminDashboardUiState(admin = initialAdmin, activeOpsSection = initialOps)
    }
) {

    init {
        viewModelScope.launch {
            sessionManager.cachedAdmin.collect { cached ->
                applyAdminSession(cached)
            }
        }
        launchSafe {
            authRepository.refreshAdminProfile()
            applyAdminSession(sessionManager.cachedAdmin.value)
            refreshOverview()
        }
    }

    private fun applyAdminSession(cached: CachedAdminSession?) {
        updateState {
            val available = cached?.let { c ->
                AdminOpsSection.entries.filter { c.hasPermission(it.permission) }
            }.orEmpty()
            val nextSection = if (available.contains(activeOpsSection)) {
                activeOpsSection
            } else {
                available.firstOrNull() ?: activeOpsSection
            }
            copy(admin = cached, activeOpsSection = nextSection)
        }
    }

    private fun hasPerm(permission: String): Boolean =
        sessionManager.cachedAdmin.value?.hasPermission(permission)
            ?: currentState.hasPermission(permission)

    override fun onEvent(event: AdminDashboardEvent) {
        when (event) {
            AdminDashboardEvent.ToggleHideAmounts -> updateState { copy(hideAmounts = !hideAmounts) }
            AdminDashboardEvent.RefreshOverview -> refreshOverview()
            is AdminDashboardEvent.LoadOrders -> loadOrders(
                status = event.status ?: currentState.selectedOrderStatus,
                search = event.search ?: currentState.orderSearch
            )
            is AdminDashboardEvent.OrderSearchChanged -> updateState { copy(orderSearch = event.query) }
            is AdminDashboardEvent.AssignRider -> assignRider(event.orderCode, event.riderId)
            is AdminDashboardEvent.CancelOrder -> cancelOrder(event.orderCode, event.reason)

            is AdminDashboardEvent.SelectRidersMode -> {
                updateState { copy(ridersMode = event.mode) }
                when (event.mode) {
                    AdminRidersMode.LIST -> refreshRiders()
                    AdminRidersMode.MAP -> refreshTracking()
                }
            }
            AdminDashboardEvent.RefreshRiders -> refreshRiders()
            AdminDashboardEvent.RefreshTracking -> refreshTracking()
            is AdminDashboardEvent.SettleRiderCash -> settleCash(event.riderId, event.notes)
            is AdminDashboardEvent.SetRiderLocation -> setRiderLocation(event.riderId, event.lat, event.lng)

            is AdminDashboardEvent.SelectOpsSection -> {
                updateState { copy(activeOpsSection = event.section) }
                when (event.section) {
                    AdminOpsSection.PRODUCTS -> refreshProducts()
                    AdminOpsSection.PAYMENTS -> loadPayments(currentState.paymentStatusFilter)
                    AdminOpsSection.PRICES -> refreshPrices()
                    AdminOpsSection.CUSTOMERS -> refreshCustomers()
                }
            }
            is AdminDashboardEvent.LoadPayments -> loadPayments(event.status ?: currentState.paymentStatusFilter)
            is AdminDashboardEvent.VerifyPayment -> verifyPayment(event.paymentId)
            is AdminDashboardEvent.RejectPayment -> rejectPayment(event.paymentId, event.reason)

            AdminDashboardEvent.RefreshPrices -> refreshPrices()
            is AdminDashboardEvent.PriceDraftChanged -> updateState {
                copy(priceDrafts = priceDrafts + (event.productId to event.text))
            }
            AdminDashboardEvent.SaveAllPrices -> saveAllPrices()

            is AdminDashboardEvent.ProductSearchChanged -> updateState { copy(productSearch = event.query) }
            AdminDashboardEvent.RefreshProducts -> refreshProducts()
            is AdminDashboardEvent.CreateProduct -> createProduct(event.input)
            is AdminDashboardEvent.UpdateProduct -> updateProduct(event.productId, event.input)
            is AdminDashboardEvent.ToggleProduct -> toggleProduct(event.productId)

            is AdminDashboardEvent.CustomerSearchChanged -> updateState { copy(customerSearch = event.query) }
            AdminDashboardEvent.RefreshCustomers -> refreshCustomers()

            is AdminDashboardEvent.UpdateOwnProfile -> updateOwnProfile(event.input)
            is AdminDashboardEvent.LoadAccounts -> loadAccounts(event.role ?: currentState.accountRoleFilter)
            is AdminDashboardEvent.CreateAccount -> createAccount(event.input)
            is AdminDashboardEvent.UpdateAccount -> updateAccount(event.accountId, event.input)
            is AdminDashboardEvent.ToggleAccount -> toggleAccount(event.accountId)
            is AdminDashboardEvent.DeleteAccount -> deleteAccount(event.accountId)

            is AdminDashboardEvent.LookupCustomerByPhone -> lookupCustomer(event.phone)
            AdminDashboardEvent.ClearCustomerLookup -> updateState { copy(customerLookupResult = null) }
            is AdminDashboardEvent.CreatePhoneOrder -> createPhoneOrder(event.input)
            is AdminDashboardEvent.UpdateCustomer -> updateCustomer(event.customerId, event.input)

            AdminDashboardEvent.RefreshBrands -> refreshBrands()
            is AdminDashboardEvent.CreateBrand -> createBrand(event.name)
            is AdminDashboardEvent.RenameBrand -> renameBrand(event.brandId, event.name)
            is AdminDashboardEvent.ToggleBrand -> toggleBrand(event.brandId)
            is AdminDashboardEvent.DeleteBrand -> deleteBrand(event.brandId)

            AdminDashboardEvent.RefreshCategories -> refreshCategories()
            is AdminDashboardEvent.CreateCategory -> createCategory(event.input)
            is AdminDashboardEvent.UpdateCategory -> updateCategory(event.categoryId, event.input)
            is AdminDashboardEvent.ToggleCategory -> toggleCategory(event.categoryId)
            is AdminDashboardEvent.DeleteCategory -> deleteCategory(event.categoryId)

            AdminDashboardEvent.RefreshBanners -> refreshBanners()
            is AdminDashboardEvent.CreateBanner -> createBanner(event.input)
            is AdminDashboardEvent.ToggleBanner -> toggleBanner(event.bannerId)
            is AdminDashboardEvent.DeleteBanner -> deleteBanner(event.bannerId)

            AdminDashboardEvent.RefreshSalesAccounts -> refreshSalesAccounts()
            is AdminDashboardEvent.RecordManualSale -> recordManualSale(event.input)

            AdminDashboardEvent.RefreshDealerPurchases -> refreshDealerPurchases()
            is AdminDashboardEvent.RecordDealerPurchase -> recordDealerPurchase(event.input)
            is AdminDashboardEvent.PayDealerPurchaseDue -> payDealerPurchaseDue(event.purchaseId, event.amount)
            is AdminDashboardEvent.DeleteDealerPurchase -> deleteDealerPurchase(event.purchaseId)

            AdminDashboardEvent.Logout -> logout()
        }
    }

    private fun refreshOverview() {
        if (!hasPerm("dashboard.view")) {
            updateState { copy(isLoadingOverview = false, overviewError = null) }
            return
        }
        executeResult(
            call = { adminRepository.getOverview() },
            onStart = { updateState { copy(isLoadingOverview = overview == null, overviewError = null) } },
            onSuccess = { data ->
                updateState { copy(isLoadingOverview = false, overview = data, overviewError = null) }
            },
            onError = { err ->
                updateState { copy(isLoadingOverview = false, overviewError = err.toUiText()) }
            }
        )
    }

    private fun loadOrders(status: String, search: String) {
        if (!hasPerm("orders.view")) {
            updateState { copy(isLoadingOrders = false, ordersError = null) }
            return
        }
        updateState { copy(selectedOrderStatus = status, orderSearch = search) }
        executeResult(
            call = { adminRepository.getOrders(status = status, search = search.takeIf { it.isNotBlank() }) },
            onStart = { updateState { copy(isLoadingOrders = true, ordersError = null) } },
            onSuccess = { payload ->
                updateState {
                    copy(
                        isLoadingOrders = false,
                        orders = payload.orders,
                        activeRiders = payload.activeRiders,
                        ordersError = null
                    )
                }
            },
            onError = { err ->
                updateState { copy(isLoadingOrders = false, ordersError = err.toUiText()) }
            }
        )
    }

    private fun assignRider(orderCode: String, riderId: Long) {
        executeResult(
            call = { adminRepository.assignOrder(orderCode, riderId) },
            onStart = { updateState { copy(submittingOrderCode = orderCode) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        submittingOrderCode = null,
                        orders = orders.map { if (it.code == updated.code) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("Order ${updated.code} assigned to ${updated.rider?.name ?: "rider"}"))
                loadOrders(currentState.selectedOrderStatus, currentState.orderSearch)
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(submittingOrderCode = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun cancelOrder(orderCode: String, reason: String) {
        executeResult(
            call = { adminRepository.cancelOrder(orderCode, reason) },
            onStart = { updateState { copy(submittingOrderCode = orderCode) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        submittingOrderCode = null,
                        orders = orders.map { if (it.code == updated.code) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("Order ${updated.code} cancelled"))
                loadOrders(currentState.selectedOrderStatus, currentState.orderSearch)
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(submittingOrderCode = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshRiders() {
        if (!hasPerm("riders.view")) {
            updateState { copy(isLoadingRiders = false, ridersError = null) }
            return
        }
        executeResult(
            call = { adminRepository.getRiders() },
            onStart = { updateState { copy(isLoadingRiders = riders.isEmpty(), ridersError = null) } },
            onSuccess = { list ->
                updateState { copy(isLoadingRiders = false, riders = list, ridersError = null) }
            },
            onError = { err ->
                updateState { copy(isLoadingRiders = false, ridersError = err.toUiText()) }
            }
        )
    }

    private fun refreshTracking() {
        if (!hasPerm("tracking.view")) {
            updateState { copy(isLoadingTracking = false, trackingError = null) }
            return
        }
        executeResult(
            call = { adminRepository.getTracking() },
            onStart = { updateState { copy(isLoadingTracking = tracking == null, trackingError = null) } },
            onSuccess = { payload ->
                updateState { copy(isLoadingTracking = false, tracking = payload, trackingError = null) }
            },
            onError = { err ->
                updateState { copy(isLoadingTracking = false, trackingError = err.toUiText()) }
            }
        )
    }

    private fun settleCash(riderId: Long, notes: String?) {
        executeResult(
            call = { adminRepository.settleRiderCash(riderId, notes) },
            onStart = { updateState { copy(settlingRiderId = riderId) } },
            onSuccess = { msg ->
                updateState { copy(settlingRiderId = null) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshRiders()
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(settlingRiderId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun loadPayments(status: String) {
        if (!hasPerm("payments.view")) {
            updateState { copy(isLoadingPayments = false, paymentsError = null) }
            return
        }
        updateState { copy(paymentStatusFilter = status) }
        executeResult(
            call = { adminRepository.getPayments(status = status) },
            onStart = { updateState { copy(isLoadingPayments = true, paymentsError = null) } },
            onSuccess = { list ->
                updateState { copy(isLoadingPayments = false, payments = list, paymentsError = null) }
            },
            onError = { err ->
                updateState { copy(isLoadingPayments = false, paymentsError = err.toUiText()) }
            }
        )
    }

    private fun verifyPayment(paymentId: Long) {
        executeResult(
            call = { adminRepository.verifyPayment(paymentId) },
            onStart = { updateState { copy(reviewingPaymentId = paymentId) } },
            onSuccess = { msg ->
                updateState { copy(reviewingPaymentId = null) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                loadPayments(currentState.paymentStatusFilter)
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(reviewingPaymentId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun rejectPayment(paymentId: Long, reason: String) {
        executeResult(
            call = { adminRepository.rejectPayment(paymentId, reason) },
            onStart = { updateState { copy(reviewingPaymentId = paymentId) } },
            onSuccess = { msg ->
                updateState { copy(reviewingPaymentId = null) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                loadPayments(currentState.paymentStatusFilter)
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(reviewingPaymentId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshPrices() {
        if (!hasPerm("prices.manage")) {
            updateState { copy(isLoadingPrices = false, pricesError = null) }
            return
        }
        executeResult(
            call = { adminRepository.getPrices() },
            onStart = { updateState { copy(isLoadingPrices = prices.isEmpty(), pricesError = null) } },
            onSuccess = { list ->
                updateState {
                    copy(
                        isLoadingPrices = false,
                        prices = list,
                        priceDrafts = list.associate { it.id to Formatters.formatInputAmount(it.currentPrice) },
                        pricesError = null
                    )
                }
            },
            onError = { err ->
                updateState { copy(isLoadingPrices = false, pricesError = err.toUiText()) }
            }
        )
    }

    private fun saveAllPrices() {
        val state = currentState
        if (state.isSavingPrices || state.prices.isEmpty()) return

        val changed = mutableMapOf<Long, Double>()
        val allParsed = mutableMapOf<Long, Double>()
        for (item in state.prices) {
            val raw = state.priceDrafts[item.id]?.trim().orEmpty()
            val value = raw.toDoubleOrNull()
            if (value == null || value <= 0.0) {
                sendEffect(AdminDashboardEffect.ShowError(UiText.Dynamic("Invalid price for ${item.name}")))
                return
            }
            allParsed[item.id] = value
            if (kotlin.math.abs(value - item.currentPrice) > 0.001 || item.isStale) {
                changed[item.id] = value
            }
        }

        val payload = if (changed.isNotEmpty()) changed else allParsed

        executeResult(
            call = { adminRepository.updatePrices(payload) },
            onStart = { updateState { copy(isSavingPrices = true) } },
            onSuccess = { msg ->
                updateState { copy(isSavingPrices = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshPrices()
                refreshProducts()
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(isSavingPrices = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshProducts() {
        if (!hasPerm("products.manage")) {
            updateState { copy(isLoadingProducts = false, productsError = null) }
            return
        }
        val query = currentState.productSearch.trim().takeIf { it.isNotBlank() }
        executeResult(
            call = { adminRepository.getProducts(search = query) },
            onStart = { updateState { copy(isLoadingProducts = true, productsError = null) } },
            onSuccess = { payload ->
                updateState {
                    copy(
                        isLoadingProducts = false,
                        products = payload.products,
                        brands = payload.brands,
                        productsError = null
                    )
                }
            },
            onError = { err ->
                updateState { copy(isLoadingProducts = false, productsError = err.toUiText()) }
            }
        )
    }

    private fun createProduct(input: AdminSaveProductInput) {
        if (currentState.isSavingProduct) return
        executeResult(
            call = { adminRepository.createProduct(input) },
            onStart = { updateState { copy(isSavingProduct = true) } },
            onSuccess = { created ->
                updateState {
                    copy(
                        isSavingProduct = false,
                        products = listOf(created) + products
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("পণ্য যোগ হয়েছে: ${created.name}"))
                refreshPrices()
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(isSavingProduct = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun updateProduct(productId: Long, input: AdminSaveProductInput) {
        if (currentState.isSavingProduct) return
        executeResult(
            call = { adminRepository.updateProduct(productId, input) },
            onStart = { updateState { copy(isSavingProduct = true) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        isSavingProduct = false,
                        products = products.map { if (it.id == updated.id) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("পণ্য আপডেট হয়েছে: ${updated.name}"))
                refreshPrices()
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(isSavingProduct = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun toggleProduct(productId: Long) {
        if (currentState.togglingProductId != null) return
        executeResult(
            call = { adminRepository.toggleProduct(productId) },
            onStart = { updateState { copy(togglingProductId = productId) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        togglingProductId = null,
                        products = products.map { if (it.id == updated.id) updated else it }
                    )
                }
                val label = if (updated.isActive) "সক্রিয় করা হয়েছে" else "নিষ্ক্রিয় করা হয়েছে"
                sendEffect(AdminDashboardEffect.ShowSuccess("${updated.name} $label"))
                refreshPrices()
            },
            onError = { err ->
                updateState { copy(togglingProductId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshCustomers() {
        if (!hasPerm("customers.view")) {
            updateState { copy(isLoadingCustomers = false, customersError = null) }
            return
        }
        val query = currentState.customerSearch.trim().takeIf { it.isNotBlank() }
        executeResult(
            call = { adminRepository.getCustomers(search = query) },
            onStart = { updateState { copy(isLoadingCustomers = true, customersError = null) } },
            onSuccess = { list ->
                updateState { copy(isLoadingCustomers = false, customers = list, customersError = null) }
            },
            onError = { err ->
                updateState { copy(isLoadingCustomers = false, customersError = err.toUiText()) }
            }
        )
    }

    private fun updateOwnProfile(input: AdminUpdateProfileInput) {
        if (currentState.isSavingProfile) return
        executeResult(
            call = { adminRepository.updateOwnProfile(input) },
            onStart = { updateState { copy(isSavingProfile = true) } },
            onSuccess = { profile ->
                launchSafe {
                    sessionManager.updateAdmin(profile.toCachedSession())
                }
                updateState { copy(isSavingProfile = false) }
                val msg = if (!input.newPassword.isNullOrBlank()) {
                    "প্রোফাইল ও পাসওয়ার্ড আপডেট হয়েছে!"
                } else {
                    "প্রোফাইল আপডেট হয়েছে!"
                }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                if (hasPerm("employees.manage")) {
                    loadAccounts(currentState.accountRoleFilter)
                }
            },
            onError = { err ->
                updateState { copy(isSavingProfile = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun loadAccounts(role: String) {
        if (!hasPerm("employees.manage")) {
            updateState { copy(isLoadingAccounts = false, accountsError = null) }
            return
        }
        updateState { copy(accountRoleFilter = role) }
        executeResult(
            call = { adminRepository.getAccounts(role = role) },
            onStart = { updateState { copy(isLoadingAccounts = true, accountsError = null) } },
            onSuccess = { payload ->
                updateState {
                    copy(
                        isLoadingAccounts = false,
                        accounts = payload.accounts,
                        defaultsByRole = payload.defaultsByRole,
                        allowedByRole = payload.allowedByRole,
                        permissionLabels = payload.permissionLabels,
                        accountsError = null
                    )
                }
            },
            onError = { err ->
                updateState { copy(isLoadingAccounts = false, accountsError = err.toUiText()) }
            }
        )
    }

    private fun createAccount(input: AdminSaveAccountInput) {
        if (currentState.isSavingAccount) return
        executeResult(
            call = { adminRepository.createAccount(input) },
            onStart = { updateState { copy(isSavingAccount = true) } },
            onSuccess = { created ->
                updateState { copy(isSavingAccount = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess("${created.roleLabel} অ্যাকাউন্ট তৈরি হয়েছে: ${created.name}"))
                loadAccounts(currentState.accountRoleFilter)
                refreshOverview()
                refreshRiders()
            },
            onError = { err ->
                updateState { copy(isSavingAccount = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun updateAccount(accountId: Long, input: AdminSaveAccountInput) {
        if (currentState.isSavingAccount) return
        executeResult(
            call = { adminRepository.updateAccount(accountId, input) },
            onStart = { updateState { copy(isSavingAccount = true) } },
            onSuccess = { updated ->
                updateState { copy(isSavingAccount = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess("${updated.name} আপডেট হয়েছে!"))
                loadAccounts(currentState.accountRoleFilter)
                refreshRiders()
            },
            onError = { err ->
                updateState { copy(isSavingAccount = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun toggleAccount(accountId: Long) {
        if (currentState.busyAccountId != null) return
        executeResult(
            call = { adminRepository.toggleAccount(accountId) },
            onStart = { updateState { copy(busyAccountId = accountId) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        busyAccountId = null,
                        accounts = accounts.map { if (it.id == updated.id) updated else it }
                    )
                }
                val status = if (updated.isActive) "সক্রিয় করা হয়েছে" else "বন্ধ করা হয়েছে"
                sendEffect(AdminDashboardEffect.ShowSuccess("${updated.name} $status"))
                refreshRiders()
            },
            onError = { err ->
                updateState { copy(busyAccountId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun deleteAccount(accountId: Long) {
        if (currentState.busyAccountId != null) return
        executeResult(
            call = { adminRepository.deleteAccount(accountId) },
            onStart = { updateState { copy(busyAccountId = accountId) } },
            onSuccess = { msg ->
                updateState {
                    copy(
                        busyAccountId = null,
                        accounts = accounts.filterNot { it.id == accountId }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshOverview()
                refreshRiders()
            },
            onError = { err ->
                updateState { copy(busyAccountId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun lookupCustomer(phone: String) {
        val clean = phone.filter { it.isDigit() }
        if (clean.length < 7) {
            updateState { copy(customerLookupResult = null) }
            return
        }
        executeResult(
            call = { adminRepository.lookupCustomer(clean) },
            onStart = {},
            onSuccess = { found -> updateState { copy(customerLookupResult = found) } },
            onError = {}
        )
    }

    private fun createPhoneOrder(input: AdminCreateOrderInput) {
        if (currentState.isCreatingOrder) return
        executeResult(
            call = { adminRepository.createOrder(input) },
            onStart = { updateState { copy(isCreatingOrder = true) } },
            onSuccess = { order ->
                updateState { copy(isCreatingOrder = false, customerLookupResult = null) }
                sendEffect(AdminDashboardEffect.ShowSuccess("নতুন অর্ডার তৈরি হয়েছে: ${order.code}"))
                sendEffect(AdminDashboardEffect.OrderCreated)
                loadOrders(currentState.selectedOrderStatus, currentState.orderSearch)
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(isCreatingOrder = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun updateCustomer(customerId: Long, input: AdminUpdateCustomerInput) {
        executeResult(
            call = { adminRepository.updateCustomer(customerId, input) },
            onStart = {},
            onSuccess = { msg ->
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshCustomers()
            },
            onError = { err -> sendEffect(AdminDashboardEffect.ShowError(err.toUiText())) }
        )
    }

    private fun refreshBrands() {
        if (!hasPerm("brands.manage")) return
        executeResult(
            call = { adminRepository.getBrands() },
            onStart = { updateState { copy(isLoadingBrands = brandItems.isEmpty(), brandsError = null) } },
            onSuccess = { list -> updateState { copy(isLoadingBrands = false, brandItems = list, brandsError = null) } },
            onError = { err -> updateState { copy(isLoadingBrands = false, brandsError = err.toUiText()) } }
        )
    }

    private fun createBrand(name: String) {
        if (currentState.isSavingBrand) return
        executeResult(
            call = { adminRepository.createBrand(name) },
            onStart = { updateState { copy(isSavingBrand = true) } },
            onSuccess = { created ->
                updateState { copy(isSavingBrand = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess("ব্র্যান্ড যোগ হয়েছে: ${created.name}"))
                refreshBrands()
            },
            onError = { err ->
                updateState { copy(isSavingBrand = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun renameBrand(brandId: Long, name: String) {
        if (currentState.isSavingBrand) return
        executeResult(
            call = { adminRepository.renameBrand(brandId, name) },
            onStart = { updateState { copy(isSavingBrand = true) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        isSavingBrand = false,
                        brandItems = brandItems.map { if (it.id == updated.id) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("ব্র্যান্ড আপডেট হয়েছে: ${updated.name}"))
            },
            onError = { err ->
                updateState { copy(isSavingBrand = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun toggleBrand(brandId: Long) {
        if (currentState.busyBrandId != null) return
        executeResult(
            call = { adminRepository.toggleBrand(brandId) },
            onStart = { updateState { copy(busyBrandId = brandId) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        busyBrandId = null,
                        brandItems = brandItems.map { if (it.id == updated.id) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("${updated.name} ${if (updated.isActive) "সক্রিয়" else "বন্ধ"} করা হয়েছে"))
            },
            onError = { err ->
                updateState { copy(busyBrandId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun deleteBrand(brandId: Long) {
        if (currentState.busyBrandId != null) return
        executeResult(
            call = { adminRepository.deleteBrand(brandId) },
            onStart = { updateState { copy(busyBrandId = brandId) } },
            onSuccess = { msg ->
                updateState { copy(busyBrandId = null, brandItems = brandItems.filterNot { it.id == brandId }) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
            },
            onError = { err ->
                updateState { copy(busyBrandId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshCategories() {
        if (!hasPerm("categories.manage")) return
        executeResult(
            call = { adminRepository.getCategories() },
            onStart = { updateState { copy(isLoadingCategories = categoryItems.isEmpty(), categoriesError = null) } },
            onSuccess = { payload ->
                updateState {
                    copy(
                        isLoadingCategories = false,
                        categoryItems = payload.categories,
                        categoryBrands = payload.brands,
                        categoriesError = null
                    )
                }
            },
            onError = { err -> updateState { copy(isLoadingCategories = false, categoriesError = err.toUiText()) } }
        )
    }

    private fun createCategory(input: AdminSaveCategoryInput) {
        if (currentState.isSavingCategory) return
        executeResult(
            call = { adminRepository.createCategory(input) },
            onStart = { updateState { copy(isSavingCategory = true) } },
            onSuccess = { created ->
                updateState { copy(isSavingCategory = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess("ক্যাটাগরি যোগ হয়েছে: ${created.name}"))
                refreshCategories()
            },
            onError = { err ->
                updateState { copy(isSavingCategory = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun updateCategory(categoryId: Long, input: AdminSaveCategoryInput) {
        if (currentState.isSavingCategory) return
        executeResult(
            call = { adminRepository.updateCategory(categoryId, input) },
            onStart = { updateState { copy(isSavingCategory = true) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        isSavingCategory = false,
                        categoryItems = categoryItems.map { if (it.id == updated.id) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("ক্যাটাগরি আপডেট হয়েছে: ${updated.name}"))
            },
            onError = { err ->
                updateState { copy(isSavingCategory = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun toggleCategory(categoryId: Long) {
        if (currentState.busyCategoryId != null) return
        executeResult(
            call = { adminRepository.toggleCategory(categoryId) },
            onStart = { updateState { copy(busyCategoryId = categoryId) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        busyCategoryId = null,
                        categoryItems = categoryItems.map { if (it.id == updated.id) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess("${updated.name} ${if (updated.isActive) "সক্রিয়" else "লুকানো"} হয়েছে"))
            },
            onError = { err ->
                updateState { copy(busyCategoryId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun deleteCategory(categoryId: Long) {
        if (currentState.busyCategoryId != null) return
        executeResult(
            call = { adminRepository.deleteCategory(categoryId) },
            onStart = { updateState { copy(busyCategoryId = categoryId) } },
            onSuccess = { msg ->
                updateState { copy(busyCategoryId = null, categoryItems = categoryItems.filterNot { it.id == categoryId }) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
            },
            onError = { err ->
                updateState { copy(busyCategoryId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshBanners() {
        if (!hasPerm("banners.manage")) return
        executeResult(
            call = { adminRepository.getBanners() },
            onStart = { updateState { copy(isLoadingBanners = bannerItems.isEmpty(), bannersError = null) } },
            onSuccess = { list -> updateState { copy(isLoadingBanners = false, bannerItems = list, bannersError = null) } },
            onError = { err -> updateState { copy(isLoadingBanners = false, bannersError = err.toUiText()) } }
        )
    }

    private fun createBanner(input: AdminSaveBannerInput) {
        if (currentState.isSavingBanner) return
        executeResult(
            call = { adminRepository.createBanner(input) },
            onStart = { updateState { copy(isSavingBanner = true) } },
            onSuccess = { created ->
                updateState { copy(isSavingBanner = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess("ব্যানার পাবলিশ হয়েছে: ${created.title}"))
                refreshBanners()
            },
            onError = { err ->
                updateState { copy(isSavingBanner = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun toggleBanner(bannerId: Long) {
        if (currentState.busyBannerId != null) return
        executeResult(
            call = { adminRepository.toggleBanner(bannerId) },
            onStart = { updateState { copy(busyBannerId = bannerId) } },
            onSuccess = { updated ->
                updateState {
                    copy(
                        busyBannerId = null,
                        bannerItems = bannerItems.map { if (it.id == updated.id) updated else it }
                    )
                }
                sendEffect(AdminDashboardEffect.ShowSuccess(if (updated.isActive) "ব্যানার চালু হয়েছে" else "ব্যানার লুকানো হয়েছে"))
            },
            onError = { err ->
                updateState { copy(busyBannerId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun deleteBanner(bannerId: Long) {
        if (currentState.busyBannerId != null) return
        executeResult(
            call = { adminRepository.deleteBanner(bannerId) },
            onStart = { updateState { copy(busyBannerId = bannerId) } },
            onSuccess = { msg ->
                updateState { copy(busyBannerId = null, bannerItems = bannerItems.filterNot { it.id == bannerId }) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
            },
            onError = { err ->
                updateState { copy(busyBannerId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun setRiderLocation(riderId: Long, lat: Double, lng: Double) {
        if (currentState.pinningRiderId != null) return
        executeResult(
            call = { adminRepository.setRiderLocation(riderId, lat, lng) },
            onStart = { updateState { copy(pinningRiderId = riderId) } },
            onSuccess = { msg ->
                updateState { copy(pinningRiderId = null) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshRiders()
                refreshTracking()
                loadOrders(currentState.selectedOrderStatus, currentState.orderSearch)
            },
            onError = { err ->
                updateState { copy(pinningRiderId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshSalesAccounts() {
        if (!hasPerm("dashboard.view")) return
        executeResult(
            call = { adminRepository.getSalesAccounts() },
            onStart = {
                updateState {
                    copy(isLoadingSalesAccounts = salesAccounts == null, salesAccountsError = null)
                }
            },
            onSuccess = { payload ->
                updateState {
                    copy(
                        isLoadingSalesAccounts = false,
                        salesAccounts = payload,
                        salesAccountsError = null
                    )
                }
            },
            onError = { err ->
                updateState { copy(isLoadingSalesAccounts = false, salesAccountsError = err.toUiText()) }
            }
        )
    }

    private fun recordManualSale(input: AdminManualSaleInput) {
        if (currentState.isRecordingManualSale) return
        executeResult(
            call = { adminRepository.recordManualSale(input) },
            onStart = { updateState { copy(isRecordingManualSale = true) } },
            onSuccess = { msg ->
                updateState { copy(isRecordingManualSale = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshSalesAccounts()
                refreshDealerPurchases()
                refreshOverview()
            },
            onError = { err ->
                updateState { copy(isRecordingManualSale = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun refreshDealerPurchases() {
        if (!hasPerm("dashboard.view")) return
        executeResult(
            call = { adminRepository.getDealerPurchases() },
            onStart = {
                updateState {
                    copy(
                        isLoadingDealerPurchases = dealerPurchases == null,
                        dealerPurchasesError = null
                    )
                }
            },
            onSuccess = { payload ->
                updateState {
                    copy(
                        isLoadingDealerPurchases = false,
                        dealerPurchases = payload,
                        dealerPurchasesError = null
                    )
                }
            },
            onError = { err ->
                updateState {
                    copy(
                        isLoadingDealerPurchases = false,
                        dealerPurchasesError = err.toUiText()
                    )
                }
            }
        )
    }

    private fun recordDealerPurchase(input: AdminRecordDealerPurchaseInput) {
        if (currentState.isSavingDealerPurchase) return
        executeResult(
            call = { adminRepository.recordDealerPurchase(input) },
            onStart = { updateState { copy(isSavingDealerPurchase = true) } },
            onSuccess = { msg ->
                updateState { copy(isSavingDealerPurchase = false) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshDealerPurchases()
            },
            onError = { err ->
                updateState { copy(isSavingDealerPurchase = false) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun payDealerPurchaseDue(purchaseId: Long, amount: Double?) {
        if (currentState.busyDealerPurchaseId != null) return
        executeResult(
            call = { adminRepository.payDealerPurchaseDue(purchaseId, amount) },
            onStart = { updateState { copy(busyDealerPurchaseId = purchaseId) } },
            onSuccess = { msg ->
                updateState { copy(busyDealerPurchaseId = null) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshDealerPurchases()
            },
            onError = { err ->
                updateState { copy(busyDealerPurchaseId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun deleteDealerPurchase(purchaseId: Long) {
        if (currentState.busyDealerPurchaseId != null) return
        executeResult(
            call = { adminRepository.deleteDealerPurchase(purchaseId) },
            onStart = { updateState { copy(busyDealerPurchaseId = purchaseId) } },
            onSuccess = { msg ->
                updateState { copy(busyDealerPurchaseId = null) }
                sendEffect(AdminDashboardEffect.ShowSuccess(msg))
                refreshDealerPurchases()
            },
            onError = { err ->
                updateState { copy(busyDealerPurchaseId = null) }
                sendEffect(AdminDashboardEffect.ShowError(err.toUiText()))
            }
        )
    }

    private fun logout() {
        if (currentState.isLoggingOut) return
        launchSafe {
            updateState { copy(isLoggingOut = true) }
            authRepository.logoutAdmin()
            updateState { copy(isLoggingOut = false) }
            sendEffect(AdminDashboardEffect.LoggedOut)
        }
    }
}
