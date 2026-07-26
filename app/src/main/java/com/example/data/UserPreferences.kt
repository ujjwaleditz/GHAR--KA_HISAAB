package com.example.data

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session_prefs", Context.MODE_PRIVATE)

    var activeUserId: Long
        get() = prefs.getLong(KEY_ACTIVE_USER_ID, -1L)
        set(value) = prefs.edit().putLong(KEY_ACTIVE_USER_ID, value).apply()

    fun clearSession() {
        prefs.edit().remove(KEY_ACTIVE_USER_ID).apply()
    }

    companion object {
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
    }
}
