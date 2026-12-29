package com.tijar.app.core.security

import android.content.Context
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Custom Supabase [SessionManager] storing encrypted [UserSession] JSON
 * via Android Keystore inside backup-excluded private SharedPreferences.
 *
 * Per supabase-kt v3 requirements, [Json.encodeDefaults] is set to true so
 * optional/default session properties deserialize reliably across restarts.
 */
class KeystoreSessionManager(
    context: Context
) : SessionManager {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    override suspend fun saveSession(session: UserSession) {
        withContext(Dispatchers.IO) {
            val serialized = json.encodeToString(session)
            val encrypted = KeystoreCryptoHelper.encrypt(serialized)
            prefs.edit().putString(KEY_ENCRYPTED_SESSION, encrypted).apply()
        }
    }

    override suspend fun loadSession(): UserSession? = withContext(Dispatchers.IO) {
        val encrypted = prefs.getString(KEY_ENCRYPTED_SESSION, null) ?: return@withContext null
        try {
            val decrypted = KeystoreCryptoHelper.decrypt(encrypted)
            json.decodeFromString<UserSession>(decrypted)
        } catch (_: Exception) {
            // Clear unreadable/invalidated session cleanly so the user is prompted to sign in again.
            prefs.edit().remove(KEY_ENCRYPTED_SESSION).apply()
            null
        }
    }

    override suspend fun deleteSession() {
        withContext(Dispatchers.IO) {
            prefs.edit().remove(KEY_ENCRYPTED_SESSION).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "tijar_secure_session"
        private const val KEY_ENCRYPTED_SESSION = "encrypted_user_session"
    }
}
