package com.techbo.sportsbooking.ui.booking

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.MyBookingApi
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.statusLabel
import com.techbo.sportsbooking.data.timeRange
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.formatVnd
import com.techbo.sportsbooking.ui.common.rememberResumeKey

private val FILTERS = listOf(
    "Tất cả" to emptySet(),
    "Sắp tới" to setOf("PENDING", "PENDING_PAYMENT", "AWAITING_CONFIRM", "CONFIRMED"),
    "Đã chơi" to setOf("COMPLETED", "REVIEWED"),
    "Đã hủy" to setOf("CANCELED", "REJECTED", "REFUND_PENDING", "FAILED"),
)

@Composable
fun MyBookingsScreen(nav: NavController) {
    var filter by rememberSaveable { mutableIntStateOf(0) }
    Screen("Lịch đặt của tôi") {
        Column {
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FILTERS.forEachIndexed { i, (label, _) ->
                    FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(label) })
                }
            }
            Loadable(
                key = rememberResumeKey() to filter,
                emptyText = "Chưa có lịch đặt nào",
                load = {
                    val wanted = FILTERS[filter].second
                    Network.create<MyBookingApi>().mine()
                        .filter { wanted.isEmpty() || it.status in wanted }
                        .sortedByDescending { it.startTime }
                },
            ) { bookings, _ ->
                LazyColumn {
                    items(bookings, key = { it.id }) { b ->
                        ListItem(
                            headlineContent = { Text("${b.venue.orEmpty()} · ${b.court.orEmpty()}") },
                            supportingContent = {
                                Column {
                                    Text(timeRange(b.startTime, b.endTime))
                                    Text(statusLabel(b.status), color = MaterialTheme.colorScheme.primary)
                                }
                            },
                            trailingContent = { Text(formatVnd(b.totalPrice)) },
                            modifier = Modifier.clickable { nav.navigate("booking/detail/${b.id}") },
                        )
                    }
                }
            }
        }
    }
}
