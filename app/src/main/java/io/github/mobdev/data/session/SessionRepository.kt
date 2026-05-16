package io.github.mobdev.data.session

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(name = "chat_session")

class SessionRepository(
    private val context: Context
) : AuthTokenProvider {

    @Volatile
    private var cachedSession: StoredSession? = null

    suspend fun loadStoredSession(): StoredSession? {
        val preferences = context.sessionDataStore.data.first()
        val username = preferences[USERNAME_KEY]
        val password = preferences[PASSWORD_KEY]
        val token = preferences[TOKEN_KEY]

        val session = if (username.isNullOrBlank() || password.isNullOrBlank()) {
            null
        } else {
            StoredSession(
                username = username,
                password = password,
                token = token?.takeUnless(String::isBlank)
            )
        }

        cachedSession = session
        return session
    }

    suspend fun saveSession(
        username: String,
        password: String,
        token: String
    ) {
        val session = StoredSession(
            username = username,
            password = password,
            token = token
        )

        context.sessionDataStore.edit { preferences ->
            preferences[USERNAME_KEY] = username
            preferences[PASSWORD_KEY] = password
            preferences[TOKEN_KEY] = token
        }

        cachedSession = session
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { preferences ->
            preferences.remove(USERNAME_KEY)
            preferences.remove(PASSWORD_KEY)
            preferences.remove(TOKEN_KEY)
        }

        cachedSession = null
    }

    suspend fun clearToken() {
        val session = cachedSession
        context.sessionDataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }

        cachedSession = session?.copy(token = null)
    }

    fun currentSession(): StoredSession? = cachedSession

    override fun currentToken() = cachedSession?.token

    companion object {
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val PASSWORD_KEY = stringPreferencesKey("password")
        private val TOKEN_KEY = stringPreferencesKey("token")
    }
}
