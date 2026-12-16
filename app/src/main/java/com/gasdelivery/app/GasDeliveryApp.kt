package com.gasdelivery.app

import android.app.Application
import com.gasdelivery.app.di.AppContainer
import com.gasdelivery.app.di.DefaultAppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GasDeliveryApp : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        applicationScope.launch(container.dispatchers.io) {
            container.themeManager.hydrate()
            container.sessionManager.hydrate()
        }
    }
}
