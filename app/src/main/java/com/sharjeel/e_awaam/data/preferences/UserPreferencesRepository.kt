package com.sharjeel.e_awaam.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sharjeel.e_awaam.domain.model.LanguageTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "eawaam_user_prefs")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("selected_language")
        private val KEY_DATA_SAVER = booleanPreferencesKey("data_saver_mode")
        private val KEY_CONSENT_GIVEN = booleanPreferencesKey("privacy_consent_given")
        private val KEY_ASSISTED_MODE = booleanPreferencesKey("assisted_helper_mode")
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    val selectedLanguage: Flow<LanguageTag> = context.dataStore.data
        .map { prefs ->
            val code = prefs[KEY_LANGUAGE]?.trim().orEmpty().ifEmpty { LanguageTag.URDU.code }
            LanguageTag.entries.find { it.code.equals(code, ignoreCase = true) } ?: LanguageTag.URDU
        }
        .distinctUntilChanged()

    val isDataSaverEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DATA_SAVER] ?: false
    }

    val isConsentGiven: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_CONSENT_GIVEN] ?: false
    }

    val isAssistedMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ASSISTED_MODE] ?: false
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_LOGGED_IN] ?: false
    }

    suspend fun setLanguage(language: LanguageTag) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.code
        }
    }

    suspend fun setDataSaver(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DATA_SAVER] = enabled
        }
    }

    suspend fun setConsent(given: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CONSENT_GIVEN] = given
        }
    }

    suspend fun setAssistedMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ASSISTED_MODE] = enabled
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = loggedIn
        }
    }
}
