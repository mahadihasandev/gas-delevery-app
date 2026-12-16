package com.gasdelivery.app.feature.admin.domain.model

import com.gasdelivery.app.feature.order.domain.model.Order

data class AdminDashboardOverview(
    val ordersByStatus: Map<String, Int>,
    val totalOrdersToday: Int,
    val deliveredCountToday: Int,
    val revenueToday: Double,
    val cashCollectedToday: Double,
    val bkashVerifiedToday: Double,
    val bkashPendingToday: Double,
    val pendingBkashCount: Int,
    val pendingBkashAmount: Double,
    val ridersOnDuty: Int,
    val totalActiveRiders: Int,
    val totalCashHeldByRiders: Double,
    val stalePricesCount: Int,
    val recentOrders: List<Order>
)

data class AdminRiderOption(
    val id: Long,
    val name: String,
    val phone: String?,
    val isOnDuty: Boolean,
    val activeOrdersCount: Int,
    val lat: Double? = null,
    val lng: Double? = null,
    val isFresh: Boolean = false,
    val lastSeenHuman: String? = null
)

data class AdminOrdersPayload(
    val orders: List<Order>,
    val activeRiders: List<AdminRiderOption>
)

data class AdminRiderItem(
    val id: Long,
    val name: String,
    val phone: String?,
    val email: String?,
    val isOnDuty: Boolean,
    val isFresh: Boolean,
    val activeOrdersCount: Int,
    val cashInHand: Double,
    val lat: Double?,
    val lng: Double?,
    val lastLocationAt: String?,
    val lastSeenHuman: String
)

data class AdminPaymentItem(
    val id: Long,
    val orderCode: String?,
    val customerName: String?,
    val customerPhone: String?,
    val collectorName: String?,
    val method: String,
    val methodLabel: String,
    val status: String,
    val statusLabel: String,
    val amount: Double,
    val bkashTrxId: String?,
    val bkashSenderPhone: String?,
    val rejectionReason: String?,
    val collectedAt: String?,
    val verifiedAt: String?
)

data class AdminPriceItem(
    val id: Long,
    val name: String,
    val brandName: String?,
    val type: String,
    val typeLabel: String,
    val sizeKg: Double?,
    val currentPrice: Double,
    val isStale: Boolean,
    val priceUpdatedAt: String?
)

data class AdminTrackingRiderPin(
    val id: Long,
    val name: String,
    val phone: String?,
    val isOnDuty: Boolean,
    val isFresh: Boolean,
    val lat: Double?,
    val lng: Double?,
    val lastSeenHuman: String,
    val activeOrdersCount: Int,
    val currentOrderCode: String?,
    val currentOrderArea: String?,
    val currentCustomerName: String?
)

data class AdminTrackingOrderPin(
    val code: String,
    val status: String,
    val statusLabel: String,
    val customerName: String?,
    val customerPhone: String?,
    val address: String?,
    val area: String?,
    val lat: Double?,
    val lng: Double?,
    val total: Double,
    val riderName: String?
)

data class AdminTrackingPayload(
    val updatedAt: String?,
    val staleAfterMinutes: Int,
    val riders: List<AdminTrackingRiderPin>,
    val orders: List<AdminTrackingOrderPin>
)

data class AdminCustomerItem(
    val id: Long,
    val name: String,
    val phone: String?,
    val email: String?,
    val area: String?,
    val address: String?,
    val ordersCount: Int,
    val totalSpent: Double,
    val googleConnected: Boolean,
    val hasPushToken: Boolean,
    val avatarUrl: String?,
    val lastLoginAt: String?
)

data class AdminBrandOption(
    val id: Long,
    val name: String
)

data class AdminProductItem(
    val id: Long,
    val brandId: Long?,
    val brandName: String?,
    val name: String,
    val sku: String,
    val type: String,
    val typeLabel: String,
    val sizeKg: Double?,
    val description: String?,
    val imageUrl: String?,
    val currentPrice: Double,
    val isActive: Boolean,
    val isStale: Boolean
)

data class AdminProductsPayload(
    val products: List<AdminProductItem>,
    val brands: List<AdminBrandOption>
)

data class AdminSaveProductInput(
    val brandId: Long?,
    val type: String,
    val name: String,
    val sku: String? = null,
    val sizeKg: Double?,
    val description: String?,
    val imageData: String? = null,
    val currentPrice: Double,
    val isActive: Boolean = true
)

data class AdminUpdateProfileInput(
    val name: String,
    val phone: String?,
    val currentPassword: String? = null,
    val newPassword: String? = null
)

data class AdminStaffAccount(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val role: String,
    val roleLabel: String,
    val isActive: Boolean,
    val isSelf: Boolean,
    val activeOrdersCount: Int,
    val permissions: Set<String>
)

data class AdminAccountsPayload(
    val accounts: List<AdminStaffAccount>,
    val defaultsByRole: Map<String, List<String>>,
    val allowedByRole: Map<String, List<String>>,
    val permissionLabels: Map<String, String>
)

data class AdminSaveAccountInput(
    val name: String,
    val email: String,
    val phone: String?,
    val role: String,
    val password: String? = null,
    val permissions: List<String>? = null,
    val isActive: Boolean = true
)

data class AdminCustomerLookup(
    val id: Long,
    val name: String,
    val phone: String,
    val address: String,
    val area: String?,
    val landmark: String?
)

data class AdminCreateOrderItemInput(
    val productId: Long,
    val quantity: Int
)

data class AdminCreateOrderInput(
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val deliveryArea: String?,
    val deliveryLandmark: String?,
    val items: List<AdminCreateOrderItemInput>,
    val deliveryFee: Double = 0.0,
    val discount: Double = 0.0,
    val riderId: Long? = null,
    val notes: String? = null
)

data class AdminUpdateCustomerInput(
    val name: String,
    val phone: String,
    val address: String,
    val area: String?,
    val landmark: String?
)

data class AdminBrandItem(
    val id: Long,
    val name: String,
    val slug: String,
    val isActive: Boolean,
    val productsCount: Int
)

data class AdminCategoryItem(
    val id: Long,
    val parentId: Long?,
    val name: String,
    val subtitle: String?,
    val imageUrl: String?,
    val isAccordion: Boolean,
    val filterType: String,
    val brandId: Long?,
    val brandName: String?,
    val searchKeyword: String?,
    val sortOrder: Int,
    val isActive: Boolean,
    val childrenCount: Int
)

data class AdminCategoriesPayload(
    val categories: List<AdminCategoryItem>,
    val brands: List<AdminBrandOption>
)

data class AdminSaveCategoryInput(
    val name: String,
    val subtitle: String?,
    val isAccordion: Boolean,
    val filterType: String,
    val brandId: Long?,
    val searchKeyword: String?,
    val imageData: String? = null,
    val imageUrl: String? = null,
    val sortOrder: Int? = null
)

data class AdminBannerItem(
    val id: Long,
    val tag: String?,
    val title: String,
    val subtitle: String?,
    val ctaLabel: String?,
    val actionType: String,
    val imageUrl: String?,
    val sortOrder: Int,
    val isActive: Boolean
)

data class AdminSaveBannerInput(
    val title: String,
    val tag: String?,
    val subtitle: String?,
    val ctaLabel: String?,
    val actionType: String,
    val imageData: String? = null,
    val imageUrl: String? = null,
    val sortOrder: Int? = null
)

data class AdminProductSalesRow(
    val productId: Long?,
    val productName: String,
    val productType: String,
    val typeLabel: String,
    val qtySold: Int,
    val ordersCount: Int,
    val avgUnitPrice: Double,
    val totalSales: Double
)

data class AdminSalesPeriodReport(
    val ordersCount: Int = 0,
    val deliveredCount: Int = 0,
    val totalQty: Int = 0,
    val itemsSubtotal: Double = 0.0,
    val deliveryFees: Double = 0.0,
    val discounts: Double = 0.0,
    val netRevenue: Double = 0.0,
    val items: List<AdminProductSalesRow> = emptyList()
)

data class AdminSalesAccountsPayload(
    val generatedAt: String? = null,
    val todayLabel: String = "",
    val monthLabel: String = "",
    val today: AdminSalesPeriodReport = AdminSalesPeriodReport(),
    val thisMonth: AdminSalesPeriodReport = AdminSalesPeriodReport(),
    val allTime: AdminSalesPeriodReport = AdminSalesPeriodReport()
)

data class AdminManualSaleInput(
    val productId: Long,
    val quantity: Int,
    val unitPrice: Double? = null,
    val paymentMethod: String = "cash",
    val buyerName: String? = null,
    val notes: String? = null
)
