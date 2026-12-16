package com.gasdelivery.app.core.network

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.flatMap
import kotlinx.serialization.Serializable

/**
 * Standard JSON response envelope compatible with Laravel API resources.
 */
@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String? = null,
    val data: T? = null
)

/**
 * Standard Laravel validation / HTTP error payload (`message` + optional `errors` map).
 */
@Serializable
data class LaravelErrorResponse(
    val message: String? = null,
    val errors: Map<String, List<String>> = emptyMap()
)

inline fun <T, R> AppResult<ApiResponse<T>>.mapData(
    crossinline transform: (T) -> R
): AppResult<R> = flatMap { response ->
    if (!response.success) {
        AppResult.Error(
            AppError.Server(
                code = 200,
                message = response.message ?: "Request failed."
            )
        )
    } else {
        val payload = response.data
        if (payload != null) {
            AppResult.Success(transform(payload))
        } else {
            AppResult.Error(
                AppError.Unknown(
                    message = response.message ?: "Missing response payload."
                )
            )
        }
    }
}
