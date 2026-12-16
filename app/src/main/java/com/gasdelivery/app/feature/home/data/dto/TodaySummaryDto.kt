package com.gasdelivery.app.feature.home.data.dto

import com.gasdelivery.app.feature.home.domain.model.TodaySummary
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TodaySummaryDto(
    val deliveries: Int = 0,
    @SerialName("active_orders") val activeOrders: Int = 0,
    @SerialName("cash_collected") val cashCollected: Double = 0.0,
    @SerialName("bkash_collected") val bkashCollected: Double = 0.0,
    @SerialName("cash_in_hand") val cashInHand: Double = 0.0,
    @SerialName("empty_cylinders_received") val emptyCylindersReceived: Int = 0
)

fun TodaySummaryDto.toDomain(): TodaySummary = TodaySummary(
    deliveries = deliveries,
    activeOrders = activeOrders,
    cashCollected = cashCollected,
    bkashCollected = bkashCollected,
    cashInHand = cashInHand,
    emptyCylindersReceived = emptyCylindersReceived
)
