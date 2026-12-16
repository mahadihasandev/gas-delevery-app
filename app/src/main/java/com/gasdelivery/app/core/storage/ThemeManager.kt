package com.gasdelivery.app.core.storage

import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the user's appearance preference. Defaults to Light Mode (isDarkMode = false)
 * and allows instant switching to Dark Mode across the entire app.
 */
class ThemeManager(
    private val preferencesStore: KeyValueStore
) {
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    suspend fun hydrate() {
        _isDarkMode.value = preferencesStore.get(KEY_DARK_MODE) ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        preferencesStore.set(KEY_DARK_MODE, enabled)
    }

    suspend fun toggle() {
        setDarkMode(!_isDarkMode.value)
    }

    private companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("app_dark_mode")
    }
}
