package com.pangora.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pangoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "pangora_session_prefs")

data class SessionPrefsSnapshot(
    val hasSeenOnboarding: Boolean = false,
    val hasCompletedTour: Boolean = false,
    val activeAddressLabel: String = "Kos Raka, Jl. Melati",
    val activeAddressDetail: String = "Jl. Melati No. 14 · 8 warung hemat sekitar",
    val activeLat: Double = 3.5621,
    val activeLng: Double = 98.6565,
    val remindersMasterEnabled: Boolean = true,
    val userEmail: String = ""
)

class UserSessionPreferences(private val context: Context) {
    val snapshotFlow: Flow<SessionPrefsSnapshot> = context.pangoraDataStore.data.map { p ->
        SessionPrefsSnapshot(
            hasSeenOnboarding = p[KEY_ONBOARDING] ?: false,
            hasCompletedTour = p[KEY_TOUR] ?: false,
            activeAddressLabel = p[KEY_ADDRESS_LABEL] ?: "Kos Raka, Jl. Melati",
            activeAddressDetail = p[KEY_ADDRESS_DETAIL] ?: "Jl. Melati No. 14 · 8 warung hemat sekitar",
            activeLat = p[KEY_LAT] ?: 3.5621,
            activeLng = p[KEY_LNG] ?: 98.6565,
            remindersMasterEnabled = p[KEY_REMINDERS_MASTER] ?: true,
            userEmail = p[KEY_USER_EMAIL] ?: ""
        )
    }

    suspend fun setOnboardingSeen(seen: Boolean) {
        context.pangoraDataStore.edit { it[KEY_ONBOARDING] = seen }
    }

    suspend fun setTourCompleted(done: Boolean) {
        context.pangoraDataStore.edit { it[KEY_TOUR] = done }
    }

    suspend fun setActiveLocation(label: String, detail: String, lat: Double, lng: Double) {
        context.pangoraDataStore.edit {
            it[KEY_ADDRESS_LABEL] = label
            it[KEY_ADDRESS_DETAIL] = detail
            it[KEY_LAT] = lat
            it[KEY_LNG] = lng
        }
    }

    suspend fun setRemindersMasterEnabled(enabled: Boolean) {
        context.pangoraDataStore.edit { it[KEY_REMINDERS_MASTER] = enabled }
    }

    suspend fun setUserEmail(email: String) {
        context.pangoraDataStore.edit { it[KEY_USER_EMAIL] = email }
    }

    companion object {
        private val KEY_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        private val KEY_TOUR = booleanPreferencesKey("has_completed_tour")
        private val KEY_ADDRESS_LABEL = stringPreferencesKey("active_address_label")
        private val KEY_ADDRESS_DETAIL = stringPreferencesKey("active_address_detail")
        private val KEY_LAT = doublePreferencesKey("active_lat")
        private val KEY_LNG = doublePreferencesKey("active_lng")
        private val KEY_REMINDERS_MASTER = booleanPreferencesKey("reminders_master_enabled")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }
}
