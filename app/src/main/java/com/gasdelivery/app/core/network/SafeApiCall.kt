package com.gasdelivery.app.core.network

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.NetworkFailureKind
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Response
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Centralized network exception and HTTP status -> AppError mapper.
 * Clearly differentiates:
 * - No internet connection (offline / DNS failure)
 * - Low or slow network (timeouts / interrupted I/O)
 * - Server error (HTTP 5xx, malformed server payload, or server unreachable while online)
 */
object SafeApiCall {

    inline fun <T> execute(
        json: Json,
        isNetworkAvailable: () -> Boolean = { true },
        call: () -> Response,
        decode: (String) -> T
    ): AppResult<T> {
        return try {
            call().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    AppResult.Success(decode(rawBody))
                } else {
                    AppResult.Error(mapHttpError(response.code, rawBody, json))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            AppResult.Error(mapIoError(e, isNetworkAvailable()))
        } catch (e: SerializationException) {
            AppResult.Error(AppError.Server(code = 500, message = "Server error. Unexpected response format."))
        } catch (e: Exception) {
            AppResult.Error(AppError.Unknown(message = e.message, cause = e))
        }
    }

    fun mapIoError(e: IOException, hasNetwork: Boolean): AppError.Network {
        if (!hasNetwork) {
            return AppError.Network(cause = e, kind = NetworkFailureKind.NO_INTERNET)
        }
        val kind = when (e) {
            is SocketTimeoutException, is InterruptedIOException -> NetworkFailureKind.LOW_NETWORK
            is UnknownHostException, is NoRouteToHostException -> NetworkFailureKind.NO_INTERNET
            is ConnectException -> NetworkFailureKind.SERVER_UNREACHABLE
            is SSLException, is SocketException -> {
                val msg = e.message.orEmpty().lowercase()
                when {
                    msg.contains("timeout") || msg.contains("reset") || msg.contains("abort") ->
                        NetworkFailureKind.LOW_NETWORK
                    msg.contains("refused") -> NetworkFailureKind.SERVER_UNREACHABLE
                    else -> NetworkFailureKind.LOW_NETWORK
                }
            }
            else -> NetworkFailureKind.LOW_NETWORK
        }
        return AppError.Network(cause = e, kind = kind)
    }

    fun mapHttpError(code: Int, rawBody: String, json: Json): AppError {
        if (code == 401) return AppError.Unauthorized

        val parsed = runCatching {
            if (rawBody.isBlank()) null
            else json.decodeFromString<LaravelErrorResponse>(rawBody)
        }.getOrNull()

        return when {
            code == 422 -> AppError.Validation(
                message = parsed?.message ?: "Validation failed.",
                fieldErrors = parsed?.errors.orEmpty()
            )
            code >= 500 -> AppError.Server(
                code = code,
                message = "Server error ($code). Please try again shortly."
            )
            else -> AppError.Server(
                code = code,
                message = parsed?.message ?: "Server error ($code). Please try again shortly."
            )
        }
    }
}
