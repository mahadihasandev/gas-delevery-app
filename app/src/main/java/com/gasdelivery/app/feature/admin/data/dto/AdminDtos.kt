package com.gasdelivery.app.feature.admin.data.dto

import com.gasdelivery.app.feature.admin.domain.model.AdminAccountsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminBannerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandItem
import com.gasdelivery.app.feature.admin.domain.model.AdminBrandOption
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoriesPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminCategoryItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerItem
import com.gasdelivery.app.feature.admin.domain.model.AdminCustomerLookup
import com.gasdelivery.app.feature.admin.domain.model.AdminDashboardOverview
import com.gasdelivery.app.feature.admin.domain.model.AdminDealerProfitPeriodReport
import com.gasdelivery.app.feature.admin.domain.model.AdminDealerPurchaseItem
import com.gasdelivery.app.feature.admin.domain.model.AdminDealerPurchasesPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminOrdersPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminPaymentItem
import com.gasdelivery.app.feature.admin.domain.model.AdminPriceItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductItem
import com.gasdelivery.app.feature.admin.domain.model.AdminProductProfitLossRow
import com.gasdelivery.app.feature.admin.domain.model.AdminProductSalesRow
import com.gasdelivery.app.feature.admin.domain.model.AdminProductsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderItem
import com.gasdelivery.app.feature.admin.domain.model.AdminSalesAccountsPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminSalesPeriodReport
import com.gasdelivery.app.feature.admin.domain.model.AdminStaffAccount
import com.gasdelivery.app.feature.admin.domain.model.AdminRiderOption
import com.gasdelivery.app.feature.admin.domain.model.AdminTrackingOrderPin
import com.gasdelivery.app.feature.admin.domain.model.AdminTrackingPayload
import com.gasdelivery.app.feature.admin.domain.model.AdminTrackingRiderPin
import com.gasdelivery.app.feature.order.data.dto.OrderDto
import com.gasdelivery.app.feature.order.data.dto.toDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminDashboardOverviewDto(
    @SerialName("orders_by_status") val ordersByStatus: Map<String, Int> = emptyMap(),
    @SerialName("total_orders_today") val totalOrdersToday: Int = 0,
    @SerialName("delivered_count_today") val deliveredCountToday: Int = 0,
    @SerialName("revenue_today") val revenueToday: Double = 0.0,
    @SerialName("cash_collected_today") val cashCollectedToday: Double = 0.0,
    @SerialName("bkash_verified_today") val bkashVerifiedToday: Double = 0.0,
    @SerialName("bkash_pending_today") val bkashPendingToday: Double = 0.0,
    @SerialName("pending_bkash_count") val pendingBkashCount: Int = 0,
    @SerialName("pending_bkash_amount") val pendingBkashAmount: Double = 0.0,
    @SerialName("riders_on_duty") val ridersOnDuty: Int = 0,
    @SerialName("total_active_riders") val totalActiveRiders: Int = 0,
    @SerialName("total_cash_held_by_riders") val totalCashHeldByRiders: Double = 0.0,
    @SerialName("stale_prices_count") val stalePricesCount: Int = 0,
    @SerialName("recent_orders") val recentOrders: List<OrderDto> = emptyList()
)

@Serializable
data class AdminRiderOptionDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
    @SerialName("is_on_duty") val isOnDuty: Boolean = false,
    @SerialName("active_orders_count") val activeOrdersCount: Int = 0,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("is_fresh") val isFresh: Boolean = false,
    @SerialName("last_seen_human") val lastSeenHuman: String? = null
)

@Serializable
data class AdminOrdersPayloadDto(
    val orders: List<OrderDto> = emptyList(),
    @SerialName("active_riders") val activeRiders: List<AdminRiderOptionDto> = emptyList()
)

@Serializable
data class AdminAssignOrderRequestDto(
    @SerialName("rider_id") val riderId: Long
)

@Serializable
data class AdminCancelOrderRequestDto(
    val reason: String
)

@Serializable
data class AdminRiderItemDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    @SerialName("is_on_duty") val isOnDuty: Boolean = false,
    @SerialName("is_fresh") val isFresh: Boolean = false,
    @SerialName("active_orders_count") val activeOrdersCount: Int = 0,
    @SerialName("cash_in_hand") val cashInHand: Double = 0.0,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("last_location_at") val lastLocationAt: String? = null,
    @SerialName("last_seen_human") val lastSeenHuman: String = "No GPS ping yet"
)

@Serializable
data class AdminSettleCashRequestDto(
    val notes: String? = null
)

@Serializable
data class AdminSetRiderLocationRequestDto(
    val lat: Double,
    val lng: Double
)

@Serializable
data class AdminSettleCashResultDto(
    @SerialName("settlement_id") val settlementId: Long = 0,
    @SerialName("rider_id") val riderId: Long = 0,
    @SerialName("rider_name") val riderName: String = "",
    val amount: Double = 0.0,
    @SerialName("payments_count") val paymentsCount: Int = 0
)

@Serializable
data class AdminPaymentItemDto(
    val id: Long,
    @SerialName("order_code") val orderCode: String? = null,
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("customer_phone") val customerPhone: String? = null,
    @SerialName("collector_name") val collectorName: String? = null,
    val method: String = "cash",
    @SerialName("method_label") val methodLabel: String = "Cash",
    val status: String = "collected",
    @SerialName("status_label") val statusLabel: String = "Collected",
    val amount: Double = 0.0,
    @SerialName("bkash_trx_id") val bkashTrxId: String? = null,
    @SerialName("bkash_sender_phone") val bkashSenderPhone: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("collected_at") val collectedAt: String? = null,
    @SerialName("verified_at") val verifiedAt: String? = null
)

@Serializable
data class AdminRejectPaymentRequestDto(
    val reason: String
)

@Serializable
data class AdminPaymentReviewResultDto(
    val id: Long = 0,
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = ""
)

@Serializable
data class AdminPriceItemDto(
    val id: Long,
    val name: String,
    @SerialName("brand_name") val brandName: String? = null,
    val type: String = "refill",
    @SerialName("type_label") val typeLabel: String = "Refill",
    @SerialName("size_kg") val sizeKg: Double? = null,
    @SerialName("current_price") val currentPrice: Double = 0.0,
    @SerialName("is_stale") val isStale: Boolean = false,
    @SerialName("price_updated_at") val priceUpdatedAt: String? = null
)

@Serializable
data class AdminPriceUpdateItemDto(
    @SerialName("product_id") val productId: Long,
    val price: Double
)

@Serializable
data class AdminUpdatePricesRequestDto(
    val items: List<AdminPriceUpdateItemDto>
)

@Serializable
data class AdminUpdatePricesResultDto(
    @SerialName("updated_count") val updatedCount: Int = 0
)

@Serializable
data class AdminTrackingRiderPinDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
    @SerialName("is_on_duty") val isOnDuty: Boolean = false,
    @SerialName("is_fresh") val isFresh: Boolean = false,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("last_location_at") val lastLocationAt: String? = null,
    @SerialName("last_seen_human") val lastSeenHuman: String = "No GPS ping yet",
    @SerialName("active_orders_count") val activeOrdersCount: Int = 0,
    @SerialName("current_order_code") val currentOrderCode: String? = null,
    @SerialName("current_order_area") val currentOrderArea: String? = null,
    @SerialName("current_customer_name") val currentCustomerName: String? = null
)

@Serializable
data class AdminTrackingOrderPinDto(
    val code: String,
    val status: String = "pending",
    @SerialName("status_label") val statusLabel: String = "Pending",
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("customer_phone") val customerPhone: String? = null,
    val address: String? = null,
    val area: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val total: Double = 0.0,
    @SerialName("rider_name") val riderName: String? = null
)

@Serializable
data class AdminTrackingPayloadDto(
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("stale_after_minutes") val staleAfterMinutes: Int = 5,
    val riders: List<AdminTrackingRiderPinDto> = emptyList(),
    val orders: List<AdminTrackingOrderPinDto> = emptyList()
)

@Serializable
data class AdminCustomerItemDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val area: String? = null,
    val address: String? = null,
    @SerialName("orders_count") val ordersCount: Int = 0,
    @SerialName("total_spent") val totalSpent: Double = 0.0,
    @SerialName("google_connected") val googleConnected: Boolean = false,
    @SerialName("has_push_token") val hasPushToken: Boolean = false,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("last_login_at") val lastLoginAt: String? = null
)

fun AdminDashboardOverviewDto.toDomain(): AdminDashboardOverview = AdminDashboardOverview(
    ordersByStatus = ordersByStatus,
    totalOrdersToday = totalOrdersToday,
    deliveredCountToday = deliveredCountToday,
    revenueToday = revenueToday,
    cashCollectedToday = cashCollectedToday,
    bkashVerifiedToday = bkashVerifiedToday,
    bkashPendingToday = bkashPendingToday,
    pendingBkashCount = pendingBkashCount,
    pendingBkashAmount = pendingBkashAmount,
    ridersOnDuty = ridersOnDuty,
    totalActiveRiders = totalActiveRiders,
    totalCashHeldByRiders = totalCashHeldByRiders,
    stalePricesCount = stalePricesCount,
    recentOrders = recentOrders.map { it.toDomain() }
)

fun AdminOrdersPayloadDto.toDomain(): AdminOrdersPayload = AdminOrdersPayload(
    orders = orders.map { it.toDomain() },
    activeRiders = activeRiders.map {
        AdminRiderOption(
            id = it.id,
            name = it.name,
            phone = it.phone,
            isOnDuty = it.isOnDuty,
            activeOrdersCount = it.activeOrdersCount,
            lat = it.lat,
            lng = it.lng,
            isFresh = it.isFresh,
            lastSeenHuman = it.lastSeenHuman
        )
    }
)

fun AdminRiderItemDto.toDomain(): AdminRiderItem = AdminRiderItem(
    id = id,
    name = name,
    phone = phone,
    email = email,
    isOnDuty = isOnDuty,
    isFresh = isFresh,
    activeOrdersCount = activeOrdersCount,
    cashInHand = cashInHand,
    lat = lat,
    lng = lng,
    lastLocationAt = lastLocationAt,
    lastSeenHuman = lastSeenHuman
)

fun AdminPaymentItemDto.toDomain(): AdminPaymentItem = AdminPaymentItem(
    id = id,
    orderCode = orderCode,
    customerName = customerName,
    customerPhone = customerPhone,
    collectorName = collectorName,
    method = method,
    methodLabel = methodLabel,
    status = status,
    statusLabel = statusLabel,
    amount = amount,
    bkashTrxId = bkashTrxId,
    bkashSenderPhone = bkashSenderPhone,
    rejectionReason = rejectionReason,
    collectedAt = collectedAt,
    verifiedAt = verifiedAt
)

fun AdminPriceItemDto.toDomain(): AdminPriceItem = AdminPriceItem(
    id = id,
    name = name,
    brandName = brandName,
    type = type,
    typeLabel = typeLabel,
    sizeKg = sizeKg,
    currentPrice = currentPrice,
    isStale = isStale,
    priceUpdatedAt = priceUpdatedAt
)

fun AdminTrackingPayloadDto.toDomain(): AdminTrackingPayload = AdminTrackingPayload(
    updatedAt = updatedAt,
    staleAfterMinutes = staleAfterMinutes,
    riders = riders.map {
        AdminTrackingRiderPin(
            id = it.id,
            name = it.name,
            phone = it.phone,
            isOnDuty = it.isOnDuty,
            isFresh = it.isFresh,
            lat = it.lat,
            lng = it.lng,
            lastSeenHuman = it.lastSeenHuman,
            activeOrdersCount = it.activeOrdersCount,
            currentOrderCode = it.currentOrderCode,
            currentOrderArea = it.currentOrderArea,
            currentCustomerName = it.currentCustomerName
        )
    },
    orders = orders.map {
        AdminTrackingOrderPin(
            code = it.code,
            status = it.status,
            statusLabel = it.statusLabel,
            customerName = it.customerName,
            customerPhone = it.customerPhone,
            address = it.address,
            area = it.area,
            lat = it.lat,
            lng = it.lng,
            total = it.total,
            riderName = it.riderName
        )
    }
)

@Serializable
data class AdminBrandOptionDto(
    val id: Long,
    val name: String
)

@Serializable
data class AdminProductItemDto(
    val id: Long,
    @SerialName("brand_id") val brandId: Long? = null,
    @SerialName("brand_name") val brandName: String? = null,
    val name: String,
    val sku: String = "",
    val type: String = "refill",
    @SerialName("type_label") val typeLabel: String = "Refill",
    @SerialName("size_kg") val sizeKg: Double? = null,
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("current_price") val currentPrice: Double = 0.0,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("is_stale") val isStale: Boolean = false
)

@Serializable
data class AdminProductsPayloadDto(
    val products: List<AdminProductItemDto> = emptyList(),
    val brands: List<AdminBrandOptionDto> = emptyList()
)

@Serializable
data class AdminSaveProductRequestDto(
    @SerialName("brand_id") val brandId: Long? = null,
    val type: String,
    val name: String,
    val sku: String? = null,
    @SerialName("size_kg") val sizeKg: Double? = null,
    val description: String? = null,
    @SerialName("image_data") val imageData: String? = null,
    @SerialName("current_price") val currentPrice: Double,
    @SerialName("is_active") val isActive: Boolean = true
)

fun AdminProductItemDto.toDomain(): AdminProductItem = AdminProductItem(
    id = id,
    brandId = brandId,
    brandName = brandName,
    name = name,
    sku = sku,
    type = type,
    typeLabel = typeLabel,
    sizeKg = sizeKg,
    description = description,
    imageUrl = imageUrl,
    currentPrice = currentPrice,
    isActive = isActive,
    isStale = isStale
)

fun AdminProductsPayloadDto.toDomain(): AdminProductsPayload = AdminProductsPayload(
    products = products.map { it.toDomain() },
    brands = brands.map { AdminBrandOption(id = it.id, name = it.name) }
)

@Serializable
data class AdminUpdateProfileRequestDto(
    val name: String,
    val phone: String? = null,
    @SerialName("current_password") val currentPassword: String? = null,
    @SerialName("new_password") val newPassword: String? = null
)

@Serializable
data class AdminStaffAccountDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String? = null,
    val role: String = "rider",
    @SerialName("role_label") val roleLabel: String = "Delivery Man",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("is_self") val isSelf: Boolean = false,
    @SerialName("active_orders_count") val activeOrdersCount: Int = 0,
    val permissions: List<String> = emptyList()
)

@Serializable
data class AdminAccountsPayloadDto(
    val accounts: List<AdminStaffAccountDto> = emptyList(),
    @SerialName("defaults_by_role") val defaultsByRole: Map<String, List<String>> = emptyMap(),
    @SerialName("allowed_by_role") val allowedByRole: Map<String, List<String>> = emptyMap(),
    @SerialName("permission_labels") val permissionLabels: Map<String, String> = emptyMap()
)

@Serializable
data class AdminSaveAccountRequestDto(
    val name: String,
    val email: String,
    val phone: String? = null,
    val role: String,
    val password: String? = null,
    val permissions: List<String>? = null,
    @SerialName("is_active") val isActive: Boolean = true
)

fun AdminStaffAccountDto.toDomain(): AdminStaffAccount = AdminStaffAccount(
    id = id,
    name = name,
    email = email,
    phone = phone,
    role = role,
    roleLabel = roleLabel,
    isActive = isActive,
    isSelf = isSelf,
    activeOrdersCount = activeOrdersCount,
    permissions = permissions.toSet()
)

fun AdminAccountsPayloadDto.toDomain(): AdminAccountsPayload = AdminAccountsPayload(
    accounts = accounts.map { it.toDomain() },
    defaultsByRole = defaultsByRole,
    allowedByRole = allowedByRole,
    permissionLabels = permissionLabels
)

@Serializable
data class AdminCustomerLookupDto(
    val id: Long,
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val area: String? = null,
    val landmark: String? = null
)

@Serializable
data class AdminCreateOrderItemDto(
    @SerialName("product_id") val productId: Long,
    val quantity: Int
)

@Serializable
data class AdminCreateOrderRequestDto(
    @SerialName("customer_name") val customerName: String,
    @SerialName("customer_phone") val customerPhone: String,
    @SerialName("delivery_address") val deliveryAddress: String,
    @SerialName("delivery_area") val deliveryArea: String? = null,
    @SerialName("delivery_landmark") val deliveryLandmark: String? = null,
    val items: List<AdminCreateOrderItemDto>,
    @SerialName("delivery_fee") val deliveryFee: Double = 0.0,
    val discount: Double = 0.0,
    @SerialName("rider_id") val riderId: Long? = null,
    val notes: String? = null
)

@Serializable
data class AdminUpdateCustomerRequestDto(
    val name: String,
    val phone: String,
    val address: String,
    val area: String? = null,
    val landmark: String? = null
)

@Serializable
data class AdminBrandItemDto(
    val id: Long,
    val name: String,
    val slug: String = "",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("products_count") val productsCount: Int = 0
)

@Serializable
data class AdminSaveBrandRequestDto(
    val name: String,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class AdminCategoryItemDto(
    val id: Long,
    @SerialName("parent_id") val parentId: Long? = null,
    val name: String,
    val subtitle: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_accordion") val isAccordion: Boolean = false,
    @SerialName("filter_type") val filterType: String = "refill",
    @SerialName("brand_id") val brandId: Long? = null,
    @SerialName("brand_name") val brandName: String? = null,
    @SerialName("search_keyword") val searchKeyword: String? = null,
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("children_count") val childrenCount: Int = 0
)

@Serializable
data class AdminCategoriesPayloadDto(
    val categories: List<AdminCategoryItemDto> = emptyList(),
    val brands: List<AdminBrandOptionDto> = emptyList()
)

@Serializable
data class AdminSaveCategoryRequestDto(
    val name: String,
    val subtitle: String? = null,
    @SerialName("is_accordion") val isAccordion: Boolean = false,
    @SerialName("filter_type") val filterType: String = "refill",
    @SerialName("brand_id") val brandId: Long? = null,
    @SerialName("search_keyword") val searchKeyword: String? = null,
    @SerialName("image_data") val imageData: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("sort_order") val sortOrder: Int? = null
)

@Serializable
data class AdminBannerItemDto(
    val id: Long,
    val tag: String? = null,
    val title: String,
    val subtitle: String? = null,
    @SerialName("cta_label") val ctaLabel: String? = null,
    @SerialName("action_type") val actionType: String = "refill",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class AdminSaveBannerRequestDto(
    val title: String,
    val tag: String? = null,
    val subtitle: String? = null,
    @SerialName("cta_label") val ctaLabel: String? = null,
    @SerialName("action_type") val actionType: String = "refill",
    @SerialName("image_data") val imageData: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("sort_order") val sortOrder: Int? = null
)

fun AdminCustomerLookupDto.toDomain(): AdminCustomerLookup = AdminCustomerLookup(
    id = id, name = name, phone = phone, address = address, area = area, landmark = landmark
)

fun AdminBrandItemDto.toDomain(): AdminBrandItem = AdminBrandItem(
    id = id, name = name, slug = slug, isActive = isActive, productsCount = productsCount
)

fun AdminCategoryItemDto.toDomain(): AdminCategoryItem = AdminCategoryItem(
    id = id, parentId = parentId, name = name, subtitle = subtitle, imageUrl = imageUrl,
    isAccordion = isAccordion, filterType = filterType, brandId = brandId, brandName = brandName,
    searchKeyword = searchKeyword, sortOrder = sortOrder, isActive = isActive, childrenCount = childrenCount
)

fun AdminCategoriesPayloadDto.toDomain(): AdminCategoriesPayload = AdminCategoriesPayload(
    categories = categories.map { it.toDomain() },
    brands = brands.map { AdminBrandOption(id = it.id, name = it.name) }
)

fun AdminBannerItemDto.toDomain(): AdminBannerItem = AdminBannerItem(
    id = id, tag = tag, title = title, subtitle = subtitle, ctaLabel = ctaLabel,
    actionType = actionType, imageUrl = imageUrl, sortOrder = sortOrder, isActive = isActive
)

fun AdminCustomerItemDto.toDomain(): AdminCustomerItem = AdminCustomerItem(
    id = id,
    name = name,
    phone = phone,
    email = email,
    area = area,
    address = address,
    ordersCount = ordersCount,
    totalSpent = totalSpent,
    googleConnected = googleConnected,
    hasPushToken = hasPushToken,
    avatarUrl = avatarUrl,
    lastLoginAt = lastLoginAt
)

@Serializable
data class AdminProductSalesRowDto(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("product_type") val productType: String = "refill",
    @SerialName("type_label") val typeLabel: String = "Refill",
    @SerialName("qty_sold") val qtySold: Int = 0,
    @SerialName("orders_count") val ordersCount: Int = 0,
    @SerialName("avg_unit_price") val avgUnitPrice: Double = 0.0,
    @SerialName("total_sales") val totalSales: Double = 0.0
)

@Serializable
data class AdminSalesPeriodReportDto(
    @SerialName("orders_count") val ordersCount: Int = 0,
    @SerialName("delivered_count") val deliveredCount: Int = 0,
    @SerialName("total_qty") val totalQty: Int = 0,
    @SerialName("items_subtotal") val itemsSubtotal: Double = 0.0,
    @SerialName("delivery_fees") val deliveryFees: Double = 0.0,
    val discounts: Double = 0.0,
    @SerialName("net_revenue") val netRevenue: Double = 0.0,
    val items: List<AdminProductSalesRowDto> = emptyList()
)

@Serializable
data class AdminSalesAccountsPayloadDto(
    @SerialName("generated_at") val generatedAt: String? = null,
    @SerialName("today_label") val todayLabel: String = "",
    @SerialName("month_label") val monthLabel: String = "",
    val today: AdminSalesPeriodReportDto = AdminSalesPeriodReportDto(),
    @SerialName("this_month") val thisMonth: AdminSalesPeriodReportDto = AdminSalesPeriodReportDto(),
    @SerialName("all_time") val allTime: AdminSalesPeriodReportDto = AdminSalesPeriodReportDto()
)

fun AdminSalesPeriodReportDto.toDomain(): AdminSalesPeriodReport = AdminSalesPeriodReport(
    ordersCount = ordersCount,
    deliveredCount = deliveredCount,
    totalQty = totalQty,
    itemsSubtotal = itemsSubtotal,
    deliveryFees = deliveryFees,
    discounts = discounts,
    netRevenue = netRevenue,
    items = items.map {
        AdminProductSalesRow(
            productId = it.productId,
            productName = it.productName,
            productType = it.productType,
            typeLabel = it.typeLabel,
            qtySold = it.qtySold,
            ordersCount = it.ordersCount,
            avgUnitPrice = it.avgUnitPrice,
            totalSales = it.totalSales
        )
    }
)

fun AdminSalesAccountsPayloadDto.toDomain(): AdminSalesAccountsPayload = AdminSalesAccountsPayload(
    generatedAt = generatedAt,
    todayLabel = todayLabel,
    monthLabel = monthLabel,
    today = today.toDomain(),
    thisMonth = thisMonth.toDomain(),
    allTime = allTime.toDomain()
)

@Serializable
data class AdminManualSaleRequestDto(
    @SerialName("product_id") val productId: Long,
    val quantity: Int,
    @SerialName("unit_price") val unitPrice: Double? = null,
    @SerialName("payment_method") val paymentMethod: String = "cash",
    @SerialName("buyer_name") val buyerName: String? = null,
    val notes: String? = null
)

@Serializable
data class AdminDealerPurchaseItemDto(
    val id: Long,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("product_type") val productType: String = "refill",
    @SerialName("type_label") val typeLabel: String = "Refill",
    @SerialName("dealer_name") val dealerName: String? = null,
    @SerialName("van_number") val vanNumber: String? = null,
    @SerialName("invoice_no") val invoiceNo: String? = null,
    val quantity: Int = 0,
    @SerialName("empty_returned") val emptyReturned: Int = 0,
    @SerialName("unit_buy_price") val unitBuyPrice: Double = 0.0,
    @SerialName("van_fare") val vanFare: Double = 0.0,
    @SerialName("total_cost") val totalCost: Double = 0.0,
    @SerialName("payment_method") val paymentMethod: String = "cash",
    @SerialName("paid_amount") val paidAmount: Double = 0.0,
    @SerialName("due_amount") val dueAmount: Double = 0.0,
    @SerialName("purchased_at") val purchasedAt: String? = null,
    @SerialName("purchased_at_label") val purchasedAtLabel: String? = null,
    val notes: String? = null,
    @SerialName("current_sell_price") val currentSellPrice: Double? = null
)

@Serializable
data class AdminProductProfitLossRowDto(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("product_type") val productType: String = "refill",
    @SerialName("type_label") val typeLabel: String = "Refill",
    @SerialName("bought_qty") val boughtQty: Int = 0,
    @SerialName("empty_returned") val emptyReturned: Int = 0,
    @SerialName("avg_buy_cost") val avgBuyCost: Double = 0.0,
    @SerialName("has_buy_cost") val hasBuyCost: Boolean = false,
    @SerialName("total_bought_cost") val totalBoughtCost: Double = 0.0,
    @SerialName("sold_qty") val soldQty: Int = 0,
    @SerialName("avg_sell_price") val avgSellPrice: Double = 0.0,
    @SerialName("total_sold_revenue") val totalSoldRevenue: Double = 0.0,
    @SerialName("qty_diff") val qtyDiff: Int = 0,
    @SerialName("sold_cost_basis") val soldCostBasis: Double = 0.0,
    @SerialName("profit_loss") val profitLoss: Double = 0.0,
    @SerialName("cash_diff") val cashDiff: Double = 0.0
)

@Serializable
data class AdminDealerProfitPeriodReportDto(
    @SerialName("trips_count") val tripsCount: Int = 0,
    @SerialName("orders_count") val ordersCount: Int = 0,
    @SerialName("bought_qty") val boughtQty: Int = 0,
    @SerialName("empty_returned_qty") val emptyReturnedQty: Int = 0,
    @SerialName("bought_subtotal") val boughtSubtotal: Double = 0.0,
    @SerialName("van_fare_total") val vanFareTotal: Double = 0.0,
    @SerialName("total_bought_cost") val totalBoughtCost: Double = 0.0,
    @SerialName("total_paid") val totalPaid: Double = 0.0,
    @SerialName("total_due") val totalDue: Double = 0.0,
    @SerialName("sold_qty") val soldQty: Int = 0,
    @SerialName("total_sold_revenue") val totalSoldRevenue: Double = 0.0,
    @SerialName("qty_diff") val qtyDiff: Int = 0,
    @SerialName("estimated_sold_cost") val estimatedSoldCost: Double = 0.0,
    @SerialName("gross_profit") val grossProfit: Double = 0.0,
    @SerialName("cash_flow_diff") val cashFlowDiff: Double = 0.0,
    @SerialName("profit_margin_pct") val profitMarginPct: Double = 0.0,
    val products: List<AdminProductProfitLossRowDto> = emptyList()
)

@Serializable
data class AdminDealerPurchasesPayloadDto(
    @SerialName("generated_at") val generatedAt: String? = null,
    @SerialName("today_label") val todayLabel: String = "",
    @SerialName("month_label") val monthLabel: String = "",
    val today: AdminDealerProfitPeriodReportDto = AdminDealerProfitPeriodReportDto(),
    @SerialName("this_month") val thisMonth: AdminDealerProfitPeriodReportDto = AdminDealerProfitPeriodReportDto(),
    @SerialName("all_time") val allTime: AdminDealerProfitPeriodReportDto = AdminDealerProfitPeriodReportDto(),
    @SerialName("recent_purchases") val recentPurchases: List<AdminDealerPurchaseItemDto> = emptyList()
)

@Serializable
data class AdminRecordDealerPurchaseRequestDto(
    @SerialName("product_id") val productId: Long,
    val quantity: Int,
    @SerialName("empty_returned") val emptyReturned: Int = 0,
    @SerialName("unit_buy_price") val unitBuyPrice: Double,
    @SerialName("van_fare") val vanFare: Double = 0.0,
    @SerialName("dealer_name") val dealerName: String? = null,
    @SerialName("van_number") val vanNumber: String? = null,
    @SerialName("invoice_no") val invoiceNo: String? = null,
    @SerialName("payment_method") val paymentMethod: String = "cash",
    @SerialName("paid_amount") val paidAmount: Double? = null,
    val notes: String? = null
)

@Serializable
data class AdminPayDealerDueRequestDto(
    val amount: Double? = null,
    @SerialName("payment_method") val paymentMethod: String = "cash"
)

fun AdminDealerPurchaseItemDto.toDomain(): AdminDealerPurchaseItem = AdminDealerPurchaseItem(
    id = id,
    productId = productId,
    productName = productName,
    productType = productType,
    typeLabel = typeLabel,
    dealerName = dealerName,
    vanNumber = vanNumber,
    invoiceNo = invoiceNo,
    quantity = quantity,
    emptyReturned = emptyReturned,
    unitBuyPrice = unitBuyPrice,
    vanFare = vanFare,
    totalCost = totalCost,
    paymentMethod = paymentMethod,
    paidAmount = paidAmount,
    dueAmount = dueAmount,
    purchasedAt = purchasedAt,
    purchasedAtLabel = purchasedAtLabel,
    notes = notes,
    currentSellPrice = currentSellPrice
)

fun AdminDealerProfitPeriodReportDto.toDomain(): AdminDealerProfitPeriodReport = AdminDealerProfitPeriodReport(
    tripsCount = tripsCount,
    ordersCount = ordersCount,
    boughtQty = boughtQty,
    emptyReturnedQty = emptyReturnedQty,
    boughtSubtotal = boughtSubtotal,
    vanFareTotal = vanFareTotal,
    totalBoughtCost = totalBoughtCost,
    totalPaid = totalPaid,
    totalDue = totalDue,
    soldQty = soldQty,
    totalSoldRevenue = totalSoldRevenue,
    qtyDiff = qtyDiff,
    estimatedSoldCost = estimatedSoldCost,
    grossProfit = grossProfit,
    cashFlowDiff = cashFlowDiff,
    profitMarginPct = profitMarginPct,
    products = products.map {
        AdminProductProfitLossRow(
            productId = it.productId,
            productName = it.productName,
            productType = it.productType,
            typeLabel = it.typeLabel,
            boughtQty = it.boughtQty,
            emptyReturned = it.emptyReturned,
            avgBuyCost = it.avgBuyCost,
            hasBuyCost = it.hasBuyCost,
            totalBoughtCost = it.totalBoughtCost,
            soldQty = it.soldQty,
            avgSellPrice = it.avgSellPrice,
            totalSoldRevenue = it.totalSoldRevenue,
            qtyDiff = it.qtyDiff,
            soldCostBasis = it.soldCostBasis,
            profitLoss = it.profitLoss,
            cashDiff = it.cashDiff
        )
    }
)

fun AdminDealerPurchasesPayloadDto.toDomain(): AdminDealerPurchasesPayload = AdminDealerPurchasesPayload(
    generatedAt = generatedAt,
    todayLabel = todayLabel,
    monthLabel = monthLabel,
    today = today.toDomain(),
    thisMonth = thisMonth.toDomain(),
    allTime = allTime.toDomain(),
    recentPurchases = recentPurchases.map { it.toDomain() }
)
