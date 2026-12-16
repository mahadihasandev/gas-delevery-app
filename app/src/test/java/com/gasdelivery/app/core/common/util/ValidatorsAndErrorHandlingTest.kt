package com.gasdelivery.app.core.common.util

import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.NetworkFailureKind
import com.gasdelivery.app.core.common.result.toReadableMessage
import com.gasdelivery.app.core.network.SafeApiCall
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ValidatorsAndErrorHandlingTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `validateBdPhone accepts both 11-digit local and +880 country code formats`() {
        val validInputs = listOf(
            "01712345678",
            "+8801712345678",
            "8801712345678",
            "008801712345678",
            "+880 1712-345678",
            "+880 01712345678"
        )

        validInputs.forEach { input ->
            val result = Validators.validateBdPhone(input)
            assertTrue("Expected $input to be valid", result is BdPhoneValidationResult.Valid)
            assertEquals("01712345678", (result as BdPhoneValidationResult.Valid).normalized)
        }

        assertEquals(BdPhoneValidationResult.Required, Validators.validateBdPhone("   "))
        assertEquals(BdPhoneValidationResult.InvalidFormat, Validators.validateBdPhone("01112345678"))
        assertEquals(BdPhoneValidationResult.InvalidFormat, Validators.validateBdPhone("+15551234567"))
        assertEquals(BdPhoneValidationResult.InvalidFormat, Validators.validateBdPhone("0171234"))
    }

    @Test
    fun `SafeApiCall classifies no internet, low network, and server errors distinctly`() {
        val noNet = SafeApiCall.mapIoError(UnknownHostException("offline"), hasNetwork = false)
        assertEquals(NetworkFailureKind.NO_INTERNET, noNet.kind)
        assertTrue(noNet.toReadableMessage().lowercase().contains("no internet"))

        val lowNet = SafeApiCall.mapIoError(SocketTimeoutException("timeout"), hasNetwork = true)
        assertEquals(NetworkFailureKind.LOW_NETWORK, lowNet.kind)
        assertTrue(lowNet.toReadableMessage().lowercase().contains("low"))

        val unreachable = SafeApiCall.mapIoError(ConnectException("refused"), hasNetwork = true)
        assertEquals(NetworkFailureKind.SERVER_UNREACHABLE, unreachable.kind)
        assertTrue(unreachable.toReadableMessage().lowercase().contains("server error"))

        val http500 = SafeApiCall.mapHttpError(500, "<html>Internal Error</html>", json)
        assertTrue(http500 is AppError.Server)
        assertTrue(http500.toReadableMessage().lowercase().contains("server error"))
    }
}
