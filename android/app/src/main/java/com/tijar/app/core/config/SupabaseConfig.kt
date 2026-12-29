package com.tijar.app.core.config

import com.tijar.app.BuildConfig

/**
 * Validated runtime configuration for connecting to Supabase.
 *
 * Strictly accepts only the public Project URL and Publishable/anon key.
 * Rejects empty placeholders, non-HTTPS URLs, and accidentally pasted service_role keys.
 */
data class SupabaseConfig(
    val url: String,
    val publishableKey: String
) {
    val isConfigured: Boolean
        get() = isValidUrl(url) && isValidPublishableKey(publishableKey)

    companion object {
        fun fromBuildConfig(): SupabaseConfig = SupabaseConfig(
            url = BuildConfig.SUPABASE_URL.trim(),
            publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()
        )

        private fun isValidUrl(value: String): Boolean {
            if (value.isBlank()) return false
            if (value.contains("YOUR_PROJECT_REF", ignoreCase = true)) return false
            return value.startsWith("https://")
        }

        private fun isValidPublishableKey(value: String): Boolean {
            if (value.isBlank()) return false
            if (value.contains("YOUR_SUPABASE_PUBLISHABLE_KEY", ignoreCase = true)) return false
            // Extra safeguard against accidental embedding of privileged keys.
            if (value.contains("service_role", ignoreCase = true)) return false
            return true
        }
    }
}
