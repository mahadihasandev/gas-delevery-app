package com.gasdelivery.app.feature.admin.data.repository

import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.mapData
import com.gasdelivery.app.feature.admin.data.dto.AdminAssignOrderRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCancelOrderRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCreateOrderItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminCreateOrderRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminManualSaleRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminPayDealerDueRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminRecordDealerPurchaseRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminPriceUpdateItemDto
import com.gasdelivery.app.feature.admin.data.dto.AdminRejectPaymentRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveAccountRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveBannerRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveBrandRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveCategoryRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSaveProductRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSetRiderLocationRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminSettleCashRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminUpdateCustomerRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminUpdatePricesRequestDto
import com.gasdelivery.app.feature.admin.data.dto.AdminUpdateProfileRequestDto
import com.gasdelivery.app.feature.admin.data.dto.toDomain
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
import com.gasdelivery.app.feature.admin.domain.repository.AdminRepository
import com.gasdelivery.app.feature.auth.data.dto.toDomain
import com.gasdelivery.app.feature.auth.domain.model.AdminProfile
import com.gasdelivery.app.feature.order.data.dto.toDomain
import com.gasdelivery.app.feature.order.domain.model.Order

class AdminRepositoryImpl(
    private val api: GasDeliveryApi
) : AdminRepository {

    override suspend fun getOverview(): AppResult<AdminDashboardOverview> =
        api.getAdminOverview().mapData { it.toDomain() }

    override suspend fun getOrders(status: String, search: String?): AppResult<AdminOrdersPayload> =
        api.getAdminOrders(status = status, search = search).mapData { it.toDomain() }

    override suspend fun assignOrder(code: String, riderId: Long): AppResult<Order> =
        api.assignAdminOrder(code, AdminAssignOrderRequestDto(riderId = riderId)).mapData { it.toDomain() }

    override suspend fun cancelOrder(code: String, reason: String): AppResult<Order> =
        api.cancelAdminOrder(code, AdminCancelOrderRequestDto(reason = reason.trim())).mapData { it.toDomain() }

    override suspend fun getRiders(): AppResult<List<AdminRiderItem>> =
        api.getAdminRiders().mapData { list -> list.map { it.toDomain() } }

    override suspend fun settleRiderCash(riderId: Long, notes: String?): AppResult<String> {
        return when (val result = api.settleAdminRiderCash(riderId, AdminSettleCashRequestDto(notes = notes?.trim()?.takeIf { it.isNotBlank() }))) {
            is AppResult.Error -> result
            is AppResult.Success -> AppResult.Success(result.data.message ?: "Cash settled successfully.")
        }
    }

    override suspend fun getPayments(status: String): AppResult<List<AdminPaymentItem>> =
        api.getAdminPayments(status = status).mapData { list -> list.map { it.toDomain() } }

    override suspend fun verifyPayment(paymentId: Long): AppResult<String> {
        return when (val result = api.verifyAdminPayment(paymentId)) {
            is AppResult.Error -> result
            is AppResult.Success -> AppResult.Success(result.data.message ?: "bKash payment verified.")
        }
    }

    override suspend fun rejectPayment(paymentId: Long, reason: String): AppResult<String> {
        return when (val result = api.rejectAdminPayment(paymentId, AdminRejectPaymentRequestDto(reason = reason.trim()))) {
            is AppResult.Error -> result
            is AppResult.Success -> AppResult.Success(result.data.message ?: "bKash payment rejected.")
        }
    }

    override suspend fun getPrices(): AppResult<List<AdminPriceItem>> =
        api.getAdminPrices().mapData { list -> list.map { it.toDomain() } }

    override suspend fun updatePrices(prices: Map<Long, Double>): AppResult<String> {
        val items = prices.map { (id, price) -> AdminPriceUpdateItemDto(productId = id, price = price) }
        return when (val result = api.updateAdminPrices(AdminUpdatePricesRequestDto(items = items))) {
            is AppResult.Error -> result
            is AppResult.Success -> AppResult.Success(result.data.message ?: "Prices updated.")
        }
    }

    override suspend fun getTracking(): AppResult<AdminTrackingPayload> =
        api.getAdminTracking().mapData { it.toDomain() }

    override suspend fun getCustomers(search: String?): AppResult<List<AdminCustomerItem>> =
        api.getAdminCustomers(search = search).mapData { list -> list.map { it.toDomain() } }

    override suspend fun getProducts(search: String?): AppResult<AdminProductsPayload> =
        api.getAdminProducts(search = search).mapData { it.toDomain() }

    override suspend fun createProduct(input: AdminSaveProductInput): AppResult<AdminProductItem> =
        api.createAdminProduct(
            AdminSaveProductRequestDto(
                brandId = input.brandId,
                type = input.type,
                name = input.name.trim(),
                sku = input.sku?.trim()?.takeIf { it.isNotBlank() },
                sizeKg = input.sizeKg,
                description = input.description?.trim()?.takeIf { it.isNotBlank() },
                imageData = input.imageData,
                currentPrice = input.currentPrice,
                isActive = input.isActive
            )
        ).mapData { it.toDomain() }

    override suspend fun updateProduct(productId: Long, input: AdminSaveProductInput): AppResult<AdminProductItem> =
        api.updateAdminProduct(
            productId = productId,
            request = AdminSaveProductRequestDto(
                brandId = input.brandId,
                type = input.type,
                name = input.name.trim(),
                sku = input.sku?.trim()?.takeIf { it.isNotBlank() },
                sizeKg = input.sizeKg,
                description = input.description?.trim()?.takeIf { it.isNotBlank() },
                imageData = input.imageData,
                currentPrice = input.currentPrice,
                isActive = input.isActive
            )
        ).mapData { it.toDomain() }

    override suspend fun toggleProduct(productId: Long): AppResult<AdminProductItem> =
        api.toggleAdminProduct(productId).mapData { it.toDomain() }

    override suspend fun updateOwnProfile(input: AdminUpdateProfileInput): AppResult<AdminProfile> =
        api.updateAdminProfile(
            AdminUpdateProfileRequestDto(
                name = input.name.trim(),
                phone = input.phone?.trim()?.takeIf { it.isNotBlank() },
                currentPassword = input.currentPassword?.takeIf { it.isNotBlank() },
                newPassword = input.newPassword?.takeIf { it.isNotBlank() }
            )
        ).mapData { it.toDomain() }

    override suspend fun getAccounts(role: String?, search: String?): AppResult<AdminAccountsPayload> =
        api.getAdminAccounts(role = role, search = search).mapData { it.toDomain() }

    override suspend fun createAccount(input: AdminSaveAccountInput): AppResult<AdminStaffAccount> =
        api.createAdminAccount(
            AdminSaveAccountRequestDto(
                name = input.name.trim(),
                email = input.email.trim().lowercase(),
                phone = input.phone?.trim()?.takeIf { it.isNotBlank() },
                role = input.role,
                password = input.password,
                permissions = input.permissions,
                isActive = input.isActive
            )
        ).mapData { it.toDomain() }

    override suspend fun updateAccount(
        accountId: Long,
        input: AdminSaveAccountInput
    ): AppResult<AdminStaffAccount> =
        api.updateAdminAccount(
            accountId = accountId,
            request = AdminSaveAccountRequestDto(
                name = input.name.trim(),
                email = input.email.trim().lowercase(),
                phone = input.phone?.trim()?.takeIf { it.isNotBlank() },
                role = input.role,
                password = input.password?.takeIf { it.isNotBlank() },
                permissions = input.permissions,
                isActive = input.isActive
            )
        ).mapData { it.toDomain() }

    override suspend fun toggleAccount(accountId: Long): AppResult<AdminStaffAccount> =
        api.toggleAdminAccount(accountId).mapData { it.toDomain() }

    override suspend fun deleteAccount(accountId: Long): AppResult<String> {
        return when (val result = api.deleteAdminAccount(accountId)) {
            is AppResult.Error -> result
            is AppResult.Success -> AppResult.Success(result.data.message ?: "Account deleted.")
        }
    }

    override suspend fun lookupCustomer(phone: String): AppResult<AdminCustomerLookup?> {
        return when (val res = api.lookupAdminCustomer(phone)) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.data?.toDomain())
        }
    }

    override suspend fun createOrder(input: AdminCreateOrderInput): AppResult<Order> =
        api.createAdminOrder(
            AdminCreateOrderRequestDto(
                customerName = input.customerName.trim(),
                customerPhone = input.customerPhone.trim(),
                deliveryAddress = input.deliveryAddress.trim(),
                deliveryArea = input.deliveryArea?.trim()?.takeIf { it.isNotBlank() },
                deliveryLandmark = input.deliveryLandmark?.trim()?.takeIf { it.isNotBlank() },
                items = input.items.map { AdminCreateOrderItemDto(it.productId, it.quantity) },
                deliveryFee = input.deliveryFee,
                discount = input.discount,
                riderId = input.riderId,
                notes = input.notes?.trim()?.takeIf { it.isNotBlank() }
            )
        ).mapData { it.toDomain() }

    override suspend fun updateCustomer(customerId: Long, input: AdminUpdateCustomerInput): AppResult<String> {
        return when (val res = api.updateAdminCustomer(
            customerId,
            AdminUpdateCustomerRequestDto(
                name = input.name.trim(),
                phone = input.phone.trim(),
                address = input.address.trim(),
                area = input.area?.trim()?.takeIf { it.isNotBlank() },
                landmark = input.landmark?.trim()?.takeIf { it.isNotBlank() }
            )
        )) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "Customer updated.")
        }
    }

    override suspend fun getBrands(): AppResult<List<AdminBrandItem>> =
        api.getAdminBrands().mapData { list -> list.map { it.toDomain() } }

    override suspend fun createBrand(name: String): AppResult<AdminBrandItem> =
        api.createAdminBrand(AdminSaveBrandRequestDto(name = name.trim())).mapData { it.toDomain() }

    override suspend fun renameBrand(brandId: Long, name: String): AppResult<AdminBrandItem> =
        api.updateAdminBrand(brandId, AdminSaveBrandRequestDto(name = name.trim())).mapData { it.toDomain() }

    override suspend fun toggleBrand(brandId: Long): AppResult<AdminBrandItem> =
        api.toggleAdminBrand(brandId).mapData { it.toDomain() }

    override suspend fun deleteBrand(brandId: Long): AppResult<String> {
        return when (val res = api.deleteAdminBrand(brandId)) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "Brand deleted.")
        }
    }

    override suspend fun getCategories(): AppResult<AdminCategoriesPayload> =
        api.getAdminCategories().mapData { it.toDomain() }

    override suspend fun createCategory(input: AdminSaveCategoryInput): AppResult<AdminCategoryItem> =
        api.createAdminCategory(
            AdminSaveCategoryRequestDto(
                name = input.name.trim(),
                subtitle = input.subtitle?.trim()?.takeIf { it.isNotBlank() },
                isAccordion = input.isAccordion,
                filterType = input.filterType,
                brandId = input.brandId,
                searchKeyword = input.searchKeyword?.trim()?.takeIf { it.isNotBlank() },
                imageData = input.imageData,
                imageUrl = input.imageUrl?.trim()?.takeIf { it.isNotBlank() },
                sortOrder = input.sortOrder
            )
        ).mapData { it.toDomain() }

    override suspend fun updateCategory(categoryId: Long, input: AdminSaveCategoryInput): AppResult<AdminCategoryItem> =
        api.updateAdminCategory(
            categoryId,
            AdminSaveCategoryRequestDto(
                name = input.name.trim(),
                subtitle = input.subtitle?.trim()?.takeIf { it.isNotBlank() },
                isAccordion = input.isAccordion,
                filterType = input.filterType,
                brandId = input.brandId,
                searchKeyword = input.searchKeyword?.trim()?.takeIf { it.isNotBlank() },
                imageData = input.imageData,
                imageUrl = input.imageUrl?.trim()?.takeIf { it.isNotBlank() },
                sortOrder = input.sortOrder
            )
        ).mapData { it.toDomain() }

    override suspend fun toggleCategory(categoryId: Long): AppResult<AdminCategoryItem> =
        api.toggleAdminCategory(categoryId).mapData { it.toDomain() }

    override suspend fun deleteCategory(categoryId: Long): AppResult<String> {
        return when (val res = api.deleteAdminCategory(categoryId)) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "Category deleted.")
        }
    }

    override suspend fun getBanners(): AppResult<List<AdminBannerItem>> =
        api.getAdminBanners().mapData { list -> list.map { it.toDomain() } }

    override suspend fun createBanner(input: AdminSaveBannerInput): AppResult<AdminBannerItem> =
        api.createAdminBanner(
            AdminSaveBannerRequestDto(
                title = input.title.trim(),
                tag = input.tag?.trim()?.takeIf { it.isNotBlank() },
                subtitle = input.subtitle?.trim()?.takeIf { it.isNotBlank() },
                ctaLabel = input.ctaLabel?.trim()?.takeIf { it.isNotBlank() },
                actionType = input.actionType,
                imageData = input.imageData,
                imageUrl = input.imageUrl?.trim()?.takeIf { it.isNotBlank() },
                sortOrder = input.sortOrder
            )
        ).mapData { it.toDomain() }

    override suspend fun toggleBanner(bannerId: Long): AppResult<AdminBannerItem> =
        api.toggleAdminBanner(bannerId).mapData { it.toDomain() }

    override suspend fun deleteBanner(bannerId: Long): AppResult<String> {
        return when (val res = api.deleteAdminBanner(bannerId)) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "Banner deleted.")
        }
    }

    override suspend fun getSalesAccounts(): AppResult<AdminSalesAccountsPayload> =
        api.getAdminSalesAccounts().mapData { it.toDomain() }

    override suspend fun setRiderLocation(riderId: Long, lat: Double, lng: Double): AppResult<String> {
        return when (val res = api.setAdminRiderLocation(riderId, AdminSetRiderLocationRequestDto(lat = lat, lng = lng))) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "লোকেশন পিন সেভ হয়েছে।")
        }
    }

    override suspend fun recordManualSale(input: AdminManualSaleInput): AppResult<String> {
        return when (
            val res = api.recordAdminManualSale(
                AdminManualSaleRequestDto(
                    productId = input.productId,
                    quantity = input.quantity,
                    unitPrice = input.unitPrice,
                    paymentMethod = input.paymentMethod,
                    buyerName = input.buyerName?.trim()?.takeIf { it.isNotBlank() },
                    notes = input.notes?.trim()?.takeIf { it.isNotBlank() }
                )
            )
        ) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "বিক্রি সেভ হয়েছে।")
        }
    }

    override suspend fun getDealerPurchases(): AppResult<AdminDealerPurchasesPayload> =
        api.getAdminDealerPurchases().mapData { it.toDomain() }

    override suspend fun recordDealerPurchase(input: AdminRecordDealerPurchaseInput): AppResult<String> {
        return when (
            val res = api.recordAdminDealerPurchase(
                AdminRecordDealerPurchaseRequestDto(
                    productId = input.productId,
                    quantity = input.quantity,
                    emptyReturned = input.emptyReturned,
                    unitBuyPrice = input.unitBuyPrice,
                    vanFare = input.vanFare,
                    dealerName = input.dealerName?.trim()?.takeIf { it.isNotBlank() },
                    vanNumber = input.vanNumber?.trim()?.takeIf { it.isNotBlank() },
                    invoiceNo = input.invoiceNo?.trim()?.takeIf { it.isNotBlank() },
                    paymentMethod = input.paymentMethod,
                    paidAmount = input.paidAmount,
                    notes = input.notes?.trim()?.takeIf { it.isNotBlank() }
                )
            )
        ) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "ডিলার ভ্যান ক্রয় সেভ হয়েছে।")
        }
    }

    override suspend fun payDealerPurchaseDue(purchaseId: Long, amount: Double?): AppResult<String> {
        return when (
            val res = api.payAdminDealerPurchaseDue(
                purchaseId = purchaseId,
                request = AdminPayDealerDueRequestDto(amount = amount)
            )
        ) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "বাকি পরিশোধ হয়েছে।")
        }
    }

    override suspend fun deleteDealerPurchase(purchaseId: Long): AppResult<String> {
        return when (val res = api.deleteAdminDealerPurchase(purchaseId)) {
            is AppResult.Error -> res
            is AppResult.Success -> AppResult.Success(res.data.message ?: "রেকর্ড মুছে ফেলা হয়েছে।")
        }
    }
}
