package com.techbo.sportsbooking.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The logged-in user, kept in SharedPreferences so it survives app restarts. */
object Session {
    private lateinit var prefs: SharedPreferences

    var token by mutableStateOf<String?>(null)
        private set
    var role by mutableStateOf<String?>(null)
        private set
    var email by mutableStateOf<String?>(null)
        private set
    var name by mutableStateOf<String?>(null)
        private set

    fun init(context: Context) {
        prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
        token = prefs.getString("token", null)
        role = prefs.getString("role", null)
        email = prefs.getString("email", null)
        name = prefs.getString("name", null)
    }

    fun save(token: String, role: String?, email: String?, name: String?) {
        prefs.edit().putString("token", token).putString("role", role)
            .putString("email", email).putString("name", name).apply()
        this.token = token
        this.role = role
        this.email = email
        this.name = name
    }

    fun updateName(name: String?) {
        prefs.edit().putString("name", name).apply()
        this.name = name
    }

    fun clear() {
        prefs.edit().clear().apply()
        token = null
        role = null
        email = null
        name = null
    }

    val isOwner get() = role?.contains("OWNER") == true
    val isAdmin get() = role?.contains("ADMIN") == true
}
