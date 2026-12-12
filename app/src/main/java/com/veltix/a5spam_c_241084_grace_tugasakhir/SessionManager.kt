package com.veltix.a5spam_c_241084_grace_tugasakhir

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("kedai_session", Context.MODE_PRIVATE)

    fun saveSession(userId: Int, fullName: String, username: String) {
        prefs.edit()
            .putInt("user_id", userId)
            .putString("full_name", fullName)
            .putString("username", username)
            .apply()
    }

    fun saveLoginSession(userId: Int, fullName: String, username: String) {
        saveSession(userId, fullName, username)
    }

    fun getUserId(): Int = prefs.getInt("user_id", -1)

    fun getFullName(): String = prefs.getString("full_name", "") ?: ""

    fun getUsername(): String = prefs.getString("username", "") ?: ""

    fun isLoggedIn(): Boolean = getUserId() != -1

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun logout() {
        clearSession()
    }
}