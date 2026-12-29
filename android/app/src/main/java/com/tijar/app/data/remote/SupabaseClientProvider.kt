package com.tijar.app.data.remote

import android.content.Context
import com.tijar.app.core.config.SupabaseConfig
import com.tijar.app.core.security.KeystoreSessionManager
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.serialization.json.Json

/**
 * Creates a singleton [SupabaseClient] only when valid public client configuration exists.
 * Returns null when BuildConfig still holds empty placeholders so the app stays honest
 * and displays a configuration banner instead of crashing or hardcoding credentials.
 */
object SupabaseClientProvider {
    private const val AUTH_DEEP_LINK_SCHEME = "com.tijar.app"
    private const val AUTH_DEEP_LINK_HOST = "auth-callback"

    fun createIfConfigured(
        context: Context,
        config: SupabaseConfig
    ): SupabaseClient? {
        if (!config.isConfigured) return null

        val sessionManager = KeystoreSessionManager(context)

        return createSupabaseClient(
            supabaseUrl = config.url,
            supabaseKey = config.publishableKey
        ) {
            httpEngine = OkHttp.create()
            defaultSerializer = KotlinXSerializer(
                Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                    explicitNulls = false
                }
            )
            install(Auth) {
                this.sessionManager = sessionManager
                scheme = AUTH_DEEP_LINK_SCHEME
                host = AUTH_DEEP_LINK_HOST
            }
            install(Postgrest)
        }
    }
}
