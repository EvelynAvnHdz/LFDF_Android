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
    private val PHONE = stringPreferencesKey("phone")
    private val EMAIL = stringPreferencesKey("email")
    private val PIN = stringPreferencesKey("pin")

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
    suspend fun setPhone(context: Context, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[PHONE] = phone
        }
    }
    suspend fun setEmail(context: Context, email: String?) {
        context.dataStore.edit { prefs ->
            prefs[EMAIL] = email as String
        }
    }

    suspend fun setPIN(context: Context, pin: String?) {
        context.dataStore.edit { prefs ->
            if (pin != null) {
                prefs[PIN] = pin
            } else {
                prefs.remove(PIN)
            }
        }
    }



    fun getPassword(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[USER_PASSWORD]
        }
    fun getEmail(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[EMAIL]
        }
    fun getPhone(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[PHONE]
        }


    fun getPIN(context: Context): Flow<String?> =
        context.dataStore.data.map { prefs ->
            prefs[PIN]
        }

}
