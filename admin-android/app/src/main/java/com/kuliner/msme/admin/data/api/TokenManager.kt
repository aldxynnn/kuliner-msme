package com.kuliner.msme.admin.data.api

import android.content.Context
import android.content.SharedPreferences

interface TokenProvider {
    fun getToken(): String?
}

interface TokenSessionStore : TokenProvider {
    fun saveToken(token: String)
    fun saveUserEmail(email: String)
    fun getUserEmail(): String?
    fun clear()
}

class TokenManager(context: Context) : TokenSessionStore {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("kuliner_pos_prefs", Context.MODE_PRIVATE)

    override fun saveToken(token: String) {
        prefs.edit().putString("jwt_token", token).apply()
    }

    override fun getToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    override fun saveUserEmail(email: String) {
        prefs.edit().putString("user_email", email).apply()
    }

    override fun getUserEmail(): String? {
        return prefs.getString("user_email", null)
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }
}
