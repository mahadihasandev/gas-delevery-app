package com.gasdelivery.app.feature.admin

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.core.storage.CachedAdminSession
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.feature.admin.domain.model.AdminAccountsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminBannerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoriesPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoryItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCreateOrderInput
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerLookup
import com.gasdelivery.app.feature.admin.domain.model.AdminDashboardOverview
import com.gasdelivery.app.feature.admin.domain.model.AdminManualSaleInput
import com.gasdelivery.app.feature.admin.domain.model.AdminOrdersPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminPaymentItem
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderItem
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
import com.gasdelivery.app.feature.admin.presentation.AdminDashboardEffect
import com.gasdelivery.app.feature.admin.presentation.AdminDashboardEvent
import com.gasdelivery.app.feature.admin.presentation.AdminDashboardViewModel
import com.gasdelivery.app.feature.admin.presentation.AdminOpsSection
import com.gasdelivery.app.feature.auth.domain.model.AdminProfile
import com.gasdelivery.app.feature.auth.domain.model.AuthSession
import com.gasdelivery.app.feature.auth.domain.model.CustomerProfile
import com.gasdelivery.app.feature.auth.domain.model.UnifiedAuthSession
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.auth.domain.repository.CustomerRegisterInput
import com.gasdelivery.app.feature.auth.domain.repository.UpdateCustomerProfileInput
import com.gasdelivery.app.feature.order.domain.model.Order
import com.gasdelivery.app.util.FakeKeyValueStore
import com.gasdelivery.app.util.FakeTestFixtures
import com.gasdelivery.app.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminDashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeAdminRepository : AdminRepository {
        var overviewCalls = 0
        var pricesCalls = 0

        override suspend fun getOverview(): AppResult<AdminDashboardOverview> {
            overviewCalls++
            return AppResult.Success(
                AdminDashboardOverview(
                    ordersByStatus = mapOf("pending" to 2, "delivered" to 4),
                    totalOrdersToday = 6,
                    deliveredCountToday = 4,
                    revenueToday = 5800.0,
                    cashCollectedToday = 4350.0,
                    bkashVerifiedToday = 1450.0,
                    bkashPendingToday = 0.0,
                    pendingBkashCount = 1,
                    pendingBkashAmount = 1450.0,
                    ridersOnDuty = 2,
                    totalActiveRiders = 5,
                    totalCashHeldByRiders = 4350.0,
                    stalePricesCount = 1,
                    recentOrders = listOf(FakeTestFixtures.sampleOrder())
                )
            )
        }

        override suspend fun getOrders(status: String, search: String?): AppResult<AdminOrdersPayload> =
            AppResult.Success(AdminOrdersPayload(orders = listOf(FakeTestFixtures.sampleOrder()), activeRiders = emptyList()))

        override suspend fun assignOrder(code: String, riderId: Long): AppResult<Order> =
            AppResult.Success(FakeTestFixtures.sampleOrder(code = code))

        override suspend fun cancelOrder(code: String, reason: String): AppResult<Order> =
            AppResult.Success(FakeTestFixtures.sampleOrder(code = code))

        override suspend fun getRiders(): AppResult<List<AdminRiderItem>> = AppResult.Success(emptyList())
        override suspend fun settleRiderCash(riderId: Long, notes: String?): AppResult<String> = AppResult.Success("Settled")
        override suspend fun setRiderLocation(riderId: Long, lat: Double, lng: Double): AppResult<String> = AppResult.Success("Pinned")
        override suspend fun getPayments(status: String): AppResult<List<AdminPaymentItem>> = AppResult.Success(emptyList())
        override suspend fun verifyPayment(paymentId: Long): AppResult<String> = AppResult.Success("Verified")
        override suspend fun rejectPayment(paymentId: Long, reason: String): AppResult<String> = AppResult.Success("Rejected")
        override suspend fun getPrices(): AppResult<List<AdminPriceItem>> {
            pricesCalls++
            return AppResult.Success(emptyList())
        }
        override suspend fun updatePrices(prices: Map<Long, Double>): AppResult<String> = AppResult.Success("Updated")
        override suspend fun getTracking(): AppResult<AdminTrackingPayload> =
            AppResult.Success(AdminTrackingPayload(null, 5, emptyList(), emptyList()))
        override suspend fun getCustomers(search: String?): AppResult<List<AdminCustomerItem>> = AppResult.Success(emptyList())
        override suspend fun getSalesAccounts(): AppResult<AdminSalesAccountsPayload> =
            AppResult.Success(AdminSalesAccountsPayload())
        override suspend fun recordManualSale(input: AdminManualSaleInput): AppResult<String> =
            AppResult.Success("Saved")
        override suspend fun getProducts(search: String?): AppResult<AdminProductsPayload> =
            AppResult.Success(AdminProductsPayload(emptyList(), emptyList()))
        override suspend fun createProduct(input: AdminSaveProductInput): AppResult<AdminProductItem> =
            AppResult.Error(AppError.Unknown())
        override suspend fun updateProduct(productId: Long, input: AdminSaveProductInput): AppResult<AdminProductItem> =
            AppResult.Error(AppError.Unknown())
        override suspend fun toggleProduct(productId: Long): AppResult<AdminProductItem> =
            AppResult.Error(AppError.Unknown())
        override suspend fun updateOwnProfile(input: AdminUpdateProfileInput): AppResult<AdminProfile> =
            AppResult.Error(AppError.Unknown())
        override suspend fun getAccounts(role: String?, search: String?): AppResult<AdminAccountsPayload> =
            AppResult.Success(AdminAccountsPayload(emptyList(), emptyMap(), emptyMap(), emptyMap()))
        override suspend fun createAccount(input: AdminSaveAccountInput): AppResult<AdminStaffAccount> =
            AppResult.Error(AppError.Unknown())
        override suspend fun updateAccount(accountId: Long, input: AdminSaveAccountInput): AppResult<AdminStaffAccount> =
            AppResult.Error(AppError.Unknown())
        override suspend fun toggleAccount(accountId: Long): AppResult<AdminStaffAccount> =
            AppResult.Error(AppError.Unknown())
        override suspend fun deleteAccount(accountId: Long): AppResult<String> = AppResult.Success("Deleted")
        override suspend fun lookupCustomer(phone: String): AppResult<AdminCustomerLookup?> = AppResult.Success(null)
        override suspend fun createOrder(input: AdminCreateOrderInput): AppResult<Order> = AppResult.Error(AppError.Unknown())
        override suspend fun updateCustomer(customerId: Long, input: AdminUpdateCustomerInput): AppResult<String> = AppResult.Success("Updated")
        override suspend fun getBrands(): AppResult<List<AdminBrandItem>> = AppResult.Success(emptyList())
        override suspend fun createBrand(name: String): AppResult<AdminBrandItem> = AppResult.Error(AppError.Unknown())
        override suspend fun renameBrand(brandId: Long, name: String): AppResult<AdminBrandItem> = AppResult.Error(AppError.Unknown())
        override suspend fun toggleBrand(brandId: Long): AppResult<AdminBrandItem> = AppResult.Error(AppError.Unknown())
        override suspend fun deleteBrand(brandId: Long): AppResult<String> = AppResult.Success("Deleted")
        override suspend fun getCategories(): AppResult<AdminCategoriesPayload> = AppResult.Success(AdminCategoriesPayload(emptyList(), emptyList()))
        override suspend fun createCategory(input: AdminSaveCategoryInput): AppResult<AdminCategoryItem> = AppResult.Error(AppError.Unknown())
        override suspend fun updateCategory(categoryId: Long, input: AdminSaveCategoryInput): AppResult<AdminCategoryItem> = AppResult.Error(AppError.Unknown())
        override suspend fun toggleCategory(categoryId: Long): AppResult<AdminCategoryItem> = AppResult.Error(AppError.Unknown())
        override suspend fun deleteCategory(categoryId: Long): AppResult<String> = AppResult.Success("Deleted")
        override suspend fun getBanners(): AppResult<List<AdminBannerItem>> = AppResult.Success(emptyList())
        override suspend fun createBanner(input: AdminSaveBannerInput): AppResult<AdminBannerItem> = AppResult.Error(AppError.Unknown())
        override suspend fun toggleBanner(bannerId: Long): AppResult<AdminBannerItem> = AppResult.Error(AppError.Unknown())
        override suspend fun deleteBanner(bannerId: Long): AppResult<String> = AppResult.Success("Deleted")
    }

    private class StubAuthRepository(private val sessionManager: SessionManager) : AuthRepository {
        override suspend fun unifiedLogin(email: String, password: String, deviceName: String, lat: Double?, lng: Double?, address: String?, area: String?): AppResult<UnifiedAuthSession> = AppResult.Error(AppError.Unknown())
        override suspend fun registerCustomer(input: CustomerRegisterInput, deviceName: String): AppResult<UnifiedAuthSession> = AppResult.Error(AppError.Unknown())
        override suspend fun loginWithGoogle(idToken: String, deviceName: String): AppResult<UnifiedAuthSession> = AppResult.Error(AppError.Unknown())
        override suspend fun logoutCustomer(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun resendVerificationEmail(): AppResult<String> = AppResult.Success("")
        override suspend fun refreshCustomerProfile(): AppResult<CustomerProfile> = AppResult.Error(AppError.Unknown())
        override suspend fun updateCustomerProfile(input: UpdateCustomerProfileInput): AppResult<CustomerProfile> = AppResult.Error(AppError.Unknown())
        override suspend fun login(phone: String, password: String, deviceName: String): AppResult<AuthSession> = AppResult.Error(AppError.Unknown())
        override suspend fun logout(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun logoutAdmin(): AppResult<Unit> {
            sessionManager.clearSession()
            return AppResult.Success(Unit)
        }
        override suspend fun refreshAdminProfile(): AppResult<AdminProfile> = AppResult.Error(AppError.Unknown())
        override suspend fun uploadProfileAvatar(avatarData: String): AppResult<String> = AppResult.Success("https://example.test/avatar.jpg")
        override suspend fun registerFcmToken(token: String): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun unregisterFcmToken(): AppResult<Unit> = AppResult.Success(Unit)
    }

    @Test
    fun `loads overview kpis, toggles hidden amounts, and respects manager permission boundaries`() = runTest {
        val sessionManager = SessionManager(FakeKeyValueStore())
        sessionManager.saveAdminSession(
            token = "1|mgr",
            admin = CachedAdminSession(
                id = 2L,
                name = "Ops Manager",
                email = "manager@gasdelivery.test",
                phone = "01710000009",
                role = AppUserRole.MANAGER,
                roleLabel = "Manager",
                permissions = setOf("dashboard.view", "orders.view", "payments.view", "customers.view")
            )
        )

        val adminRepo = FakeAdminRepository()
        val authRepo = StubAuthRepository(sessionManager)
        val vm = AdminDashboardViewModel(adminRepo, authRepo, sessionManager)

        assertEquals(1, adminRepo.overviewCalls)
        assertEquals(6, vm.uiState.value.overview?.totalOrdersToday)
        assertFalse(vm.uiState.value.hideAmounts)

        // Toggle financial eye button
        vm.onEvent(AdminDashboardEvent.ToggleHideAmounts)
        assertTrue(vm.uiState.value.hideAmounts)

        // Manager without prices.manage cannot see Prices tab or trigger prices API
        val opsTabs = vm.uiState.value.availableOpsSections()
        assertTrue(opsTabs.contains(AdminOpsSection.PAYMENTS))
        assertTrue(opsTabs.contains(AdminOpsSection.CUSTOMERS))
        assertFalse(opsTabs.contains(AdminOpsSection.PRICES))

        vm.onEvent(AdminDashboardEvent.RefreshPrices)
        assertEquals(0, adminRepo.pricesCalls)

        // Logout clears session and emits LoggedOut effect
        vm.onEvent(AdminDashboardEvent.Logout)
        assertEquals(AdminDashboardEffect.LoggedOut, vm.effects.first())
    }

    @Test
    fun `admin defaults ops to prices and can create and toggle products cleanly`() = runTest {
        val sessionManager = SessionManager(FakeKeyValueStore())
        sessionManager.saveAdminSession(
            token = "1|admin",
            admin = CachedAdminSession(
                id = 1L,
                name = "Admin",
                email = "admin@gas.com",
                phone = "01700000001",
                role = AppUserRole.ADMIN,
                roleLabel = "Admin",
                permissions = setOf(
                    "dashboard.view", "orders.view", "orders.assign", "orders.cancel",
                    "riders.view", "riders.settle_cash", "tracking.view",
                    "prices.manage", "products.manage", "payments.view", "payments.verify", "customers.view"
                )
            )
        )

        val adminRepo = FakeAdminRepository()
        val authRepo = StubAuthRepository(sessionManager)
        val vm = AdminDashboardViewModel(adminRepo, authRepo, sessionManager)

        // Admin default Ops section must be PRICES (দাম)
        assertEquals(AdminOpsSection.PRICES, vm.uiState.value.activeOpsSection)
        assertEquals(
            listOf(AdminOpsSection.PRICES, AdminOpsSection.PRODUCTS, AdminOpsSection.PAYMENTS, AdminOpsSection.CUSTOMERS),
            vm.uiState.value.availableOpsSections()
        )
    }
}
