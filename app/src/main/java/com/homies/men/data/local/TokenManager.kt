package com.homies.men.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.homies.men.data.model.GoogleProfileCache
import com.homies.men.data.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "homies_prefs")

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val USER_JSON = stringPreferencesKey("user_json")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val GOOGLE_CACHE = stringPreferencesKey("google_profile_cache")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[Keys.TOKEN] }
    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_LOGGED_IN] ?: false }
    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDING_COMPLETED] ?: false }
    val userFlow: Flow<User?> = context.dataStore.data.map { prefs ->
        prefs[Keys.USER_JSON]?.let { runCatching { gson.fromJson(it, User::class.java) }.getOrNull() }
    }

    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun getUser(): User? = userFlow.first()

    suspend fun isOnboardingCompleted(): Boolean = onboardingCompletedFlow.first()

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun saveSession(token: String, user: User, isLoggedIn: Boolean = false) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_JSON] = gson.toJson(user)
            prefs[Keys.IS_LOGGED_IN] = isLoggedIn
        }
    }

    suspend fun updateUser(user: User) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_JSON] = gson.toJson(user)
        }
    }

    suspend fun setLoggedIn(isLoggedIn: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = isLoggedIn
        }
    }

    suspend fun saveGoogleProfileCache(cache: GoogleProfileCache) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GOOGLE_CACHE] = gson.toJson(cache)
        }
    }

    suspend fun getGoogleProfileCache(): GoogleProfileCache? {
        val json = context.dataStore.data.map { it[Keys.GOOGLE_CACHE] }.first()
        return json?.let { runCatching { gson.fromJson(it, GoogleProfileCache::class.java) }.getOrNull() }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
            prefs.remove(Keys.USER_JSON)
            prefs.remove(Keys.IS_LOGGED_IN)
            prefs.remove(Keys.GOOGLE_CACHE)
        }
    }
}
