package com.gasdelivery.app.feature.location.domain.model

data class LocationPoint(
    val lat: Double,
    val lng: Double,
    val accuracy: Double? = null,
    val speed: Double? = null,
    val heading: Double? = null,
    val recordedAt: String? = null
)
