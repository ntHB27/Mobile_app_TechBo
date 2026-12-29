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
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.RegisterRequest
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(nav: NavController) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val errors = listOf(
        Validate.required(name, "họ tên"),
        Validate.email(email),
        Validate.phone(phone),
        Validate.password(password),
        if (confirm == password) null else "Mật khẩu nhập lại không khớp",
    )

    Screen("Đăng ký", nav) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            fun err(i: Int) = if (showErrors) errors[i] else null
            Field(name, { name = it }, "Họ tên", err(0))
            Field(email, { email = it }, "Email", err(1), KeyboardType.Email)
            Field(phone, { phone = it }, "Số điện thoại (không bắt buộc)", err(2), KeyboardType.Phone)
            Field(password, { password = it }, "Mật khẩu", err(3), KeyboardType.Password, password = true)
            Field(confirm, { confirm = it }, "Nhập lại mật khẩu", err(4), KeyboardType.Password, password = true)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showErrors = true
                    if (errors.any { it != null }) return@Button
                    busy = true
                    error = null
                    scope.launch {
                        runCatching {
                            Network.create<AuthApi>().register(
                                RegisterRequest(name.trim(), email.trim(), phone.trim().ifBlank { null }, password),
                            )
                            logIn(email, password)
                        }.onFailure { error = errorMessage(it) }
                        busy = false
                    }
                },
            ) { Text(if (busy) "Đang tạo tài khoản..." else "Đăng ký") }
        }
    }
}
