package com.gasdelivery.app.feature.admin.domain.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.admin.domain.model.AdminAccountsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminBannerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoriesPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoryItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCreateOrderInput
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerLookup
import com.gasdelivery.app.feature.admin.domain.model.AdminDashboardOverview
import com.gasdelivery.app.feature.admin.domain.model.AdminDealerPurchasesPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminManualSaleInput
import com.gasdelivery.app.feature.admin.domain.model.AdminOrdersPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminPaymentItem
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminRecordDealerPurchaseInput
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
import com.gasdelivery.app.feature.auth.domain.model.AdminProfile
import com.gasdelivery.app.feature.order.domain.model.Order

interface AdminRepository {
    suspend fun getOverview(): AppResult<AdminDashboardOverview>
    suspend fun getOrders(status: String = "all", search: String? = null): AppResult<AdminOrdersPayload>
    suspend fun assignOrder(code: String, riderId: Long): AppResult<Order>
    suspend fun cancelOrder(code: String, reason: String): AppResult<Order>
    suspend fun getRiders(): AppResult<List<AdminRiderItem>>
    suspend fun settleRiderCash(riderId: Long, notes: String? = null): AppResult<String>
    suspend fun setRiderLocation(riderId: Long, lat: Double, lng: Double): AppResult<String>
    suspend fun getPayments(status: String = "pending_verification"): AppResult<List<AdminPaymentItem>>
    suspend fun verifyPayment(paymentId: Long): AppResult<String>
    suspend fun rejectPayment(paymentId: Long, reason: String): AppResult<String>
    suspend fun getPrices(): AppResult<List<AdminPriceItem>>
    suspend fun updatePrices(prices: Map<Long, Double>): AppResult<String>
    suspend fun getTracking(): AppResult<AdminTrackingPayload>
    suspend fun getCustomers(search: String? = null): AppResult<List<AdminCustomerItem>>
    suspend fun getProducts(search: String? = null): AppResult<AdminProductsPayload>
    suspend fun createProduct(input: AdminSaveProductInput): AppResult<AdminProductItem>
    suspend fun updateProduct(productId: Long, input: AdminSaveProductInput): AppResult<AdminProductItem>
    suspend fun toggleProduct(productId: Long): AppResult<AdminProductItem>
    suspend fun updateOwnProfile(input: AdminUpdateProfileInput): AppResult<AdminProfile>
    suspend fun getAccounts(role: String? = null, search: String? = null): AppResult<AdminAccountsPayload>
    suspend fun createAccount(input: AdminSaveAccountInput): AppResult<AdminStaffAccount>
    suspend fun updateAccount(accountId: Long, input: AdminSaveAccountInput): AppResult<AdminStaffAccount>
    suspend fun toggleAccount(accountId: Long): AppResult<AdminStaffAccount>
    suspend fun deleteAccount(accountId: Long): AppResult<String>

    suspend fun lookupCustomer(phone: String): AppResult<AdminCustomerLookup?>
    suspend fun createOrder(input: AdminCreateOrderInput): AppResult<Order>
    suspend fun updateCustomer(customerId: Long, input: AdminUpdateCustomerInput): AppResult<String>

    suspend fun getBrands(): AppResult<List<AdminBrandItem>>
    suspend fun createBrand(name: String): AppResult<AdminBrandItem>
    suspend fun renameBrand(brandId: Long, name: String): AppResult<AdminBrandItem>
    suspend fun toggleBrand(brandId: Long): AppResult<AdminBrandItem>
    suspend fun deleteBrand(brandId: Long): AppResult<String>

    suspend fun getCategories(): AppResult<AdminCategoriesPayload>
    suspend fun createCategory(input: AdminSaveCategoryInput): AppResult<AdminCategoryItem>
    suspend fun updateCategory(categoryId: Long, input: AdminSaveCategoryInput): AppResult<AdminCategoryItem>
    suspend fun toggleCategory(categoryId: Long): AppResult<AdminCategoryItem>
    suspend fun deleteCategory(categoryId: Long): AppResult<String>

    suspend fun getBanners(): AppResult<List<AdminBannerItem>>
    suspend fun createBanner(input: AdminSaveBannerInput): AppResult<AdminBannerItem>
    suspend fun toggleBanner(bannerId: Long): AppResult<AdminBannerItem>
    suspend fun deleteBanner(bannerId: Long): AppResult<String>
    suspend fun getSalesAccounts(): AppResult<AdminSalesAccountsPayload>
    suspend fun recordManualSale(input: AdminManualSaleInput): AppResult<String>
    suspend fun getDealerPurchases(): AppResult<AdminDealerPurchasesPayload>
    suspend fun recordDealerPurchase(input: AdminRecordDealerPurchaseInput): AppResult<String>
    suspend fun payDealerPurchaseDue(purchaseId: Long, amount: Double? = null): AppResult<String>
    suspend fun deleteDealerPurchase(purchaseId: Long): AppResult<String>
}
