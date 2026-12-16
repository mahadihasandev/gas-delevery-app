package com.gasdelivery.app.feature.auth

import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.result.AppError
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.feature.auth.domain.model.AdminProfile
import com.gasdelivery.app.feature.auth.domain.model.AuthSession
import com.gasdelivery.app.feature.auth.domain.model.CustomerProfile
import com.gasdelivery.app.feature.auth.domain.model.UnifiedAuthSession
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.auth.domain.repository.CustomerRegisterInput
import com.gasdelivery.app.feature.auth.domain.repository.UpdateCustomerProfileInput
import com.gasdelivery.app.feature.auth.presentation.LoginEffect
import com.gasdelivery.app.feature.auth.presentation.LoginEvent
import com.gasdelivery.app.feature.auth.presentation.LoginViewModel
import com.gasdelivery.app.util.FakeTestFixtures
import com.gasdelivery.app.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeAuthRepository : AuthRepository {
        var nextUnifiedResult: AppResult<UnifiedAuthSession> = AppResult.Success(
            UnifiedAuthSession(
                role = AppUserRole.RIDER,
                token = "1|token",
                rider = FakeTestFixtures.sampleRider(),
                message = "Welcome back, Rahim!"
            )
        )
        var lastEmail: String? = null
        var lastPassword: String? = null
        var lastDeviceName: String? = null
        var lastLat: Double? = null
        var lastLng: Double? = null
        var loginCallCount = 0

        override suspend fun unifiedLogin(
            email: String,
            password: String,
            deviceName: String,
            lat: Double?,
            lng: Double?,
            address: String?,
            area: String?
        ): AppResult<UnifiedAuthSession> {
            loginCallCount++
            lastEmail = email
            lastPassword = password
            lastDeviceName = deviceName
            lastLat = lat
            lastLng = lng
            return nextUnifiedResult
        }

        override suspend fun registerCustomer(
            input: CustomerRegisterInput,
            deviceName: String
        ): AppResult<UnifiedAuthSession> = nextUnifiedResult

        override suspend fun loginWithGoogle(
            idToken: String,
            deviceName: String
        ): AppResult<UnifiedAuthSession> = nextUnifiedResult

        override suspend fun logoutCustomer(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun resendVerificationEmail(): AppResult<String> = AppResult.Success("Sent")
        override suspend fun refreshCustomerProfile(): AppResult<CustomerProfile> =
            AppResult.Error(AppError.Unknown())
        override suspend fun updateCustomerProfile(input: UpdateCustomerProfileInput): AppResult<CustomerProfile> =
            AppResult.Error(AppError.Unknown())
        override suspend fun uploadProfileAvatar(avatarData: String): AppResult<String> =
            AppResult.Success("https://example.test/avatar.jpg")

        override suspend fun login(
            phone: String,
            password: String,
            deviceName: String
        ): AppResult<AuthSession> = AppResult.Error(AppError.Unknown())

        override suspend fun logout(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun logoutAdmin(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun refreshAdminProfile(): AppResult<AdminProfile> =
            AppResult.Error(AppError.Unknown())
        override suspend fun registerFcmToken(token: String): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun unregisterFcmToken(): AppResult<Unit> = AppResult.Success(Unit)
    }

    @Test
    fun `rejects invalid email and blank password without calling repository`() {
        val repo = FakeAuthRepository()
        val vm = LoginViewModel(authRepository = repo, deviceNameProvider = { "Pixel 8" })

        vm.onEvent(LoginEvent.EmailChanged("not-an-email"))
        vm.onEvent(LoginEvent.PasswordChanged(""))
        vm.onEvent(LoginEvent.Submit)

        assertEquals(0, repo.loginCallCount)
        assertEquals(UiText.Resource(R.string.validation_email_invalid), vm.uiState.value.emailError)
        assertEquals(UiText.Resource(R.string.validation_password_required), vm.uiState.value.passwordError)
    }

    @Test
    fun `maps 422 field errors from API inline onto email and password fields`() {
        val repo = FakeAuthRepository().apply {
            nextUnifiedResult = AppResult.Error(
                AppError.Validation(
                    message = "The given data was invalid.",
                    fieldErrors = mapOf(
                        "email" to listOf("Email or password is incorrect."),
                        "password" to listOf("Password mismatch.")
                    )
                )
            )
        }
        val vm = LoginViewModel(authRepository = repo, deviceNameProvider = { "Pixel 8" })

        vm.onEvent(LoginEvent.EmailChanged("rahim@gasdelivery.test"))
        vm.onEvent(LoginEvent.PasswordChanged("wrongpass"))
        vm.onEvent(LoginEvent.Submit)

        assertEquals(1, repo.loginCallCount)
        assertEquals(UiText.Dynamic("Email or password is incorrect."), vm.uiState.value.emailError)
        assertEquals(UiText.Dynamic("Password mismatch."), vm.uiState.value.passwordError)
        assertNull(vm.uiState.value.generalError)
    }

    @Test
    fun `submits valid employee email and automatically routes to rider mode`() = runTest {
        val repo = FakeAuthRepository()
        val vm = LoginViewModel(authRepository = repo, deviceNameProvider = { "Pixel 8" })

        vm.onEvent(LoginEvent.EmailChanged(" rahim@gasdelivery.test "))
        vm.onEvent(LoginEvent.PasswordChanged("Rider@123"))
        vm.onEvent(LoginEvent.Submit)

        assertEquals(1, repo.loginCallCount)
        assertEquals("rahim@gasdelivery.test", repo.lastEmail)
        assertEquals("Rider@123", repo.lastPassword)
        assertEquals("Pixel 8", repo.lastDeviceName)

        val firstEffect = vm.effects.first()
        val secondEffect = vm.effects.first()
        assertEquals(LoginEffect.ShowMessage(UiText.Dynamic("Welcome back, Rahim!")), firstEffect)
        assertEquals(LoginEffect.NavigateAfterLogin(AppUserRole.RIDER), secondEffect)
    }

    @Test
    fun `submits admin email and routes to admin dashboard role`() = runTest {
        val repo = FakeAuthRepository().apply {
            nextUnifiedResult = AppResult.Success(
                UnifiedAuthSession(
                    role = AppUserRole.ADMIN,
                    token = "2|admin-token",
                    admin = AdminProfile(
                        id = 1L,
                        name = "Owner Admin",
                        email = "admin@gasdelivery.test",
                        phone = "01710000000",
                        role = AppUserRole.ADMIN,
                        roleLabel = "Admin",
                        permissions = setOf("dashboard.view", "orders.view")
                    ),
                    message = "Welcome back, Owner Admin!"
                )
            )
        }
        val vm = LoginViewModel(authRepository = repo, deviceNameProvider = { "Pixel 8" })

        vm.onEvent(LoginEvent.EmailChanged("admin@gasdelivery.test"))
        vm.onEvent(LoginEvent.PasswordChanged("Admin@123"))
        vm.onEvent(LoginEvent.Submit)

        val firstEffect = vm.effects.first()
        val secondEffect = vm.effects.first()
        assertEquals(LoginEffect.ShowMessage(UiText.Dynamic("Welcome back, Owner Admin!")), firstEffect)
        assertEquals(LoginEffect.NavigateAfterLogin(AppUserRole.ADMIN), secondEffect)
    }
}
