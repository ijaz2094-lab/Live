package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.betaDataStore by preferencesDataStore(name = "beta_options_prefs")

data class BetaOptionsState(
    val pipEnabled: Boolean = true,
    val autoPipEnabled: Boolean = true
)

class BetaOptionsStore(context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val PIP_ENABLED = booleanPreferencesKey("beta_pip_enabled")
        val AUTO_PIP_ENABLED = booleanPreferencesKey("beta_auto_pip_enabled")
    }

    val state: Flow<BetaOptionsState> = appContext.betaDataStore.data.map { prefs ->
        BetaOptionsState(
            pipEnabled = prefs[Keys.PIP_ENABLED] ?: true,
            autoPipEnabled = prefs[Keys.AUTO_PIP_ENABLED] ?: true
        )
    }

    suspend fun setPipEnabled(enabled: Boolean) {
        appContext.betaDataStore.edit { prefs ->
            prefs[Keys.PIP_ENABLED] = enabled
        }
    }

    suspend fun setAutoPipEnabled(enabled: Boolean) {
        appContext.betaDataStore.edit { prefs ->
            prefs[Keys.AUTO_PIP_ENABLED] = enabled
        }
    }
}
