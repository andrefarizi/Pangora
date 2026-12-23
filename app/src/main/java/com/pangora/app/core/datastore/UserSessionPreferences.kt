package com.pangora.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pangoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "pangora_session_prefs")

data class SessionPrefsSnapshot(
    val hasSeenOnboarding: Boolean = false,
    val hasCompletedTour: Boolean = false,
    val userEmail: String = "",
    val recentSearches: List<String> = emptyList()
)

class UserSessionPreferences(private val context: Context) {
    val snapshotFlow: Flow<SessionPrefsSnapshot> = context.pangoraDataStore.data.map { p ->
        SessionPrefsSnapshot(
            hasSeenOnboarding = p[KEY_ONBOARDING] ?: false,
            hasCompletedTour = p[KEY_TOUR] ?: false,
            userEmail = p[KEY_USER_EMAIL] ?: "",
            recentSearches = p[KEY_RECENT_SEARCHES]?.split("\n")?.filter { it.isNotBlank() }.orEmpty()
        )
    }

    suspend fun setOnboardingSeen(seen: Boolean) {
        context.pangoraDataStore.edit { it[KEY_ONBOARDING] = seen }
    }

    suspend fun setTourCompleted(done: Boolean) {
        context.pangoraDataStore.edit { it[KEY_TOUR] = done }
    }

    suspend fun setUserEmail(email: String) {
        context.pangoraDataStore.edit { it[KEY_USER_EMAIL] = email }
    }

    suspend fun setRecentSearches(terms: List<String>) {
        context.pangoraDataStore.edit { it[KEY_RECENT_SEARCHES] = terms.joinToString("\n") }
    }

    companion object {
        private val KEY_RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        private val KEY_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        private val KEY_TOUR = booleanPreferencesKey("has_completed_tour")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }
}
