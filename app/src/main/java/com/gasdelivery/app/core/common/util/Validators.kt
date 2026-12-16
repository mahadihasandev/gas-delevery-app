package com.gasdelivery.app.core.common.util

/**
 * Centralized form validation rules shared across auth, delivery, and profile forms.
 */
object Validators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val PHONE_REGEX = Regex("^[+]?[0-9\\s-]{7,15}$")
    private val BD_PHONE_REGEX = Regex("^01[3-9]\\d{8}$")
    private val BKASH_TRX_ID_REGEX = Regex("^[A-Z0-9]{8,12}$")

    fun validateRequired(value: String, fieldLabel: String): String? =
        if (value.isBlank()) "$fieldLabel is required" else null

    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !EMAIL_REGEX.matches(email.trim()) -> "Enter a valid email address"
        else -> null
    }

    fun validatePhone(phone: String): String? = when {
        phone.isBlank() -> "Phone number is required"
        !PHONE_REGEX.matches(phone.trim()) -> "Enter a valid phone number"
        else -> null
    }

    /**
     * Accepts BOTH 11-digit Bangladeshi mobile numbers (e.g. `01712345678`)
     * AND numbers with Bangladesh country code (`+8801712345678`, `8801712345678`,
     * `008801712345678`, `+880 01712-345678`) and normalizes to canonical `01XXXXXXXXX`.
     */
    fun validateBdPhone(phone: String): BdPhoneValidationResult {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) return BdPhoneValidationResult.Required

        // Reject letters or unexpected characters while allowing +, spaces, dashes, parens
        if (trimmed.any { !it.isDigit() && it != '+' && it != ' ' && it != '-' && it != '(' && it != ')' }) {
            return BdPhoneValidationResult.InvalidFormat
        }

        var digits = trimmed.filter { it.isDigit() }
        if (digits.startsWith("00880")) {
            digits = digits.drop(2)
        }
        digits = when {
            digits.startsWith("88001") && digits.length == 14 -> digits.drop(3)
            digits.startsWith("880") && digits.length == 13 -> "0" + digits.drop(3)
            else -> digits
        }

        return if (BD_PHONE_REGEX.matches(digits)) {
            BdPhoneValidationResult.Valid(digits)
        } else {
            BdPhoneValidationResult.InvalidFormat
        }
    }

    fun validateBkashTrxId(trxId: String): BkashTrxIdValidationResult {
        val normalized = trxId.trim().uppercase()
        return when {
            normalized.isEmpty() -> BkashTrxIdValidationResult.Required
            !BKASH_TRX_ID_REGEX.matches(normalized) -> BkashTrxIdValidationResult.InvalidFormat
            else -> BkashTrxIdValidationResult.Valid(normalized)
        }
    }

    fun validatePassword(password: String, minLength: Int = 8): String? = when {
        password.isBlank() -> "Password is required"
        password.length < minLength -> "Password must be at least $minLength characters"
        else -> null
    }
}

sealed interface BdPhoneValidationResult {
    data class Valid(val normalized: String) : BdPhoneValidationResult
    data object Required : BdPhoneValidationResult
    data object InvalidFormat : BdPhoneValidationResult
}

sealed interface BkashTrxIdValidationResult {
    data class Valid(val normalized: String) : BkashTrxIdValidationResult
    data object Required : BkashTrxIdValidationResult
    data object InvalidFormat : BkashTrxIdValidationResult
}
