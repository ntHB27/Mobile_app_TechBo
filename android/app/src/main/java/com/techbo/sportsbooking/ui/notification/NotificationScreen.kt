package com.techbo.sportsbooking.ui.notification

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.NotificationApi
import com.techbo.sportsbooking.data.Unread
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.rememberResumeKey
import kotlinx.coroutines.launch

@Composable
fun NotificationScreen(nav: NavController) {
    var version by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val api = remember { Network.create<NotificationApi>() }

    Screen("Thông báo") {
        Column {
            PermissionBanner()
            Loadable(
                key = rememberResumeKey() to version,
                emptyText = "Chưa có thông báo nào",
                load = { api.mine().sortedByDescending { it.createdAt }.also { list -> Unread.count = list.count { !it.read } } },
            ) { items, _ ->
                LazyColumn {
                    items(items, key = { it.id }) { n ->
                        ListItem(
                            headlineContent = { Text(n.title.orEmpty()) },
                            supportingContent = { Text(listOfNotNull(n.body, n.createdAt?.take(16)?.replace('T', ' ')).joinToString("\n")) },
                            colors = ListItemDefaults.colors(
                                containerColor = if (n.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer,
                            ),
                            modifier = Modifier.clickable(enabled = !n.read) {
                                scope.launch { runCatching { api.markRead(n.id) }.onSuccess { version++ } }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionBanner() {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(canPostNotifications(context)) }
    var denied by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        denied = !it
    }
    if (granted) return
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(12.dp)) {
            if (denied) {
                Text("Bạn đã tắt thông báo hệ thống. Bạn vẫn xem được thông báo trong tab này.")
            } else {
                Text("Bật thông báo để biết ngay khi chủ sân xác nhận đơn.")
                TextButton(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Bật thông báo") }
            }
        }
    }
}
