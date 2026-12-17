package com.example.lingoFlix.data

import android.content.Context

/**
 * Single source of truth for the LingoFlix backend address.
 *
 * The user-saved server URL (Settings screen, stored in "lingo_prefs")
 * wins; the emulator loopback is only a development fallback so a real
 * phone never silently talks to 10.0.2.2.
 */
object ServerConfig {
    private const val PREFS = "lingo_prefs"
    const val KEY_SERVER_URL = "server_url"
    const val KEY_API_KEY = "server_api_key"
    const val EMULATOR_FALLBACK = "http://10.0.2.2:8000/"

    fun baseUrl(context: Context): String {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_SERVER_URL, null)?.trim().orEmpty()
        val url = saved.ifEmpty { EMULATOR_FALLBACK }
        return if (url.endsWith("/")) url else "$url/"
    }

    /** Optional shared key sent as X-API-Key when the server sets LINGO_API_KEY. */
    fun apiKey(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_API_KEY, null)?.trim()?.ifEmpty { null }
}
