package com.techbo.sportsbooking.ui.profile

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.AuthApi
import com.techbo.sportsbooking.data.ChangePasswordRequest
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.Session
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

@Composable
fun ChangePasswordScreen(nav: NavController) {
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    val scope = rememberCoroutineScope()
    val errors = listOf(
        Validate.required(current, "mật khẩu hiện tại"),
        Validate.password(new) ?: if (new == current) "Mật khẩu mới phải khác mật khẩu cũ" else null,
        if (confirm == new) null else "Mật khẩu nhập lại không khớp",
    )

    Screen("Đổi mật khẩu", nav) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            fun err(i: Int) = if (showErrors) errors[i] else null
            Field(current, { current = it }, "Mật khẩu hiện tại", err(0), KeyboardType.Password, password = true)
            Field(new, { new = it }, "Mật khẩu mới", err(1), KeyboardType.Password, password = true)
            Field(confirm, { confirm = it }, "Nhập lại mật khẩu mới", err(2), KeyboardType.Password, password = true)
            result?.let { (ok, text) ->
                Text(text, color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            }
            Button(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showErrors = true
                    if (errors.any { it != null }) return@Button
                    busy = true
                    scope.launch {
                        result = runCatching {
                            Network.create<AuthApi>().changePassword(ChangePasswordRequest(Session.email.orEmpty(), current, new))
                        }.fold({ true to "Đổi mật khẩu thành công" }, { false to errorMessage(it) })
                        busy = false
                    }
                },
            ) { Text(if (busy) "Đang đổi..." else "Đổi mật khẩu") }
        }
    }
}
