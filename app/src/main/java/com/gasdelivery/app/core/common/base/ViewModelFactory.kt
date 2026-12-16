package com.gasdelivery.app.core.common.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Single reusable ViewModel factory helper to avoid writing boilerplate
 * ViewModelProvider.Factory classes per feature.
 */
inline fun <reified VM : ViewModel> viewModelFactory(
    crossinline creator: () -> VM
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(VM::class.java)) {
            "Expected ${VM::class.java.name} but got ${modelClass.name}"
        }
        return creator() as T
    }
}
