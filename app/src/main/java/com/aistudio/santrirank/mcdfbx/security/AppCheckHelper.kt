package com.aistudio.santrirank.mcdfbx.security

import android.content.Context
import android.content.SharedPreferences
import com.aistudio.santrirank.mcdfbx.model.AppUser
import com.google.gson.Gson

object AdminSessionPrefs {
    private const val PREFS_NAME = "santri_admin_session"
    private const val KEY_SESSION = "admin_session"
    private const val KEY_REMEMBER = "remember_admin"

    data class AuthSession(
        val username: String,
        val role: String, // ADMIN, OPERADOR
        val timestamp: Long = System.currentTimeMillis()
    )

    enum class UserRole { ADMIN, OPERADOR }

    fun saveSession(context: Context, session: AuthSession, remember: Boolean = false) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SESSION, Gson().toJson(session))
            .putBoolean(KEY_REMEMBER, remember)
            .apply()
    }

    fun loadSession(context: Context): AuthSession? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SESSION, null)
        return if (json != null) {
            Gson().fromJson(json, AuthSession::class.java)
        } else null
    }

    fun clearSession(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_SESSION).apply()
    }

    fun isRemembered(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_REMEMBER, false)
    }

    fun getSavedUsername(context: Context): String? {
        val session = loadSession(context)
        return session?.username
    }
}

object AppCheckHelper {
    // Placeholder for Firebase App Check integration
    // In production, initialize Firebase App Check here
    fun initialize(context: Context) {
        // FirebaseAppCheck.getInstance()
        //     .installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
    }
}