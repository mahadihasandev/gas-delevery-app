package com.gasdelivery.app.feature.customer.data.dto

import com.gasdelivery.app.feature.customer.domain.model.CatalogCategory
import com.gasdelivery.app.feature.customer.domain.model.CatalogData
import com.gasdelivery.app.feature.customer.domain.model.CatalogProduct
import com.gasdelivery.app.feature.customer.domain.model.GasBrand
import com.gasdelivery.app.feature.customer.domain.model.HomeBanner
import com.gasdelivery.app.feature.customer.domain.model.OrderTrackingInfo
import com.gasdelivery.app.feature.customer.domain.model.ProductCategory
import com.gasdelivery.app.feature.customer.domain.model.TrackedDestination
import com.gasdelivery.app.feature.customer.domain.model.TrackedRider
import com.gasdelivery.app.feature.customer.domain.model.TrailPoint
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BrandDto(
    val id: Long,
    val name: String,
    val slug: String = ""
)

@Serializable
data class ProductDto(
    val id: Long,
    val type: String,
    @SerialName("type_label") val typeLabel: String = "",
    val name: String,
    @SerialName("brand_id") val brandId: Long? = null,
    val brand: String? = null,
    @SerialName("size_kg") val sizeKg: Double? = null,
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    val price: Double = 0.0,
    @SerialName("price_updated_at") val priceUpdatedAt: String? = null
)

@Serializable
data class BannerDto(
    val id: Long,
    val tag: String? = null,
    val title: String,
    val subtitle: String? = null,
    @SerialName("cta_label") val ctaLabel: String? = null,
    @SerialName("action_type") val actionType: String = "refill",
    @SerialName("image_url") val imageUrl: String,
    @SerialName("sort_order") val sortOrder: Int = 0
)

@Serializable
data class CategoryDto(
    val id: Long,
    @SerialName("parent_id") val parentId: Long? = null,
    val name: String,
    val slug: String = "",
    val subtitle: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_accordion") val isAccordion: Boolean = false,
    @SerialName("filter_type") val filterType: String = "all",
    @SerialName("brand_id") val brandId: Long? = null,
    @SerialName("search_keyword") val searchKeyword: String? = null,
    @SerialName("sort_order") val sortOrder: Int = 0,
    val children: List<CategoryDto> = emptyList()
)

@Serializable
data class CatalogDataDto(
    val banners: List<BannerDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val brands: List<BrandDto> = emptyList(),
    val products: List<ProductDto> = emptyList(),
    @SerialName("delivery_fee") val deliveryFee: Double = 0.0
)

@Serializable
data class OrderItemRequestDto(
    @SerialName("product_id") val productId: Long,
    val quantity: Int
)

@Serializable
data class CreateCustomerOrderRequestDto(
    val items: List<OrderItemRequestDto>,
    @SerialName("payment_method") val paymentMethod: String,
    @SerialName("bkash_trx_id") val bkashTrxId: String? = null,
    @SerialName("bkash_sender") val bkashSender: String? = null,
    val phone: String,
    val address: String,
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val notes: String? = null
)

@Serializable
data class CancelOrderRequestDto(
    val reason: String
)

@Serializable
data class TrailPointDto(
    val lat: Double,
    val lng: Double,
    @SerialName("recorded_at") val recordedAt: String? = null
)

@Serializable
data class OrderTrackingDto(
    @SerialName("order_code") val orderCode: String,
    val status: String,
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("tracking_active") val trackingActive: Boolean = false,
    val rider: TrackedRiderDto? = null,
    val destination: TrackedDestinationDto = TrackedDestinationDto(),
    val trail: List<TrailPointDto> = emptyList()
)

@Serializable
data class TrackedRiderDto(
    val name: String,
    val phone: String? = null,
    @SerialName("is_on_duty") val isOnDuty: Boolean = false,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("last_location_at") val lastLocationAt: String? = null,
    @SerialName("is_fresh") val isFresh: Boolean = false
)

@Serializable
data class TrackedDestinationDto(
    val address: String = "",
    val area: String? = null,
    val landmark: String? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

fun CategoryDto.toDomain(): CatalogCategory = CatalogCategory(
    id = id,
    parentId = parentId,
    name = name,
    slug = slug,
    subtitle = subtitle?.takeIf { it.isNotBlank() },
    imageUrl = imageUrl?.takeIf { it.isNotBlank() },
    isAccordion = isAccordion,
    filterType = filterType,
    brandId = brandId,
    searchKeyword = searchKeyword?.takeIf { it.isNotBlank() },
    sortOrder = sortOrder,
    children = children.map { it.toDomain() }
)

fun CatalogDataDto.toDomain(): CatalogData = CatalogData(
    banners = banners.map { b ->
        HomeBanner(
            id = b.id,
            tag = b.tag?.takeIf { it.isNotBlank() },
            title = b.title,
            subtitle = b.subtitle?.takeIf { it.isNotBlank() },
            ctaLabel = b.ctaLabel?.takeIf { it.isNotBlank() },
            actionType = b.actionType,
            imageUrl = b.imageUrl
        )
    },
    categories = categories.map { it.toDomain() },
    brands = brands.map { GasBrand(id = it.id, name = it.name, slug = it.slug) },
    products = products.map { dto ->
        CatalogProduct(
            id = dto.id,
            category = ProductCategory.fromApi(dto.type),
            typeLabel = dto.typeLabel,
            name = dto.name,
            brandId = dto.brandId,
            brandName = dto.brand,
            sizeKg = dto.sizeKg,
            description = dto.description?.takeIf { it.isNotBlank() },
            price = dto.price,
            priceUpdatedAt = dto.priceUpdatedAt,
            imageUrl = dto.imageUrl?.takeIf { it.isNotBlank() }
        )
    },
    deliveryFee = deliveryFee
)

fun OrderTrackingDto.toDomain(): OrderTrackingInfo = OrderTrackingInfo(
    orderCode = orderCode,
    status = OrderStatus.fromApi(status),
    statusLabel = statusLabel.ifBlank { status.replace('_', ' ').replaceFirstChar { it.uppercase() } },
    trackingActive = trackingActive,
    rider = rider?.let {
        TrackedRider(
            name = it.name,
            phone = it.phone?.takeIf { p -> p.isNotBlank() },
            isOnDuty = it.isOnDuty,
            lat = it.lat,
            lng = it.lng,
            lastLocationAt = it.lastLocationAt,
            isFresh = it.isFresh
        )
    },
    destination = TrackedDestination(
        address = destination.address,
        area = destination.area.orEmpty(),
        landmark = destination.landmark?.takeIf { it.isNotBlank() },
        lat = destination.lat,
        lng = destination.lng
    ),
    trail = trail.map { TrailPoint(lat = it.lat, lng = it.lng, recordedAt = it.recordedAt) }
)
