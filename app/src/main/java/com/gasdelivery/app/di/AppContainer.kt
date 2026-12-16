package com.gasdelivery.app.di

import android.content.Context
import com.gasdelivery.app.core.common.dispatcher.DefaultDispatcherProvider
import com.gasdelivery.app.core.common.dispatcher.DispatcherProvider
import com.gasdelivery.app.core.designsystem.components.ToastManager
import com.gasdelivery.app.core.network.ApiClient
import com.gasdelivery.app.core.network.ApiConfig
import com.gasdelivery.app.core.network.AuthInterceptor
import com.gasdelivery.app.core.network.GasDeliveryApi
import com.gasdelivery.app.core.network.NetworkGasDeliveryApi
import com.gasdelivery.app.core.network.NetworkStatusChecker
import com.gasdelivery.app.core.network.addDebugLogging
import com.gasdelivery.app.core.storage.PreferencesStore
import com.gasdelivery.app.core.storage.SessionManager
import com.gasdelivery.app.core.storage.ThemeManager
import com.gasdelivery.app.feature.admin.data.repository.AdminRepositoryImpl
import com.gasdelivery.app.feature.admin.domain.repository.AdminRepository
import com.gasdelivery.app.feature.auth.data.repository.AuthRepositoryImpl
import com.gasdelivery.app.feature.auth.domain.repository.AuthRepository
import com.gasdelivery.app.feature.customer.data.repository.CustomerRepositoryImpl
import com.gasdelivery.app.feature.customer.domain.CartManager
import com.gasdelivery.app.feature.customer.domain.repository.CustomerRepository
import com.gasdelivery.app.feature.home.data.repository.HomeRepositoryImpl
import com.gasdelivery.app.feature.home.domain.repository.HomeRepository
import com.gasdelivery.app.feature.location.data.repository.LocationRepositoryImpl
import com.gasdelivery.app.feature.location.domain.LocationBufferManager
import com.gasdelivery.app.feature.location.domain.repository.LocationRepository
import com.gasdelivery.app.feature.order.data.repository.OrderRepositoryImpl
import com.gasdelivery.app.feature.order.domain.IncomingOrderQueueManager
import com.gasdelivery.app.feature.order.domain.repository.OrderRepository
import com.gasdelivery.app.feature.profile.data.repository.ProfileRepositoryImpl
import com.gasdelivery.app.feature.profile.domain.repository.ProfileRepository
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Lightweight manual dependency injection container.
 * Keeps dependencies explicit and constructor-injected so switching to Hilt/Koin
 * later requires no architectural changes.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val json: Json
    val preferencesStore: PreferencesStore
    val sessionManager: SessionManager
    val themeManager: ThemeManager
    val toastManager: ToastManager
    val cartManager: CartManager
    val apiClient: ApiClient
    val gasDeliveryApi: GasDeliveryApi
    val authRepository: AuthRepository
    val adminRepository: AdminRepository
    val customerRepository: CustomerRepository
    val homeRepository: HomeRepository
    val orderRepository: OrderRepository
    val incomingOrderQueueManager: IncomingOrderQueueManager
    val profileRepository: ProfileRepository
    val locationRepository: LocationRepository
    val locationBufferManager: LocationBufferManager
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
    }

    @OptIn(ExperimentalSerializationApi::class)
    override val json: Json by lazy {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true
            explicitNulls = false
        }
    }

    override val preferencesStore: PreferencesStore by lazy {
        PreferencesStore(appContext)
    }

    override val sessionManager: SessionManager by lazy {
        SessionManager(preferencesStore)
    }

    override val themeManager: ThemeManager by lazy {
        ThemeManager(preferencesStore)
    }

    override val toastManager: ToastManager by lazy {
        ToastManager()
    }

    override val cartManager: CartManager by lazy {
        CartManager()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(ApiConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(ApiConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(ApiConfig.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor { sessionManager.currentToken() })
            .addDebugLogging()
            .build()
    }

    private val networkStatusChecker: NetworkStatusChecker by lazy {
        NetworkStatusChecker(appContext)
    }

    override val apiClient: ApiClient by lazy {
        ApiClient(
            okHttpClient = okHttpClient,
            json = json,
            dispatchers = dispatchers,
            onUnauthorized = { sessionManager.handleUnauthorized() },
            isNetworkAvailable = { networkStatusChecker.isOnline() }
        )
    }

    override val gasDeliveryApi: GasDeliveryApi by lazy {
        NetworkGasDeliveryApi(apiClient = apiClient)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(api = gasDeliveryApi, sessionManager = sessionManager)
    }

    override val adminRepository: AdminRepository by lazy {
        AdminRepositoryImpl(api = gasDeliveryApi)
    }

    override val customerRepository: CustomerRepository by lazy {
        CustomerRepositoryImpl(api = gasDeliveryApi, cartManager = cartManager)
    }

    override val homeRepository: HomeRepository by lazy {
        HomeRepositoryImpl(api = gasDeliveryApi, sessionManager = sessionManager)
    }

    override val orderRepository: OrderRepository by lazy {
        OrderRepositoryImpl(api = gasDeliveryApi)
    }

    override val incomingOrderQueueManager: IncomingOrderQueueManager by lazy {
        IncomingOrderQueueManager()
    }

    override val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(api = gasDeliveryApi, sessionManager = sessionManager)
    }

    override val locationRepository: LocationRepository by lazy {
        LocationRepositoryImpl(api = gasDeliveryApi)
    }

    override val locationBufferManager: LocationBufferManager by lazy {
        LocationBufferManager(locationRepository = locationRepository)
    }
}
