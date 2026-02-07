package com.ifd.scr.licenciafederaldigital.util

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "user_prefs")

object UserPrefs {
    private val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")
    private val USER_PASSWORD = stringPreferencesKey("user_password")

    fun isTermsAccepted(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            prefs[TERMS_ACCEPTED] ?: false
        }
    }

    suspend fun setTermsAccepted(context: Context, value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[TERMS_ACCEPTED] = value
        }
    }

    suspend fun setPassword(context: Context, password: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_PASSWORD] = password
        }
    }


    fun getPassword(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[USER_PASSWORD]
        }
}
