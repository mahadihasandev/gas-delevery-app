package com.gasdelivery.app.core.network

import com.gasdelivery.app.BuildConfig

/**
 * Single source of truth for API configuration and endpoint paths.
 */
object ApiConfig {
    val baseUrl: String = BuildConfig.BASE_URL.trimEnd('/') + "/"
    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 30L

    object Endpoints {
        const val HEALTH = "health"
        const val CATALOG = "v1/catalog"
        const val UNIFIED_LOGIN = "v1/auth/login"
        const val PROFILE_AVATAR = "v1/profile/avatar"
        const val FCM_TOKEN = "v1/fcm-token"

        // Customer endpoints
        const val CUSTOMER_REGISTER = "v1/customer/auth/register"
        const val CUSTOMER_LOGIN = "v1/customer/auth/login"
        const val CUSTOMER_GOOGLE = "v1/customer/auth/google"
        const val CUSTOMER_LOGOUT = "v1/customer/auth/logout"
        const val CUSTOMER_RESEND_VERIFICATION = "v1/customer/auth/email/resend"
        const val CUSTOMER_ME = "v1/customer/me"
        const val CUSTOMER_PROFILE = "v1/customer/profile"
        const val CUSTOMER_ORDERS = "v1/customer/orders"

        fun customerOrderDetail(code: String): String = "v1/customer/orders/$code"
        fun customerOrderTracking(code: String): String = "v1/customer/orders/$code/tracking"
        fun customerOrderCancel(code: String): String = "v1/customer/orders/$code/cancel"

        // Rider endpoints
        const val LOGIN = "v1/rider/auth/login"
        const val LOGOUT = "v1/rider/auth/logout"
        const val ME = "v1/rider/me"
        const val SUMMARY_TODAY = "v1/rider/summary/today"
        const val DUTY_START = "v1/rider/duty/start"
        const val DUTY_END = "v1/rider/duty/end"
        const val LOCATIONS = "v1/rider/locations"
        const val ORDERS = "v1/rider/orders"
        const val PRODUCTS = "v1/products"

        fun orderDetail(code: String): String = "v1/rider/orders/$code"
        fun startOrderDelivery(code: String): String = "v1/rider/orders/$code/start"
        fun rejectOrderAssignment(code: String): String = "v1/rider/orders/$code/reject"
        fun deliverOrder(code: String): String = "v1/rider/orders/$code/deliver"

        // Admin & Manager Dashboard endpoints
        const val ADMIN_LOGOUT = "v1/admin/auth/logout"
        const val ADMIN_ME = "v1/admin/me"
        const val ADMIN_PROFILE = "v1/admin/profile"
        const val ADMIN_ACCOUNTS = "v1/admin/accounts"
        const val ADMIN_DASHBOARD = "v1/admin/dashboard"
        const val ADMIN_SALES_ACCOUNTS = "v1/admin/sales-accounts"
        const val ADMIN_SALES_ACCOUNTS_MANUAL = "v1/admin/sales-accounts/manual"
        const val ADMIN_DEALER_PURCHASES = "v1/admin/dealer-purchases"
        const val ADMIN_ORDERS = "v1/admin/orders"
        const val ADMIN_RIDERS = "v1/admin/riders"
        const val ADMIN_PAYMENTS = "v1/admin/payments"
        const val ADMIN_PRICES = "v1/admin/prices"
        const val ADMIN_PRODUCTS = "v1/admin/products"
        const val ADMIN_BRANDS = "v1/admin/brands"
        const val ADMIN_CATEGORIES = "v1/admin/categories"
        const val ADMIN_BANNERS = "v1/admin/banners"
        const val ADMIN_TRACKING = "v1/admin/tracking"
        const val ADMIN_CUSTOMERS = "v1/admin/customers"
        const val ADMIN_CUSTOMERS_LOOKUP = "v1/admin/customers/lookup"

        fun adminOrderAssign(code: String): String = "v1/admin/orders/$code/assign"
        fun adminOrderCancel(code: String): String = "v1/admin/orders/$code/cancel"
        fun adminRiderSettle(riderId: Long): String = "v1/admin/riders/$riderId/settle"
        fun adminRiderLocation(riderId: Long): String = "v1/admin/riders/$riderId/location"
        fun adminPaymentVerify(paymentId: Long): String = "v1/admin/payments/$paymentId/verify"
        fun adminPaymentReject(paymentId: Long): String = "v1/admin/payments/$paymentId/reject"
        fun adminProductUpdate(productId: Long): String = "v1/admin/products/$productId"
        fun adminProductToggle(productId: Long): String = "v1/admin/products/$productId/toggle"
        fun adminAccountUpdate(accountId: Long): String = "v1/admin/accounts/$accountId"
        fun adminAccountToggle(accountId: Long): String = "v1/admin/accounts/$accountId/toggle"
        fun adminAccountDelete(accountId: Long): String = "v1/admin/accounts/$accountId"
        fun adminBrandUpdate(brandId: Long): String = "v1/admin/brands/$brandId"
        fun adminBrandToggle(brandId: Long): String = "v1/admin/brands/$brandId/toggle"
        fun adminCategoryUpdate(categoryId: Long): String = "v1/admin/categories/$categoryId"
        fun adminCategoryToggle(categoryId: Long): String = "v1/admin/categories/$categoryId/toggle"
        fun adminBannerToggle(bannerId: Long): String = "v1/admin/banners/$bannerId/toggle"
        fun adminBannerDelete(bannerId: Long): String = "v1/admin/banners/$bannerId"
        fun adminCustomerUpdate(customerId: Long): String = "v1/admin/customers/$customerId"
        fun adminDealerPurchasePayDue(purchaseId: Long): String = "v1/admin/dealer-purchases/$purchaseId/pay-due"
        fun adminDealerPurchaseDelete(purchaseId: Long): String = "v1/admin/dealer-purchases/$purchaseId"
    }
}
