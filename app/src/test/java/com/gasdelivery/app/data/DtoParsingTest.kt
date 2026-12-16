package com.gasdelivery.app.data

import com.gasdelivery.app.core.network.ApiResponse
import com.gasdelivery.app.core.network.LaravelErrorResponse
import com.gasdelivery.app.core.network.SafeApiCall
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.feature.auth.data.dto.LoginDataDto
import com.gasdelivery.app.feature.customer.data.dto.CatalogDataDto
import com.gasdelivery.app.feature.customer.data.dto.toDomain
import com.gasdelivery.app.feature.customer.presentation.shop.CustomerShopUiState
import com.gasdelivery.app.feature.customer.presentation.shop.ShopCategoryFilter
import com.gasdelivery.app.feature.customer.presentation.shop.ShopSortOrder
import com.gasdelivery.app.feature.home.data.dto.TodaySummaryDto
import com.gasdelivery.app.feature.location.data.dto.LocationPointDto
import com.gasdelivery.app.feature.location.data.dto.LocationsBatchRequestDto
import com.gasdelivery.app.feature.location.data.dto.LocationsSavedResponseDto
import com.gasdelivery.app.feature.order.data.dto.DeliverOrderRequestDto
import com.gasdelivery.app.feature.order.data.dto.OrderDto
import com.gasdelivery.app.feature.order.data.dto.PaginatedOrdersDto
import com.gasdelivery.app.feature.order.data.dto.toDomain
import com.gasdelivery.app.feature.order.domain.model.OrderStatus
import com.gasdelivery.app.feature.order.domain.model.PaymentMethod
import com.gasdelivery.app.feature.order.domain.model.PaymentStatus
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DtoParsingTest {

    @OptIn(ExperimentalSerializationApi::class)
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    @Test
    fun `parses login response JSON from API docs`() {
        val raw = """
            {
              "success": true,
              "message": "Welcome back, Rahim!",
              "data": {
                "token": "1|gd_abc123",
                "token_type": "Bearer",
                "expires_at": "2026-12-18T21:00:00+06:00",
                "rider": {
                  "id": 3,
                  "name": "Rahim",
                  "phone": "01710000001",
                  "is_on_duty": false,
                  "duty_started_at": null,
                  "cash_in_hand": 0
                }
              }
            }
        """.trimIndent()

        val parsed = json.decodeFromString<ApiResponse<LoginDataDto>>(raw)
        assertTrue(parsed.success)
        assertEquals("Welcome back, Rahim!", parsed.message)
        val data = parsed.data!!
        assertEquals("1|gd_abc123", data.token)
        assertEquals(3L, data.rider.id)
        assertEquals("Rahim", data.rider.name)
        assertFalse(data.rider.isOnDuty)
        assertEquals(0.0, data.rider.cashInHand, 0.001)
    }

    @Test
    fun `parses 422 Laravel validation error payload`() {
        val raw = """
            {
              "success": false,
              "message": "The given data was invalid.",
              "errors": {
                "phone": ["Invalid phone or password."]
              }
            }
        """.trimIndent()

        val error = SafeApiCall.mapHttpError(422, raw, json) as AppError.Validation
        assertEquals("The given data was invalid.", error.message)
        assertEquals(listOf("Invalid phone or password."), error.fieldErrors["phone"])
        val rawErrorDto = json.decodeFromString<LaravelErrorResponse>(raw)
        assertEquals(1, rawErrorDto.errors.size)
    }

    @Test
    fun `parses today summary JSON from API docs`() {
        val raw = """
            {
              "success": true,
              "message": null,
              "data": {
                "deliveries": 6,
                "active_orders": 2,
                "cash_collected": 8700,
                "bkash_collected": 2900,
                "cash_in_hand": 8700,
                "empty_cylinders_received": 5
              }
            }
        """.trimIndent()

        val parsed = json.decodeFromString<ApiResponse<TodaySummaryDto>>(raw).data!!
        assertEquals(6, parsed.deliveries)
        assertEquals(2, parsed.activeOrders)
        assertEquals(8700.0, parsed.cashCollected, 0.001)
        assertEquals(2900.0, parsed.bkashCollected, 0.001)
        assertEquals(8700.0, parsed.cashInHand, 0.001)
        assertEquals(5, parsed.emptyCylindersReceived)
    }

    @Test
    fun `parses order and paginated completed orders JSON from API docs`() {
        val orderJson = """
            {
              "code": "GD-261211-0042",
              "status": "assigned",
              "status_label": "Assigned",
              "payment_status": "unpaid",
              "payment_status_label": "Unpaid",
              "payment_method": null,
              "customer": { "name": "Ayesha Rahman", "phone": "01811000001", "alt_phone": null },
              "delivery": { "address": "House 12, Road 7, Dhanmondi", "area": "Dhanmondi", "landmark": "Near Rapa Plaza", "lat": 23.7461, "lng": 90.3742 },
              "items": [
                { "name": "Bashundhara 12 kg Refill", "type": "refill", "type_label": "Refill", "unit_price": 1450, "quantity": 2, "line_total": 2900 }
              ],
              "totals": { "subtotal": 2900, "delivery_fee": 50, "discount": 0, "total": 2950, "amount_paid": 0, "amount_due": 2950 },
              "empty_cylinders_expected": 2,
              "empty_cylinders_received": null,
              "notes": "Call before arriving",
              "rider_notes": null,
              "payment": null,
              "timeline": { "created_at": "2026-12-11T19:00:00+06:00", "assigned_at": "2026-12-11T19:15:00+06:00", "out_for_delivery_at": null, "delivered_at": null, "cancelled_at": null }
            }
        """.trimIndent()

        val activeListRaw = """{ "success": true, "data": [ $orderJson ] }"""
        val activeOrders = json.decodeFromString<ApiResponse<List<OrderDto>>>(activeListRaw).data!!
        assertEquals(1, activeOrders.size)
        val domainOrder = activeOrders.first().toDomain()
        assertEquals("GD-261211-0042", domainOrder.code)
        assertEquals(OrderStatus.ASSIGNED, domainOrder.status)
        assertEquals(PaymentStatus.UNPAID, domainOrder.paymentStatus)
        assertNull(domainOrder.paymentMethod)
        assertEquals("Ayesha Rahman", domainOrder.customer.name)
        assertEquals(23.7461, domainOrder.delivery.lat!!, 0.0001)
        assertEquals(2950.0, domainOrder.totals.amountDue, 0.001)
        assertEquals(2, domainOrder.emptyCylindersExpected)

        val paginatedRaw = """
            {
              "success": true,
              "data": {
                "items": [ $orderJson ],
                "meta": { "current_page": 1, "last_page": 3, "per_page": 15, "total": 42 }
              }
            }
        """.trimIndent()
        val paginated = json.decodeFromString<ApiResponse<PaginatedOrdersDto>>(paginatedRaw)
            .data!!
            .toDomain()
        assertEquals(1, paginated.currentPage)
        assertEquals(3, paginated.lastPage)
        assertTrue(paginated.hasMore)
        assertEquals(42, paginated.total)
    }

    @Test
    fun `parses and encodes location batch and deliver payloads`() {
        val batchReq = LocationsBatchRequestDto(
            points = listOf(
                LocationPointDto(
                    lat = 23.7461,
                    lng = 90.3742,
                    accuracy = 8.5,
                    speed = 4.2,
                    heading = 120.0,
                    recordedAt = "2026-12-11T21:00:05+06:00"
                )
            )
        )
        val encodedBatch = json.encodeToString(batchReq)
        assertTrue(encodedBatch.contains("\"recorded_at\":\"2026-12-11T21:00:05+06:00\""))

        val savedRaw = """{ "success": true, "data": { "saved": 1 } }"""
        val saved = json.decodeFromString<ApiResponse<LocationsSavedResponseDto>>(savedRaw).data!!
        assertEquals(1, saved.saved)

        val cashDeliver = DeliverOrderRequestDto(
            paymentMethod = PaymentMethod.CASH.apiValue,
            amount = 2950.0,
            emptyCylindersReceived = 2,
            riderNotes = "Left with guard"
        )
        val encodedCash = json.encodeToString(cashDeliver)
        assertFalse(encodedCash.contains("bkash_trx_id"))
        assertTrue(encodedCash.contains("\"payment_method\":\"cash\""))

        val bkashDeliver = DeliverOrderRequestDto(
            paymentMethod = PaymentMethod.BKASH.apiValue,
            amount = 2950.0,
            emptyCylindersReceived = 2,
            bkashTrxId = "9JK7ABCD12",
            bkashSender = "01811000001"
        )
        val encodedBkash = json.encodeToString(bkashDeliver)
        assertTrue(encodedBkash.contains("\"bkash_trx_id\":\"9JK7ABCD12\""))
        assertTrue(encodedBkash.contains("\"bkash_sender\":\"01811000001\""))
    }

    @Test
    fun `parses catalog with backend banners and filters products cleanly`() {
        val raw = """
            {
              "success": true,
              "data": {
                "banners": [
                  {
                    "id": 1,
                    "tag": "TODAY'S LIVE PRICE",
                    "title": "Refill Cylinders Delivered Fast",
                    "subtitle": "All 7 LPG brands",
                    "cta_label": "Order Refill",
                    "action_type": "refill",
                    "image_url": "http://127.0.0.1:8000/images/banners/banner_refill.jpg"
                  }
                ],
                "categories": [
                  {
                    "id": 1,
                    "parent_id": null,
                    "name": "All Refill Cylinders",
                    "slug": "all-refill-cylinders",
                    "subtitle": "All 7 LPG brands",
                    "image_url": "http://127.0.0.1:8000/images/categories/prod_bashundhara_refill.webp",
                    "is_accordion": true,
                    "filter_type": "refill",
                    "brand_id": null,
                    "search_keyword": null,
                    "sort_order": 1,
                    "children": [
                      {
                        "id": 2,
                        "parent_id": 1,
                        "name": "Bashundhara LP Gas Refill",
                        "slug": "bashundhara-lp-gas-refill",
                        "subtitle": "12 kg & 35 kg",
                        "image_url": null,
                        "is_accordion": false,
                        "filter_type": "refill",
                        "brand_id": 1,
                        "search_keyword": null,
                        "sort_order": 1,
                        "children": []
                      }
                    ]
                  }
                ],
                "brands": [
                  { "id": 1, "name": "Bashundhara LP Gas", "slug": "bashundhara-lp-gas" },
                  { "id": 2, "name": "Omera LPG", "slug": "omera-lpg" }
                ],
                "products": [
                  {
                    "id": 10,
                    "type": "refill",
                    "type_label": "Refill",
                    "name": "12 kg Refill",
                    "brand_id": 1,
                    "brand": "Bashundhara LP Gas",
                    "size_kg": 12.0,
                    "description": "Sealed 12kg refill",
                    "price": 1450.0,
                    "price_updated_at": null
                  },
                  {
                    "id": 11,
                    "type": "accessory",
                    "type_label": "Accessory",
                    "name": "2-Burner Tempered Glass Stove",
                    "brand_id": null,
                    "brand": null,
                    "size_kg": null,
                    "description": "Auto-ignition double stove",
                    "price": 3200.0,
                    "price_updated_at": null
                  }
                ],
                "delivery_fee": 50.0
              }
            }
        """.trimIndent()

        val catalog = json.decodeFromString<ApiResponse<CatalogDataDto>>(raw).data!!.toDomain()
        assertEquals(1, catalog.banners.size)
        assertEquals("Refill Cylinders Delivered Fast", catalog.banners.first().title)
        assertEquals("refill", catalog.banners.first().actionType)
        assertEquals(1, catalog.categories.size)
        assertTrue(catalog.categories.first().isAccordion)
        assertEquals(1, catalog.categories.first().children.size)
        assertEquals(1L, catalog.categories.first().children.first().brandId)
        assertEquals(2, catalog.products.size)

        val state = CustomerShopUiState(
            isLoading = false,
            banners = catalog.banners,
            brands = catalog.brands,
            products = catalog.products,
            searchQuery = "stove",
            selectedCategory = ShopCategoryFilter.ACCESSORIES,
            sortOrder = ShopSortOrder.PRICE_LOW_HIGH,
            priceRange = 0f..5000f
        )
        assertEquals(1, state.filteredProducts.size)
        assertEquals(11L, state.filteredProducts.first().id)
        assertTrue(state.hasActiveFilters)
    }
}
