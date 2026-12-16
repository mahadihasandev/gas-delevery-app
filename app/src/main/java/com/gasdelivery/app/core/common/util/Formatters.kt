package com.gasdelivery.app.core.common.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Shared formatting utilities so currency, quantities, and timestamps
 * stay consistent across the entire rider app.
 */
object Formatters {
    private val dhakaTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Dhaka")
    private val fractionalSecondsRegex = Regex("\\.\\d+")
    private val colonOffsetRegex = Regex("([+-]\\d{2}):(\\d{2})$")

    fun formatCurrency(amount: Double, currencySymbol: String = "৳"): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "$currencySymbol${formatter.format(amount)}"
    }

    fun formatInputAmount(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            amount.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", amount)
        }
    }

    fun formatWeightKg(kg: Double): String {
        val clean = if (kg % 1.0 == 0.0) kg.toInt().toString() else kg.toString()
        return "$clean kg"
    }

    /**
     * Parses an ISO-8601 timestamp (including +06:00 offsets or Z with fractional seconds)
     * safely on API 24+.
     */
    fun parseIsoTimestamp(raw: String?): Date? {
        if (raw.isNullOrBlank()) return null
        val normalized = raw.trim()
            .replace(fractionalSecondsRegex, "")
            .let { value ->
                when {
                    value.endsWith("Z") -> value.dropLast(1) + "+0000"
                    else -> colonOffsetRegex.replace(value, "$1$2")
                }
            }
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    if (!pattern.endsWith("Z")) {
                        timeZone = dhakaTimeZone
                    }
                }.parse(normalized)
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    fun formatIsoTimestampNow(epochMillis: Long = System.currentTimeMillis()): String {
        val raw = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).apply {
            timeZone = dhakaTimeZone
        }.format(Date(epochMillis))
        return if (raw.length > 5) {
            raw.dropLast(2) + ":" + raw.takeLast(2)
        } else {
            raw
        }
    }

    fun formatIsoTime(raw: String?): String? {
        val date = parseIsoTimestamp(raw) ?: return null
        return SimpleDateFormat("h:mm a", Locale.US).apply {
            timeZone = dhakaTimeZone
        }.format(date)
    }

    fun formatIsoDateTime(raw: String?): String? {
        val date = parseIsoTimestamp(raw) ?: return null
        return SimpleDateFormat("dd MMM, h:mm a", Locale.US).apply {
            timeZone = dhakaTimeZone
        }.format(date)
    }

    fun formatDayKey(raw: String?): String {
        val date = parseIsoTimestamp(raw) ?: return ""
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = dhakaTimeZone
        }.format(date)
    }

    fun formatDayDisplay(
        dayKey: String,
        todayLabel: String,
        yesterdayLabel: String,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        if (dayKey.isBlank()) return ""
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = dhakaTimeZone
        }.format(Date(nowMillis))
        if (dayKey == todayKey) return todayLabel

        val cal = Calendar.getInstance(dhakaTimeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = dhakaTimeZone
        }.format(cal.time)
        if (dayKey == yesterdayKey) return yesterdayLabel

        val parsedDay = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = dhakaTimeZone
            }.parse(dayKey)
        }.getOrNull() ?: return dayKey

        return SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).apply {
            timeZone = dhakaTimeZone
        }.format(parsedDay)
    }
}
