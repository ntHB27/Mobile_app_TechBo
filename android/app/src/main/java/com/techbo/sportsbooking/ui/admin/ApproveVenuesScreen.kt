package com.techbo.sportsbooking.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.techbo.sportsbooking.data.AdminApi
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

@Composable
fun ApproveVenuesScreen(nav: NavController) {
    var version by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val api = remember { Network.create<AdminApi>() }
    fun act(call: suspend () -> Unit) = scope.launch {
        runCatching { call() }.onSuccess { error = null; version++ }.onFailure { error = errorMessage(it) }
    }

    Screen("Duyệt sân", nav) {
        Column {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            Loadable(key = version, emptyText = "Không có sân nào chờ duyệt", load = { api.pendingVenues() }) { venues, _ ->
                LazyColumn {
                    items(venues, key = { it.id }) { v ->
                        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                            AsyncImage(v.imageUrl, v.name, Modifier.fillMaxWidth().height(120.dp), contentScale = ContentScale.Crop)
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(v.name, style = MaterialTheme.typography.titleMedium)
                                Text(listOfNotNull(v.address, v.district, v.city).joinToString(", "))
                                Text("Chủ sân: ${v.owner?.fullName.orEmpty()} (${v.owner?.email.orEmpty()})")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { act { api.approve(v.id) } }) { Text("Duyệt") }
                                    OutlinedButton(onClick = { act { api.reject(v.id) } }) { Text("Từ chối") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
