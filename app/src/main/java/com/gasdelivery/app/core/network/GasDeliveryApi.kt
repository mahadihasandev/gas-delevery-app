package com.gasdelivery.app.core.network

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.feature.admin.data.dto.AdminAccountsPayloadDto
import com.gasdelivery.app.feature.admin.data.dto.AdminAssignOrderRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminBannerItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminBrandItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCancelOrderRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCategoriesPayloadDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCategoryItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCreateOrderRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCustomerItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCustomerLookupDto
import com.gasdelivery.app.feature.admin.data.dto.AdminDashboardOverviewDto
import com.gasdelivery.app.feature.admin.data.dto.AdminDealerPurchaseItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminDealerPurchasesPayloadDto
import com.gasdelivery.app.feature.admin.data.dto.AdminManualSaleRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminOrdersPayloadDto
import com.gasdelivery.app.feature.admin.data.dto.AdminPayDealerDueRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminPaymentItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminPaymentReviewResultDto
import com.gasdelivery.app.feature.admin.data.dto.AdminPriceItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminProductItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminProductsPayloadDto
import com.gasdelivery.app.feature.admin.data.dto.AdminRecordDealerPurchaseRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminRejectPaymentRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminRiderItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSalesAccountsPayloadDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveAccountRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveBannerRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveBrandRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveCategoryRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveProductRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSetRiderLocationRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSettleCashRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSettleCashResultDto
import com.gasdelivery.app.feature.admin.data.dto.AdminStaffAccountDto
import com.gasdelivery.app.feature.admin.data.dto.AdminTrackingPayloadDto
import com.gasdelivery.app.feature.admin.data.dto.AdminUpdateCustomerRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminUpdatePricesRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminUpdatePricesResultDto
import com.gasdelivery.app.feature.admin.data.dto.AdminUpdateProfileRequestDto
import com.gasdelivery.app.feature.auth.data.dto.AdminDto
import com.gasdelivery.app.feature.auth.data.dto.CustomerAuthDataDto
import com.gasdelivery.app.feature.auth.data.dto.CustomerDto
import com.gasdelivery.app.feature.auth.data.dto.CustomerRegisterRequestDto
import com.gasdelivery.app.feature.auth.data.dto.EmailVerificationStatusDto
import com.gasdelivery.app.feature.auth.data.dto.FcmTokenStatusDto
import com.gasdelivery.app.feature.auth.data.dto.GoogleAuthRequestDto
import com.gasdelivery.app.feature.auth.data.dto.LoginDataDto
import com.gasdelivery.app.feature.auth.data.dto.LoginRequestDto
import com.gasdelivery.app.feature.auth.data.dto.RegisterFcmTokenRequestDto
import com.gasdelivery.app.feature.auth.data.dto.RiderDto
import com.gasdelivery.app.feature.auth.data.dto.UnifiedLoginDataDto
import com.gasdelivery.app.feature.auth.data.dto.UnifiedLoginRequestDto
import com.gasdelivery.app.feature.auth.data.dto.UpdateCustomerProfileRequestDto
import com.gasdelivery.app.feature.auth.data.dto.UploadProfileAvatarDataDto
import com.gasdelivery.app.feature.auth.data.dto.UploadProfileAvatarRequestDto
import com.gasdelivery.app.feature.customer.data.dto.CancelOrderRequestDto
import com.gasdelivery.app.feature.customer.data.dto.CatalogDataDto
import com.gasdelivery.app.feature.customer.data.dto.CreateCustomerOrderRequestDto
import com.gasdelivery.app.feature.customer.data.dto.OrderTrackingDto
import com.gasdelivery.app.feature.home.data.dto.TodaySummaryDto
import com.gasdelivery.app.feature.location.data.dto.LocationsBatchRequestDto
import com.gasdelivery.app.feature.location.data.dto.LocationsSavedResponseDto
import com.gasdelivery.app.feature.order.data.dto.DeliverOrderRequestDto
import com.gasdelivery.app.feature.order.data.dto.OrderDto
import com.gasdelivery.app.feature.order.data.dto.PaginatedOrdersDto
import com.gasdelivery.app.feature.order.data.dto.RejectOrderRequestDto
import kotlinx.serialization.json.JsonElement

/**
 * Single clean API interface defining ALL backend REST endpoints (Unified Auth, Customer & Rider).
 * Feature repositories depend strictly on this contract.
 */
interface GasDeliveryApi {

    // ---- Unified & Customer Auth -------------------------------------------
    suspend fun unifiedLogin(request: UnifiedLoginRequestDto): AppResult<ApiResponse<UnifiedLoginDataDto>>

    suspend fun registerCustomer(request: CustomerRegisterRequestDto): AppResult<ApiResponse<CustomerAuthDataDto>>

    suspend fun loginWithGoogle(request: GoogleAuthRequestDto): AppResult<ApiResponse<CustomerAuthDataDto>>

    suspend fun logoutCustomer(): AppResult<ApiResponse<JsonElement?>>

    suspend fun resendCustomerVerification(): AppResult<ApiResponse<EmailVerificationStatusDto>>

    suspend fun getCustomerMe(): AppResult<ApiResponse<CustomerDto>>

    suspend fun updateCustomerProfile(request: UpdateCustomerProfileRequestDto): AppResult<ApiResponse<CustomerDto>>

    // ---- Push Notifications (FCM) ------------------------------------------
    suspend fun registerFcmToken(request: RegisterFcmTokenRequestDto): AppResult<ApiResponse<FcmTokenStatusDto>>

    suspend fun unregisterFcmToken(): AppResult<ApiResponse<FcmTokenStatusDto>>

    suspend fun uploadProfileAvatar(request: UploadProfileAvatarRequestDto): AppResult<ApiResponse<UploadProfileAvatarDataDto>>

    // ---- Customer Storefront, Orders & Live Tracking -----------------------
    suspend fun getCatalog(): AppResult<ApiResponse<CatalogDataDto>>

    suspend fun getCustomerOrders(status: String = "all"): AppResult<ApiResponse<List<OrderDto>>>

    suspend fun createCustomerOrder(request: CreateCustomerOrderRequestDto): AppResult<ApiResponse<OrderDto>>

    suspend fun getCustomerOrderDetail(code: String): AppResult<ApiResponse<OrderDto>>

    suspend fun getCustomerOrderTracking(code: String): AppResult<ApiResponse<OrderTrackingDto>>

    suspend fun cancelCustomerOrder(code: String, request: CancelOrderRequestDto): AppResult<ApiResponse<OrderDto>>

    // ---- Rider Workspace ---------------------------------------------------
    suspend fun login(request: LoginRequestDto): AppResult<ApiResponse<LoginDataDto>>

    suspend fun logout(): AppResult<ApiResponse<JsonElement?>>

    suspend fun getMe(): AppResult<ApiResponse<RiderDto>>

    suspend fun getTodaySummary(): AppResult<ApiResponse<TodaySummaryDto>>

    suspend fun startDuty(): AppResult<ApiResponse<RiderDto>>

    suspend fun endDuty(): AppResult<ApiResponse<RiderDto>>

    suspend fun postLocations(
        request: LocationsBatchRequestDto
    ): AppResult<ApiResponse<LocationsSavedResponseDto>>

    suspend fun getActiveOrders(): AppResult<ApiResponse<List<OrderDto>>>

    suspend fun getCompletedOrders(
        page: Int = 1,
        date: String? = null
    ): AppResult<ApiResponse<PaginatedOrdersDto>>

    suspend fun getOrderDetail(code: String): AppResult<ApiResponse<OrderDto>>

    suspend fun startOrderDelivery(code: String): AppResult<ApiResponse<OrderDto>>

    suspend fun rejectOrderAssignment(
        code: String,
        request: RejectOrderRequestDto = RejectOrderRequestDto()
    ): AppResult<ApiResponse<OrderDto>>

    suspend fun deliverOrder(
        code: String,
        request: DeliverOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>>

    // ---- Admin & Manager Dashboard -----------------------------------------
    suspend fun logoutAdmin(): AppResult<ApiResponse<JsonElement?>>

    suspend fun getAdminMe(): AppResult<ApiResponse<AdminDto>>

    suspend fun getAdminOverview(): AppResult<ApiResponse<AdminDashboardOverviewDto>>

    suspend fun getAdminOrders(
        status: String = "all",
        search: String? = null
    ): AppResult<ApiResponse<AdminOrdersPayloadDto>>

    suspend fun assignAdminOrder(
        code: String,
        request: AdminAssignOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>>

    suspend fun cancelAdminOrder(
        code: String,
        request: AdminCancelOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>>

    suspend fun getAdminRiders(): AppResult<ApiResponse<List<AdminRiderItemDto>>>

    suspend fun settleAdminRiderCash(
        riderId: Long,
        request: AdminSettleCashRequestDto
    ): AppResult<ApiResponse<AdminSettleCashResultDto>>

    suspend fun getAdminPayments(
        status: String = "pending_verification"
    ): AppResult<ApiResponse<List<AdminPaymentItemDto>>>

    suspend fun verifyAdminPayment(
        paymentId: Long
    ): AppResult<ApiResponse<AdminPaymentReviewResultDto>>

    suspend fun rejectAdminPayment(
        paymentId: Long,
        request: AdminRejectPaymentRequestDto
    ): AppResult<ApiResponse<AdminPaymentReviewResultDto>>

    suspend fun getAdminPrices(): AppResult<ApiResponse<List<AdminPriceItemDto>>>

    suspend fun updateAdminPrices(
        request: AdminUpdatePricesRequestDto
    ): AppResult<ApiResponse<AdminUpdatePricesResultDto>>

    suspend fun getAdminTracking(): AppResult<ApiResponse<AdminTrackingPayloadDto>>

    suspend fun getAdminCustomers(
        search: String? = null
    ): AppResult<ApiResponse<List<AdminCustomerItemDto>>>

    suspend fun getAdminProducts(
        search: String? = null
    ): AppResult<ApiResponse<AdminProductsPayloadDto>>

    suspend fun createAdminProduct(
        request: AdminSaveProductRequestDto
    ): AppResult<ApiResponse<AdminProductItemDto>>

    suspend fun updateAdminProduct(
        productId: Long,
        request: AdminSaveProductRequestDto
    ): AppResult<ApiResponse<AdminProductItemDto>>

    suspend fun toggleAdminProduct(
        productId: Long
    ): AppResult<ApiResponse<AdminProductItemDto>>

    suspend fun updateAdminProfile(
        request: AdminUpdateProfileRequestDto
    ): AppResult<ApiResponse<AdminDto>>

    suspend fun getAdminAccounts(
        role: String? = null,
        search: String? = null
    ): AppResult<ApiResponse<AdminAccountsPayloadDto>>

    suspend fun createAdminAccount(
        request: AdminSaveAccountRequestDto
    ): AppResult<ApiResponse<AdminStaffAccountDto>>

    suspend fun updateAdminAccount(
        accountId: Long,
        request: AdminSaveAccountRequestDto
    ): AppResult<ApiResponse<AdminStaffAccountDto>>

    suspend fun toggleAdminAccount(
        accountId: Long
    ): AppResult<ApiResponse<AdminStaffAccountDto>>

    suspend fun deleteAdminAccount(
        accountId: Long
    ): AppResult<ApiResponse<JsonElement?>>

    suspend fun lookupAdminCustomer(phone: String): AppResult<ApiResponse<AdminCustomerLookupDto?>>
    suspend fun createAdminOrder(request: AdminCreateOrderRequestDto): AppResult<ApiResponse<OrderDto>>
    suspend fun updateAdminCustomer(customerId: Long, request: AdminUpdateCustomerRequestDto): AppResult<ApiResponse<JsonElement?>>

    suspend fun getAdminBrands(): AppResult<ApiResponse<List<AdminBrandItemDto>>>
    suspend fun createAdminBrand(request: AdminSaveBrandRequestDto): AppResult<ApiResponse<AdminBrandItemDto>>
    suspend fun updateAdminBrand(brandId: Long, request: AdminSaveBrandRequestDto): AppResult<ApiResponse<AdminBrandItemDto>>
    suspend fun toggleAdminBrand(brandId: Long): AppResult<ApiResponse<AdminBrandItemDto>>
    suspend fun deleteAdminBrand(brandId: Long): AppResult<ApiResponse<JsonElement?>>

    suspend fun getAdminCategories(): AppResult<ApiResponse<AdminCategoriesPayloadDto>>
    suspend fun createAdminCategory(request: AdminSaveCategoryRequestDto): AppResult<ApiResponse<AdminCategoryItemDto>>
    suspend fun updateAdminCategory(categoryId: Long, request: AdminSaveCategoryRequestDto): AppResult<ApiResponse<AdminCategoryItemDto>>
    suspend fun toggleAdminCategory(categoryId: Long): AppResult<ApiResponse<AdminCategoryItemDto>>
    suspend fun deleteAdminCategory(categoryId: Long): AppResult<ApiResponse<JsonElement?>>

    suspend fun getAdminBanners(): AppResult<ApiResponse<List<AdminBannerItemDto>>>
    suspend fun createAdminBanner(request: AdminSaveBannerRequestDto): AppResult<ApiResponse<AdminBannerItemDto>>
    suspend fun toggleAdminBanner(bannerId: Long): AppResult<ApiResponse<AdminBannerItemDto>>
    suspend fun deleteAdminBanner(bannerId: Long): AppResult<ApiResponse<JsonElement?>>
    suspend fun getAdminSalesAccounts(): AppResult<ApiResponse<AdminSalesAccountsPayloadDto>>
    suspend fun setAdminRiderLocation(
        riderId: Long,
        request: AdminSetRiderLocationRequestDto
    ): AppResult<ApiResponse<JsonElement?>>
    suspend fun recordAdminManualSale(
        request: AdminManualSaleRequestDto
    ): AppResult<ApiResponse<JsonElement?>>
    suspend fun getAdminDealerPurchases(): AppResult<ApiResponse<AdminDealerPurchasesPayloadDto>>
    suspend fun recordAdminDealerPurchase(
        request: AdminRecordDealerPurchaseRequestDto
    ): AppResult<ApiResponse<AdminDealerPurchaseItemDto>>
    suspend fun payAdminDealerPurchaseDue(
        purchaseId: Long,
        request: AdminPayDealerDueRequestDto
    ): AppResult<ApiResponse<AdminDealerPurchaseItemDto>>
    suspend fun deleteAdminDealerPurchase(purchaseId: Long): AppResult<ApiResponse<JsonElement?>>
}

class NetworkGasDeliveryApi(
    private val apiClient: ApiClient
) : GasDeliveryApi {

    override suspend fun unifiedLogin(request: UnifiedLoginRequestDto): AppResult<ApiResponse<UnifiedLoginDataDto>> =
        apiClient.post(ApiConfig.Endpoints.UNIFIED_LOGIN, request)

    override suspend fun registerCustomer(request: CustomerRegisterRequestDto): AppResult<ApiResponse<CustomerAuthDataDto>> =
        apiClient.post(ApiConfig.Endpoints.CUSTOMER_REGISTER, request)

    override suspend fun loginWithGoogle(request: GoogleAuthRequestDto): AppResult<ApiResponse<CustomerAuthDataDto>> =
        apiClient.post(ApiConfig.Endpoints.CUSTOMER_GOOGLE, request)

    override suspend fun logoutCustomer(): AppResult<ApiResponse<JsonElement?>> =
        apiClient.post(ApiConfig.Endpoints.CUSTOMER_LOGOUT)

    override suspend fun resendCustomerVerification(): AppResult<ApiResponse<EmailVerificationStatusDto>> =
        apiClient.post(ApiConfig.Endpoints.CUSTOMER_RESEND_VERIFICATION)

    override suspend fun getCustomerMe(): AppResult<ApiResponse<CustomerDto>> =
        apiClient.get(ApiConfig.Endpoints.CUSTOMER_ME)

    override suspend fun updateCustomerProfile(
        request: UpdateCustomerProfileRequestDto
    ): AppResult<ApiResponse<CustomerDto>> =
        apiClient.put(ApiConfig.Endpoints.CUSTOMER_PROFILE, request)

    override suspend fun registerFcmToken(
        request: RegisterFcmTokenRequestDto
    ): AppResult<ApiResponse<FcmTokenStatusDto>> =
        apiClient.post(ApiConfig.Endpoints.FCM_TOKEN, request)

    override suspend fun unregisterFcmToken(): AppResult<ApiResponse<FcmTokenStatusDto>> =
        apiClient.delete(ApiConfig.Endpoints.FCM_TOKEN)

    override suspend fun uploadProfileAvatar(
        request: UploadProfileAvatarRequestDto
    ): AppResult<ApiResponse<UploadProfileAvatarDataDto>> =
        apiClient.post(ApiConfig.Endpoints.PROFILE_AVATAR, request)

    override suspend fun getCatalog(): AppResult<ApiResponse<CatalogDataDto>> =
        apiClient.get(ApiConfig.Endpoints.CATALOG)

    override suspend fun getCustomerOrders(status: String): AppResult<ApiResponse<List<OrderDto>>> =
        apiClient.get(
            path = ApiConfig.Endpoints.CUSTOMER_ORDERS,
            queryParams = mapOf("status" to status)
        )

    override suspend fun createCustomerOrder(
        request: CreateCustomerOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.CUSTOMER_ORDERS, request)

    override suspend fun getCustomerOrderDetail(code: String): AppResult<ApiResponse<OrderDto>> =
        apiClient.get(ApiConfig.Endpoints.customerOrderDetail(code))

    override suspend fun getCustomerOrderTracking(code: String): AppResult<ApiResponse<OrderTrackingDto>> =
        apiClient.get(ApiConfig.Endpoints.customerOrderTracking(code))

    override suspend fun cancelCustomerOrder(
        code: String,
        request: CancelOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.customerOrderCancel(code), request)

    override suspend fun login(request: LoginRequestDto): AppResult<ApiResponse<LoginDataDto>> =
        apiClient.post(ApiConfig.Endpoints.LOGIN, request)

    override suspend fun logout(): AppResult<ApiResponse<JsonElement?>> =
        apiClient.post(ApiConfig.Endpoints.LOGOUT)

    override suspend fun getMe(): AppResult<ApiResponse<RiderDto>> =
        apiClient.get(ApiConfig.Endpoints.ME)

    override suspend fun getTodaySummary(): AppResult<ApiResponse<TodaySummaryDto>> =
        apiClient.get(ApiConfig.Endpoints.SUMMARY_TODAY)

    override suspend fun startDuty(): AppResult<ApiResponse<RiderDto>> =
        apiClient.post(ApiConfig.Endpoints.DUTY_START)

    override suspend fun endDuty(): AppResult<ApiResponse<RiderDto>> =
        apiClient.post(ApiConfig.Endpoints.DUTY_END)

    override suspend fun postLocations(
        request: LocationsBatchRequestDto
    ): AppResult<ApiResponse<LocationsSavedResponseDto>> =
        apiClient.post(ApiConfig.Endpoints.LOCATIONS, request)

    override suspend fun getActiveOrders(): AppResult<ApiResponse<List<OrderDto>>> =
        apiClient.get(
            path = ApiConfig.Endpoints.ORDERS,
            queryParams = mapOf("status" to "active")
        )

    override suspend fun getCompletedOrders(
        page: Int,
        date: String?
    ): AppResult<ApiResponse<PaginatedOrdersDto>> {
        val params = buildMap {
            put("status", "completed")
            put("page", page.toString())
            if (!date.isNullOrBlank()) {
                put("date", date)
            }
        }
        return apiClient.get(
            path = ApiConfig.Endpoints.ORDERS,
            queryParams = params
        )
    }

    override suspend fun getOrderDetail(code: String): AppResult<ApiResponse<OrderDto>> =
        apiClient.get(ApiConfig.Endpoints.orderDetail(code))

    override suspend fun startOrderDelivery(code: String): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.startOrderDelivery(code))

    override suspend fun rejectOrderAssignment(
        code: String,
        request: RejectOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.rejectOrderAssignment(code), request)

    override suspend fun deliverOrder(
        code: String,
        request: DeliverOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.deliverOrder(code), request)

    override suspend fun logoutAdmin(): AppResult<ApiResponse<JsonElement?>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_LOGOUT)

    override suspend fun getAdminMe(): AppResult<ApiResponse<AdminDto>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_ME)

    override suspend fun getAdminOverview(): AppResult<ApiResponse<AdminDashboardOverviewDto>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_DASHBOARD)

    override suspend fun getAdminOrders(
        status: String,
        search: String?
    ): AppResult<ApiResponse<AdminOrdersPayloadDto>> {
        val params = buildMap {
            put("status", status)
            if (!search.isNullOrBlank()) {
                put("search", search.trim())
            }
        }
        return apiClient.get(path = ApiConfig.Endpoints.ADMIN_ORDERS, queryParams = params)
    }

    override suspend fun assignAdminOrder(
        code: String,
        request: AdminAssignOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.adminOrderAssign(code), request)

    override suspend fun cancelAdminOrder(
        code: String,
        request: AdminCancelOrderRequestDto
    ): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.adminOrderCancel(code), request)

    override suspend fun getAdminRiders(): AppResult<ApiResponse<List<AdminRiderItemDto>>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_RIDERS)

    override suspend fun settleAdminRiderCash(
        riderId: Long,
        request: AdminSettleCashRequestDto
    ): AppResult<ApiResponse<AdminSettleCashResultDto>> =
        apiClient.post(ApiConfig.Endpoints.adminRiderSettle(riderId), request)

    override suspend fun getAdminPayments(
        status: String
    ): AppResult<ApiResponse<List<AdminPaymentItemDto>>> =
        apiClient.get(
            path = ApiConfig.Endpoints.ADMIN_PAYMENTS,
            queryParams = mapOf("status" to status)
        )

    override suspend fun verifyAdminPayment(
        paymentId: Long
    ): AppResult<ApiResponse<AdminPaymentReviewResultDto>> =
        apiClient.post(ApiConfig.Endpoints.adminPaymentVerify(paymentId))

    override suspend fun rejectAdminPayment(
        paymentId: Long,
        request: AdminRejectPaymentRequestDto
    ): AppResult<ApiResponse<AdminPaymentReviewResultDto>> =
        apiClient.post(ApiConfig.Endpoints.adminPaymentReject(paymentId), request)

    override suspend fun getAdminPrices(): AppResult<ApiResponse<List<AdminPriceItemDto>>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_PRICES)

    override suspend fun updateAdminPrices(
        request: AdminUpdatePricesRequestDto
    ): AppResult<ApiResponse<AdminUpdatePricesResultDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_PRICES, request)

    override suspend fun getAdminTracking(): AppResult<ApiResponse<AdminTrackingPayloadDto>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_TRACKING)

    override suspend fun getAdminCustomers(
        search: String?
    ): AppResult<ApiResponse<List<AdminCustomerItemDto>>> {
        val params = buildMap {
            if (!search.isNullOrBlank()) {
                put("search", search.trim())
            }
        }
        return apiClient.get(path = ApiConfig.Endpoints.ADMIN_CUSTOMERS, queryParams = params)
    }

    override suspend fun getAdminProducts(
        search: String?
    ): AppResult<ApiResponse<AdminProductsPayloadDto>> {
        val params = buildMap {
            if (!search.isNullOrBlank()) {
                put("search", search.trim())
            }
        }
        return apiClient.get(path = ApiConfig.Endpoints.ADMIN_PRODUCTS, queryParams = params)
    }

    override suspend fun createAdminProduct(
        request: AdminSaveProductRequestDto
    ): AppResult<ApiResponse<AdminProductItemDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_PRODUCTS, request)

    override suspend fun updateAdminProduct(
        productId: Long,
        request: AdminSaveProductRequestDto
    ): AppResult<ApiResponse<AdminProductItemDto>> =
        apiClient.put(ApiConfig.Endpoints.adminProductUpdate(productId), request)

    override suspend fun toggleAdminProduct(
        productId: Long
    ): AppResult<ApiResponse<AdminProductItemDto>> =
        apiClient.patch(ApiConfig.Endpoints.adminProductToggle(productId))

    override suspend fun updateAdminProfile(
        request: AdminUpdateProfileRequestDto
    ): AppResult<ApiResponse<AdminDto>> =
        apiClient.put(ApiConfig.Endpoints.ADMIN_PROFILE, request)

    override suspend fun getAdminAccounts(
        role: String?,
        search: String?
    ): AppResult<ApiResponse<AdminAccountsPayloadDto>> {
        val params = buildMap {
            if (!role.isNullOrBlank() && role != "all") put("role", role)
            if (!search.isNullOrBlank()) put("search", search.trim())
        }
        return apiClient.get(path = ApiConfig.Endpoints.ADMIN_ACCOUNTS, queryParams = params)
    }

    override suspend fun createAdminAccount(
        request: AdminSaveAccountRequestDto
    ): AppResult<ApiResponse<AdminStaffAccountDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_ACCOUNTS, request)

    override suspend fun updateAdminAccount(
        accountId: Long,
        request: AdminSaveAccountRequestDto
    ): AppResult<ApiResponse<AdminStaffAccountDto>> =
        apiClient.put(ApiConfig.Endpoints.adminAccountUpdate(accountId), request)

    override suspend fun toggleAdminAccount(
        accountId: Long
    ): AppResult<ApiResponse<AdminStaffAccountDto>> =
        apiClient.patch(ApiConfig.Endpoints.adminAccountToggle(accountId))

    override suspend fun deleteAdminAccount(
        accountId: Long
    ): AppResult<ApiResponse<JsonElement?>> =
        apiClient.delete(ApiConfig.Endpoints.adminAccountDelete(accountId))

    override suspend fun lookupAdminCustomer(phone: String): AppResult<ApiResponse<AdminCustomerLookupDto?>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_CUSTOMERS_LOOKUP, mapOf("phone" to phone))

    override suspend fun createAdminOrder(request: AdminCreateOrderRequestDto): AppResult<ApiResponse<OrderDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_ORDERS, request)

    override suspend fun updateAdminCustomer(
        customerId: Long,
        request: AdminUpdateCustomerRequestDto
    ): AppResult<ApiResponse<JsonElement?>> =
        apiClient.put(ApiConfig.Endpoints.adminCustomerUpdate(customerId), request)

    override suspend fun getAdminBrands(): AppResult<ApiResponse<List<AdminBrandItemDto>>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_BRANDS)

    override suspend fun createAdminBrand(request: AdminSaveBrandRequestDto): AppResult<ApiResponse<AdminBrandItemDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_BRANDS, request)

    override suspend fun updateAdminBrand(brandId: Long, request: AdminSaveBrandRequestDto): AppResult<ApiResponse<AdminBrandItemDto>> =
        apiClient.put(ApiConfig.Endpoints.adminBrandUpdate(brandId), request)

    override suspend fun toggleAdminBrand(brandId: Long): AppResult<ApiResponse<AdminBrandItemDto>> =
        apiClient.patch(ApiConfig.Endpoints.adminBrandToggle(brandId))

    override suspend fun deleteAdminBrand(brandId: Long): AppResult<ApiResponse<JsonElement?>> =
        apiClient.delete(ApiConfig.Endpoints.adminBrandUpdate(brandId))

    override suspend fun getAdminCategories(): AppResult<ApiResponse<AdminCategoriesPayloadDto>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_CATEGORIES)

    override suspend fun createAdminCategory(request: AdminSaveCategoryRequestDto): AppResult<ApiResponse<AdminCategoryItemDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_CATEGORIES, request)

    override suspend fun updateAdminCategory(categoryId: Long, request: AdminSaveCategoryRequestDto): AppResult<ApiResponse<AdminCategoryItemDto>> =
        apiClient.put(ApiConfig.Endpoints.adminCategoryUpdate(categoryId), request)

    override suspend fun toggleAdminCategory(categoryId: Long): AppResult<ApiResponse<AdminCategoryItemDto>> =
        apiClient.patch(ApiConfig.Endpoints.adminCategoryToggle(categoryId))

    override suspend fun deleteAdminCategory(categoryId: Long): AppResult<ApiResponse<JsonElement?>> =
        apiClient.delete(ApiConfig.Endpoints.adminCategoryUpdate(categoryId))

    override suspend fun getAdminBanners(): AppResult<ApiResponse<List<AdminBannerItemDto>>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_BANNERS)

    override suspend fun createAdminBanner(request: AdminSaveBannerRequestDto): AppResult<ApiResponse<AdminBannerItemDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_BANNERS, request)

    override suspend fun toggleAdminBanner(bannerId: Long): AppResult<ApiResponse<AdminBannerItemDto>> =
        apiClient.patch(ApiConfig.Endpoints.adminBannerToggle(bannerId))

    override suspend fun deleteAdminBanner(bannerId: Long): AppResult<ApiResponse<JsonElement?>> =
        apiClient.delete(ApiConfig.Endpoints.adminBannerDelete(bannerId))

    override suspend fun getAdminSalesAccounts(): AppResult<ApiResponse<AdminSalesAccountsPayloadDto>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_SALES_ACCOUNTS)

    override suspend fun setAdminRiderLocation(
        riderId: Long,
        request: AdminSetRiderLocationRequestDto
    ): AppResult<ApiResponse<JsonElement?>> =
        apiClient.post(ApiConfig.Endpoints.adminRiderLocation(riderId), request)

    override suspend fun recordAdminManualSale(
        request: AdminManualSaleRequestDto
    ): AppResult<ApiResponse<JsonElement?>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_SALES_ACCOUNTS_MANUAL, request)

    override suspend fun getAdminDealerPurchases(): AppResult<ApiResponse<AdminDealerPurchasesPayloadDto>> =
        apiClient.get(ApiConfig.Endpoints.ADMIN_DEALER_PURCHASES)

    override suspend fun recordAdminDealerPurchase(
        request: AdminRecordDealerPurchaseRequestDto
    ): AppResult<ApiResponse<AdminDealerPurchaseItemDto>> =
        apiClient.post(ApiConfig.Endpoints.ADMIN_DEALER_PURCHASES, request)

    override suspend fun payAdminDealerPurchaseDue(
        purchaseId: Long,
        request: AdminPayDealerDueRequestDto
    ): AppResult<ApiResponse<AdminDealerPurchaseItemDto>> =
        apiClient.post(ApiConfig.Endpoints.adminDealerPurchasePayDue(purchaseId), request)

    override suspend fun deleteAdminDealerPurchase(purchaseId: Long): AppResult<ApiResponse<JsonElement?>> =
        apiClient.delete(ApiConfig.Endpoints.adminDealerPurchaseDelete(purchaseId))
}
