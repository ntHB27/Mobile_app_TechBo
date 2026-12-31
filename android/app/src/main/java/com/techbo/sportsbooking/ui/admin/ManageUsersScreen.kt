package com.techbo.sportsbooking.ui.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.AdminApi
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

@Composable
fun ManageUsersScreen(nav: NavController) {
    var version by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val api = remember { Network.create<AdminApi>() }
    fun act(call: suspend () -> Unit) = scope.launch {
        runCatching { call() }.onSuccess { error = null; version++ }.onFailure { error = errorMessage(it) }
    }

    Screen("Quản lý người dùng", nav) {
        Column {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            Loadable(key = version, emptyText = "Chưa có người dùng", load = { api.users() }) { users, _ ->
                LazyColumn {
                    items(users, key = { it.uid }) { u ->
                        ListItem(
                            headlineContent = { Text(u.fullName ?: u.email.orEmpty()) },
                            supportingContent = { Text("${u.email.orEmpty()} · ${u.role.orEmpty()}") },
                            trailingContent = {
                                when (u.role) {
                                    "USER" -> TextButton(onClick = { act { api.upgrade(u.uid) } }) { Text("Lên chủ sân") }
                                    "OWNER" -> TextButton(onClick = { act { api.degrade(u.uid) } }) { Text("Hạ xuống user") }
                                    else -> {}
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
