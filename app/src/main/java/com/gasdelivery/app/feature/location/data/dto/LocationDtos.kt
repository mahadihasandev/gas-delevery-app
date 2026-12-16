package com.gasdelivery.app.feature.location.data.dto

import com.gasdelivery.app.feature.location.domain.model.LocationPoint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationPointDto(
    val lat: Double,
    val lng: Double,
    val accuracy: Double? = null,
    val speed: Double? = null,
    val heading: Double? = null,
    @SerialName("recorded_at") val recordedAt: String? = null
)

@Serializable
data class LocationsBatchRequestDto(
    val points: List<LocationPointDto>
)

@Serializable
data class LocationsSavedResponseDto(
    val saved: Int = 0
)

fun LocationPoint.toDto(): LocationPointDto = LocationPointDto(
    lat = lat,
    lng = lng,
    accuracy = accuracy,
    speed = speed,
    heading = heading,
    recordedAt = recordedAt
)
