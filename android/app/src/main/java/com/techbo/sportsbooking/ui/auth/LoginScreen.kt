package com.techbo.sportsbooking.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.AuthApi
import com.techbo.sportsbooking.data.LoginRequest
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.Session
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

private val api by lazy { Network.create<AuthApi>() }

/** Logs in and stores the token; used by the login and register screens. */
suspend fun logIn(email: String, password: String) {
    val res = api.login(LoginRequest(email.trim(), password))
    Session.save(res.accessToken, res.user?.role, res.user?.email ?: email.trim(), res.user?.fullName)
}

@Composable
fun LoginScreen(nav: NavController) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val emailError = Validate.email(email)
    val passwordError = Validate.required(password, "mật khẩu")

    Screen("Đăng nhập") {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("SportsBooking", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("Đặt sân thể thao nhanh chóng")
            Field(email, { email = it }, "Email", if (showErrors) emailError else null, KeyboardType.Email)
            Field(password, { password = it }, "Mật khẩu", if (showErrors) passwordError else null, KeyboardType.Password, password = true)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showErrors = true
                    if (emailError != null || passwordError != null) return@Button
                    busy = true
                    error = null
                    scope.launch {
                        runCatching { logIn(email, password) }.onFailure { error = errorMessage(it) }
                        busy = false
                    }
                },
            ) { Text(if (busy) "Đang đăng nhập..." else "Đăng nhập") }
            TextButton(onClick = { nav.navigate("register") }) { Text("Chưa có tài khoản? Đăng ký") }
            TextButton(onClick = { nav.navigate("forgot") }) { Text("Quên mật khẩu?") }
        }
    }
}
