package com.baris.musicdownloader.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    companion object {
        val KEY_WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val KEY_OVERWRITE_USB = booleanPreferencesKey("overwrite_usb")
        val KEY_DELETE_AFTER_TRANSFER = booleanPreferencesKey("delete_after_transfer")
    }

    val wifiOnly: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_WIFI_ONLY] ?: false
    }

    val overwriteUsb: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_OVERWRITE_USB] ?: true
    }

    val deleteAfterTransfer: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DELETE_AFTER_TRANSFER] ?: false
    }

    suspend fun setWifiOnly(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_WIFI_ONLY] = value }
    }

    suspend fun setOverwriteUsb(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_OVERWRITE_USB] = value }
    }

    suspend fun setDeleteAfterTransfer(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_DELETE_AFTER_TRANSFER] = value }
    }
}
