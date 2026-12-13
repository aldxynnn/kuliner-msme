package com.kuliner.msme.admin.data.api

import android.content.Context
import android.content.SharedPreferences

interface TokenProvider {
    fun getToken(): String?
}

class TokenManager(context: Context) : TokenProvider {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("kuliner_pos_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("jwt_token", token).apply()
    }

    override fun getToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    fun saveUserEmail(email: String) {
        prefs.edit().putString("user_email", email).apply()
    }

    fun getUserEmail(): String? {
        return prefs.getString("user_email", null)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
