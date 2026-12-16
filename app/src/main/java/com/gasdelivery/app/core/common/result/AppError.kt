package com.gasdelivery.app.core.common.result

import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.util.UiText

/**
 * Classifies transport-level connectivity failures so the UI can distinguish
 * offline / no internet vs low/slow network timeouts vs unreachable server.
 */
enum class NetworkFailureKind {
    NO_INTERNET,
    LOW_NETWORK,
    SERVER_UNREACHABLE
}

/**
 * Domain-level error taxonomy shared across all features so network,
 * timeout, validation, auth, and server failures are handled uniformly.
 */
sealed interface AppError {
    data class Network(
        val cause: Throwable? = null,
        val kind: NetworkFailureKind = NetworkFailureKind.NO_INTERNET
    ) : AppError

    data object Unauthorized : AppError

    data class Validation(
        val message: String,
        val fieldErrors: Map<String, List<String>> = emptyMap()
    ) : AppError

    data class Server(
        val code: Int,
        val message: String
    ) : AppError

    data class Unknown(
        val message: String? = null,
        val cause: Throwable? = null
    ) : AppError
}

fun AppError.toReadableMessage(): String = when (this) {
    is AppError.Network -> when (kind) {
        NetworkFailureKind.NO_INTERNET ->
            "No internet connection. Please check your Wi-Fi or mobile data and try again."
        NetworkFailureKind.LOW_NETWORK ->
            "Low or slow network connection. The request timed out — please try again."
        NetworkFailureKind.SERVER_UNREACHABLE ->
            "Server error. Unable to reach the server right now — please try again shortly."
    }
    AppError.Unauthorized -> "Your session has expired. Please sign in again."
    is AppError.Validation -> message.ifBlank {
        fieldErrors.values.flatten().firstOrNull() ?: "Please check your input."
    }
    is AppError.Server -> if (code >= 500) {
        "Server error ($code). Please try again shortly."
    } else {
        message.ifBlank { "Server error ($code). Please try again shortly." }
    }
    is AppError.Unknown -> message ?: "Something went wrong. Please try again."
}

fun AppError.toUiText(): UiText = when (this) {
    is AppError.Network -> when (kind) {
        NetworkFailureKind.NO_INTERNET -> UiText.Resource(R.string.error_network)
        NetworkFailureKind.LOW_NETWORK -> UiText.Resource(R.string.error_low_network)
        NetworkFailureKind.SERVER_UNREACHABLE -> UiText.Resource(R.string.error_server_unreachable)
    }
    AppError.Unauthorized -> UiText.Resource(R.string.error_unauthorized)
    is AppError.Validation -> {
        val text = message.ifBlank { fieldErrors.values.flatten().firstOrNull().orEmpty() }
        if (text.isNotBlank()) UiText.Dynamic(text)
        else UiText.Resource(R.string.error_validation_generic)
    }
    is AppError.Server -> {
        if (code >= 500) {
            UiText.Resource(R.string.error_server_format, code)
        } else if (message.isNotBlank()) {
            UiText.Dynamic(message)
        } else {
            UiText.Resource(R.string.error_server_format, code)
        }
    }
    is AppError.Unknown -> {
        if (!message.isNullOrBlank()) UiText.Dynamic(message)
        else UiText.Resource(R.string.error_generic)
    }
}
