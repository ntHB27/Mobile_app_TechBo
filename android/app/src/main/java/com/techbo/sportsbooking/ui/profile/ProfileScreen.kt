package com.techbo.sportsbooking.ui.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.Session
import com.techbo.sportsbooking.ui.common.Screen

private fun roleLabel(role: String?) = when {
    role == null -> ""
    role.contains("ADMIN") -> "Quản trị viên"
    role.contains("OWNER") -> "Chủ sân"
    else -> "Người dùng"
}

@Composable
fun ProfileScreen(nav: NavController) {
    var confirmLogout by remember { mutableStateOf(false) }
    val links = buildList {
        add("Sửa hồ sơ" to "profile/edit")
        add("Đổi mật khẩu" to "profile/password")
        // Owner links (feat/android-owner)
        if (Session.isOwner) add("Sân của tôi" to "owner/venues")
        if (Session.isOwner) add("Đơn đặt sân của khách" to "owner/bookings")

        // Admin links (feat/admin)
        if (Session.isAdmin) add("Duyệt sân (admin)" to "admin/venues")
        if (Session.isAdmin) add("Quản lý người dùng (admin)" to "admin/users")
    }

    Screen("Tài khoản") {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(16.dp)) {
                Text(Session.name ?: "Bạn", style = MaterialTheme.typography.headlineSmall)
                Text(Session.email.orEmpty())
                Text(roleLabel(Session.role), color = MaterialTheme.colorScheme.primary)
            }
            HorizontalDivider()
            links.forEach { (label, route) ->
                ListItem(headlineContent = { Text(label) }, modifier = Modifier.clickable { nav.navigate(route) })
            }
            ListItem(
                headlineContent = { Text("Đăng xuất", color = MaterialTheme.colorScheme.error) },
                modifier = Modifier.clickable { confirmLogout = true },
            )
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Đăng xuất?") },
            confirmButton = { TextButton(onClick = { Session.clear() }) { Text("Đăng xuất") } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Hủy") } },
        )
    }
}
