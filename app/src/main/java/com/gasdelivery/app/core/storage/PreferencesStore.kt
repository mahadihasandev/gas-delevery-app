package com.gasdelivery.app.core.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gas_delivery_prefs"
)

interface KeyValueStore {
    fun <T> observe(key: Preferences.Key<T>): Flow<T?>
    suspend fun <T> get(key: Preferences.Key<T>): T?
    suspend fun <T> set(key: Preferences.Key<T>, value: T)
    suspend fun <T> remove(key: Preferences.Key<T>)
    suspend fun clear()
}

/**
 * Generic DataStore wrapper so preferences/tokens can be read and updated
 * cleanly without duplicating DataStore edit/map boilerplate.
 */
class PreferencesStore(context: Context) : KeyValueStore {
    private val store: DataStore<Preferences> = context.applicationContext.dataStore

    override fun <T> observe(key: Preferences.Key<T>): Flow<T?> =
        store.data.map { prefs -> prefs[key] }

    override suspend fun <T> get(key: Preferences.Key<T>): T? =
        observe(key).first()

    override suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        store.edit { prefs -> prefs[key] = value }
    }

    override suspend fun <T> remove(key: Preferences.Key<T>) {
        store.edit { prefs -> prefs.remove(key) }
    }

    override suspend fun clear() {
        store.edit { prefs -> prefs.clear() }
    }
}
