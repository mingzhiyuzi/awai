package com.mingzhiyuzi.awai.data.session

import android.content.Context
import androidx.core.content.edit

class SessionStorage(
    context: Context
) {

    companion object {
        private const val PREFERENCES_NAME =
            "awai_session"

        private const val KEY_ACCESS_TOKEN =
            "access_token"
    }

    // 这里使用 applicationContext，避免 SessionStorage意外长期持有 Activity。
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun saveAccessToken(accessToken: String) {
        preferences.edit { putString(KEY_ACCESS_TOKEN, accessToken) }
    }

    fun getAccessToken(): String? {
        return preferences.getString(KEY_ACCESS_TOKEN, null)
    }

    fun hasAccessToken(): Boolean {
        return !getAccessToken().isNullOrBlank()
    }

    fun clearSession() {
        preferences.edit { remove(KEY_ACCESS_TOKEN) }
    }

}
