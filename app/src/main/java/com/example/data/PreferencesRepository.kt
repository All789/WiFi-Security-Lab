package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wifi_security_lab_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        fun checklistKey(index: Int) = booleanPreferencesKey("router_check_$index")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.BENGALI.code -> AppLanguage.BENGALI
            else -> AppLanguage.ENGLISH
        }
    }

    val routerChecklistFlow: Flow<List<Boolean>> = context.dataStore.data.map { prefs ->
        List(6) { index ->
            prefs[Keys.checklistKey(index)] ?: false
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun toggleRouterChecklistItem(index: Int, checked: Boolean) {
        if (index !in 0..5) return
        context.dataStore.edit { prefs ->
            prefs[Keys.checklistKey(index)] = checked
        }
    }
}
