package com.techbo.sportsbooking.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.techbo.sportsbooking.data.EmailRequest
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(nav: NavController) {
    var email by rememberSaveable { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    val scope = rememberCoroutineScope()
    val emailError = Validate.email(email)

    Screen("Quên mật khẩu", nav) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Nhập email đã đăng ký, chúng tôi sẽ gửi link đặt lại mật khẩu.")
            Field(email, { email = it }, "Email", if (showErrors) emailError else null, KeyboardType.Email)
            result?.let { (ok, text) ->
                Text(text, color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            }
            Button(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showErrors = true
                    if (emailError != null) return@Button
                    busy = true
                    scope.launch {
                        result = runCatching { Network.create<AuthApi>().forgotPassword(EmailRequest(email.trim())) }
                            .fold({ true to "Đã gửi email, hãy kiểm tra hộp thư." }, { false to errorMessage(it) })
                        busy = false
                    }
                },
            ) { Text(if (busy) "Đang gửi..." else "Gửi email") }
        }
    }
}
