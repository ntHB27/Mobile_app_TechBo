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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.AuthApi
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.Profile
import com.techbo.sportsbooking.data.ProfileUpdate
import com.techbo.sportsbooking.data.Session
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

@Composable
fun EditProfileScreen(nav: NavController) {
    Screen("Sửa hồ sơ", nav) {
        Loadable(load = { Network.create<AuthApi>().me() }) { profile, _ -> EditProfileForm(nav, profile) }
    }
}

@Composable
private fun EditProfileForm(nav: NavController, profile: Profile) {
    var name by rememberSaveable { mutableStateOf(profile.fullName.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(profile.phone.orEmpty()) }
    var showErrors by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val nameError = Validate.required(name, "họ tên")
    val phoneError = Validate.phone(phone)

    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Email: ${profile.email.orEmpty()}")
        Field(name, { name = it }, "Họ tên", if (showErrors) nameError else null)
        Field(phone, { phone = it }, "Số điện thoại", if (showErrors) phoneError else null, KeyboardType.Phone)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                showErrors = true
                if (nameError != null || phoneError != null) return@Button
                busy = true
                scope.launch {
                    runCatching { Network.create<AuthApi>().updateMe(ProfileUpdate(name.trim(), phone.trim())) }
                        .onSuccess { Session.updateName(name.trim()); nav.popBackStack() }
                        .onFailure { error = errorMessage(it) }
                    busy = false
                }
            },
        ) { Text(if (busy) "Đang lưu..." else "Lưu") }
    }
}
