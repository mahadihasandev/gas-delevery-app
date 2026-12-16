package com.gasdelivery.app.feature.profile.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gasdelivery.app.BuildConfig
import com.gasdelivery.app.R
import com.gasdelivery.app.core.common.base.viewModelFactory
import com.gasdelivery.app.core.common.result.AppResult
import com.gasdelivery.app.core.common.result.toUiText
import com.gasdelivery.app.core.common.util.UiText
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.StateContent
import com.gasdelivery.app.core.designsystem.components.SummaryCardSkeleton
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.feature.admin.presentation.AdminImageEncoder
import com.gasdelivery.app.feature.location.service.LocationTrackingService
import com.gasdelivery.app.feature.profile.presentation.components.CashInHandCard
import com.gasdelivery.app.feature.profile.presentation.components.ProfileSettingsCard
import com.gasdelivery.app.feature.profile.presentation.components.RiderIdentityCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    appContainer: AppContainer,
    onLoggedOut: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(
        factory = viewModelFactory {
            ProfileViewModel(
                profileRepository = appContainer.profileRepository,
                sessionManager = appContainer.sessionManager,
                orderRepository = appContainer.orderRepository
            )
        }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isLocationTracking by LocationTrackingService.isTracking.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isUploadingAvatar by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null || isUploadingAvatar) return@rememberLauncherForActivityResult
        scope.launch {
            isUploadingAvatar = true
            val encoded = withContext(Dispatchers.IO) {
                AdminImageEncoder.encodeUriUnderKb(context, uri, maxKb = 200)
            }
            if (encoded == null) {
                isUploadingAvatar = false
                appContainer.toastManager.error("ছবি কনভার্ট করা যায়নি। অন্য ছবি নির্বাচন করুন।")
                return@launch
            }
            when (val res = appContainer.authRepository.uploadProfileAvatar(encoded.dataUri)) {
                is AppResult.Success -> {
                    appContainer.toastManager.success("প্রোফাইল ছবি আপলোড হয়েছে (${encoded.sizeKb} KB)")
                }
                is AppResult.Error -> {
                    appContainer.toastManager.error(res.error.toUiText().asString(context))
                }
            }
            isUploadingAvatar = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onEvent(ProfileEvent.LoadProfile)
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileEffect.LoggedOut -> {
                    LocationTrackingService.stop(context)
                    onLoggedOut()
                }

                is ProfileEffect.ShowMessage -> {
                    val msg = when (val m = effect.message) {
                        is UiText.Dynamic -> m.value
                        is UiText.Resource -> context.getString(m.resId, *m.args.toTypedArray())
                    }
                    onShowSnackbar(msg)
                }
            }
        }
    }

    if (state.showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(ProfileEvent.DismissLogoutDialog) },
            title = { Text(text = stringResource(R.string.profile_logout_confirm_title)) },
            text = { Text(text = stringResource(R.string.profile_logout_confirm_body)) },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(ProfileEvent.ConfirmLogout) }) {
                    Text(
                        text = stringResource(R.string.profile_logout_confirm_action),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(ProfileEvent.DismissLogoutDialog) }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }

    val resolvedError = state.errorMessage?.let { msg ->
        when (msg) {
            is UiText.Dynamic -> msg.value
            is UiText.Resource -> stringResource(msg.resId, *msg.args.toTypedArray())
        }
    }

    StateContent(
        isLoading = state.isLoading,
        errorMessage = resolvedError,
        onRetry = { viewModel.onEvent(ProfileEvent.LoadProfile) },
        modifier = modifier,
        loadingContent = {
            Column(
                modifier = Modifier.padding(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                SummaryCardSkeleton()
                SummaryCardSkeleton()
            }
        }
    ) {
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.onEvent(ProfileEvent.Refresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                val rider = state.rider
                if (rider != null) {
                    item(key = "identity") {
                        RiderIdentityCard(
                            rider = rider,
                            isUploadingAvatar = isUploadingAvatar,
                            onChangeAvatarClick = { avatarPicker.launch("image/*") }
                        )
                    }
                    item(key = "cash_in_hand") {
                        CashInHandCard(cashInHand = rider.cashInHand)
                    }
                }
                item(key = "settings") {
                    ProfileSettingsCard(
                        appVersionLabel = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        isLocationActive = isLocationTracking || (rider?.isOnDuty == true),
                        isLoggingOut = state.isLoggingOut,
                        onLogoutClick = { viewModel.onEvent(ProfileEvent.RequestLogout) }
                    )
                }
            }
        }
    }
}
