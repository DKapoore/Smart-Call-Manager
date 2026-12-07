package com.smartcallmanager.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.scmDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smart_call_manager_prefs"
)

data class AppPreferences(
    val isDarkTheme: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val masterAutomationEnabled: Boolean = true,
    val allCallsForwardingEnabled: Boolean = false,
    val defaultAutomationSim: Int = 1,
    val sipServerUri: String = ""
)

class AppPreferencesDataStore(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("scm_is_dark_theme")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("scm_onboarding_completed")
        val MASTER_AUTOMATION = booleanPreferencesKey("scm_master_automation")
        val ALL_CALLS_FORWARDING = booleanPreferencesKey("scm_all_calls_forwarding")
        val DEFAULT_AUTOMATION_SIM = intPreferencesKey("scm_default_sim")
        val SIP_SERVER_URI = stringPreferencesKey("scm_sip_server_uri")
    }

    val preferencesFlow: Flow<AppPreferences> = context.scmDataStore.data.map { prefs ->
        AppPreferences(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            masterAutomationEnabled = prefs[Keys.MASTER_AUTOMATION] ?: true,
            allCallsForwardingEnabled = prefs[Keys.ALL_CALLS_FORWARDING] ?: false,
            defaultAutomationSim = prefs[Keys.DEFAULT_AUTOMATION_SIM] ?: 1,
            sipServerUri = prefs[Keys.SIP_SERVER_URI] ?: ""
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.scmDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.scmDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setMasterAutomation(enabled: Boolean) {
        context.scmDataStore.edit { it[Keys.MASTER_AUTOMATION] = enabled }
    }

    suspend fun setAllCallsForwarding(enabled: Boolean) {
        context.scmDataStore.edit { it[Keys.ALL_CALLS_FORWARDING] = enabled }
    }

    suspend fun setDefaultAutomationSim(simSlot: Int) {
        context.scmDataStore.edit { it[Keys.DEFAULT_AUTOMATION_SIM] = simSlot.coerceIn(1, 2) }
    }

    suspend fun setSipServerUri(uri: String) {
        context.scmDataStore.edit { it[Keys.SIP_SERVER_URI] = uri.trim() }
    }
}
