package com.gasdelivery.app.feature.auth.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppTopBar
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.TealLight
import com.gasdelivery.app.core.storage.AppUserRole
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.auth.data.google.GoogleSignInHelper
import com.gasdelivery.app.feature.auth.data.google.GoogleSignInOutcome
import com.gasdelivery.app.feature.auth.presentation.components.CapturedLiveLocation
import com.gasdelivery.app.feature.auth.presentation.components.LoginFormCard
import com.gasdelivery.app.feature.auth.presentation.components.OptionalLiveLocationCard
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    appContainer: AppContainer,
    initialBannerMessage: String? = null,
    onConsumeBannerMessage: () -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToRegister: () -> Unit = {},
    onLoginSuccess: (AppUserRole) -> Unit,
    viewModel: LoginViewModel = viewModel(
        factory = viewModelFactory { LoginViewModel(appContainer.authRepository) }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLaunchingGooglePicker by remember { mutableStateOf(false) }

    LaunchedEffect(initialBannerMessage) {
        if (!initialBannerMessage.isNullOrBlank()) {
            appContainer.toastManager.info(initialBannerMessage)
            onConsumeBannerMessage()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LoginEffect.ShowMessage -> {
                    // Non-blocking toast so NavigateAfterLogin fires immediately (saves ~4s snackbar wait)
                    appContainer.toastManager.success(effect.message.asString(context))
                }
                is LoginEffect.NavigateAfterLogin -> onLoginSuccess(effect.role)
            }
        }
    }

    val contentBlock: @Composable (Modifier) -> Unit = { contentModifier ->
        Box(
            modifier = contentModifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.md, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(FlameOrange, FlameAmber))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.login_brand_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = stringResource(R.string.login_brand_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LoginFormCard(
                    state = state.copy(isGoogleSubmitting = state.isGoogleSubmitting || isLaunchingGooglePicker),
                    onEmailChanged = { viewModel.onEvent(LoginEvent.EmailChanged(it)) },
                    onPasswordChanged = { viewModel.onEvent(LoginEvent.PasswordChanged(it)) },
                    onTogglePasswordVisibility = { viewModel.onEvent(LoginEvent.TogglePasswordVisibility) },
                    onSubmit = { viewModel.onEvent(LoginEvent.Submit) },
                    onGoogleClick = {
                        if (isLaunchingGooglePicker || state.isGoogleSubmitting || state.isSubmitting) return@LoginFormCard
                        scope.launch {
                            isLaunchingGooglePicker = true
                            val outcome = GoogleSignInHelper.signIn(context)
                            isLaunchingGooglePicker = false
                            when (outcome) {
                                is GoogleSignInOutcome.Success -> {
                                    viewModel.onEvent(LoginEvent.GoogleIdTokenReceived(outcome.idToken))
                                }
                                is GoogleSignInOutcome.NotConfigured -> {
                                    appContainer.toastManager.info(outcome.message)
                                }
                                is GoogleSignInOutcome.Failed -> {
                                    viewModel.onEvent(LoginEvent.GoogleSignInError(outcome.message))
                                }
                                GoogleSignInOutcome.Cancelled -> Unit
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                OptionalLiveLocationCard(
                    selectedLocation = if (state.selectedLat != null && state.selectedLng != null) {
                        CapturedLiveLocation(
                            lat = state.selectedLat!!,
                            lng = state.selectedLng!!,
                            address = state.selectedAddress,
                            area = state.selectedArea
                        )
                    } else {
                        null
                    },
                    enabled = !state.isSubmitting && !state.isGoogleSubmitting,
                    onLocationCaptured = { loc ->
                        viewModel.onEvent(
                            LoginEvent.LiveLocationSelected(
                                lat = loc.lat,
                                lng = loc.lng,
                                address = loc.address,
                                area = loc.area
                            )
                        )
                    },
                    onLocationCleared = { viewModel.onEvent(LoginEvent.ClearLiveLocation) },
                    title = "লাইভ লোকেশন (Live Location - Optional)",
                    subtitle = "দ্রুত ডেলিভারির জন্য বর্তমান জিপিএস সেভ করুন"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No account?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateToRegister,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Sign up",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.login_footer_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = AppSpacing.sm)
                )
            }
        }
    }

    if (onNavigateBack != null) {
        Scaffold(
            topBar = {
                AppTopBar(
                    title = stringResource(R.string.login_card_title),
                    onNavigateBack = onNavigateBack
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            contentBlock(
                Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            )
        }
    } else {
        contentBlock(Modifier)
    }
}
