package com.gasdelivery.app.feature.home.domain.model

data class TodaySummary(
    val deliveries: Int,
    val activeOrders: Int,
    val cashCollected: Double,
    val bkashCollected: Double,
    val cashInHand: Double,
    val emptyCylindersReceived: Int
)
