package com.nour.polyhomeproject.data.storage

import android.content.Context

class TokenStorage(context: Context) {
    private val preferences = context.getSharedPreferences("polyhome_session", Context.MODE_PRIVATE)

    fun save(token: String) {
        preferences.edit().putString("auth_token", token).apply()
    }

    fun get(): String? = preferences.getString("auth_token", null)

    fun clear() {
        preferences.edit().remove("auth_token").apply()
    }
}
