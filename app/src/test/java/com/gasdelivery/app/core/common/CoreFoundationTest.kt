package com.gasdelivery.app.core.common

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.fold
import com.gasdelivery.app.core.common.result.map
import com.gasdelivery.app.core.common.result.toReadableMessage
import com.gasdelivery.app.core.common.util.BdPhoneValidationResult
import com.gasdelivery.app.core.common.util.BkashTrxIdValidationResult
import com.gasdelivery.app.core.common.util.Formatters
import com.gasdelivery.app.core.common.util.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreFoundationTest {

    @Test
    fun `AppResult map and fold preserve value and error`() {
        val success: AppResult<Int> = AppResult.Success(10)
        val mapped = success.map { it * 2 }
        assertEquals(20, mapped.fold(onSuccess = { it }, onError = { -1 }))

        val failure: AppResult<Int> = AppResult.Error(AppError.Unauthorized)
        val message = failure.fold(onSuccess = { "" }, onError = { it.toReadableMessage() })
        assertEquals("Your session has expired. Please sign in again.", message)
    }

    @Test
    fun `Validators validate email, phone, BD phone, bKash TrxID, and password cleanly`() {
        assertNull(Validators.validateEmail("user@example.com"))
        assertNotNull(Validators.validateEmail("bad-email"))

        assertNull(Validators.validatePhone("+8801712345678"))
        assertNotNull(Validators.validatePhone("12"))

        assertEquals(
            BdPhoneValidationResult.Valid("01710000001"),
            Validators.validateBdPhone(" 01710000001 ")
        )
        assertEquals(BdPhoneValidationResult.Required, Validators.validateBdPhone(""))
        assertEquals(BdPhoneValidationResult.Valid("01710000001"), Validators.validateBdPhone("+8801710000001"))
        assertEquals(BdPhoneValidationResult.InvalidFormat, Validators.validateBdPhone("02710000001"))
        assertEquals(BdPhoneValidationResult.InvalidFormat, Validators.validateBdPhone("0171000"))

        assertEquals(
            BkashTrxIdValidationResult.Valid("9JK7ABCD12"),
            Validators.validateBkashTrxId("9jk7abcd12")
        )
        assertEquals(BkashTrxIdValidationResult.Required, Validators.validateBkashTrxId(" "))
        assertEquals(BkashTrxIdValidationResult.InvalidFormat, Validators.validateBkashTrxId("ABC123"))
        assertEquals(BkashTrxIdValidationResult.InvalidFormat, Validators.validateBkashTrxId("ABC1234567890"))
        assertEquals(BkashTrxIdValidationResult.InvalidFormat, Validators.validateBkashTrxId("9JK7-BCD12"))

        assertNull(Validators.validatePassword("secure123"))
        assertNotNull(Validators.validatePassword("123"))
    }

    @Test
    fun `Formatters format BDT currency, cylinder weight, and timestamps consistently`() {
        assertEquals("৳12.50", Formatters.formatCurrency(12.5))
        assertEquals("৳2,950.00", Formatters.formatCurrency(2950.0))
        assertEquals("12 kg", Formatters.formatWeightKg(12.0))
        assertEquals("12.5 kg", Formatters.formatWeightKg(12.5))

        assertEquals("2950", Formatters.formatInputAmount(2950.0))
        assertEquals("2950.50", Formatters.formatInputAmount(2950.5))

        assertNotNull(Formatters.parseIsoTimestamp("2026-12-11T21:00:05+06:00"))
        assertNotNull(Formatters.parseIsoTimestamp("2026-12-11T15:00:05.000000Z"))
        assertEquals("2026-12-11", Formatters.formatDayKey("2026-12-11T21:00:05+06:00"))
        assertTrue(Formatters.formatIsoTime("2026-12-11T21:00:05+06:00")?.contains("9:00") == true)
    }
}
