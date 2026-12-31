package com.techbo.sportsbooking.ui.owner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.BookingItem
import com.techbo.sportsbooking.data.MyBookingApi
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.timeRange
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import com.techbo.sportsbooking.ui.common.formatVnd
import kotlinx.coroutines.launch

/** Bookings waiting for the owner: payments to confirm, and refunds to send after a cancel. */
@Composable
fun OwnerBookingsScreen(nav: NavController) {
    var tab by remember { mutableIntStateOf(0) }
    var version by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val api = remember { Network.create<MyBookingApi>() }
    fun act(call: suspend () -> Unit) = scope.launch {
        runCatching { call() }.onSuccess { error = null; version++ }.onFailure { error = errorMessage(it) }
    }

    Screen("Đơn đặt sân", nav) {
        Column {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Chờ xác nhận") })
                FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Chờ hoàn tiền") })
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
            Loadable(
                key = tab to version,
                emptyText = if (tab == 0) "Không có đơn nào chờ xác nhận" else "Không có đơn nào chờ hoàn tiền",
                load = { if (tab == 0) api.ownerPending() else api.ownerByStatus(listOf("REFUND_PENDING")) },
            ) { bookings, _ ->
                LazyColumn {
                    items(bookings, key = { it.id }) { b ->
                        OwnerBookingCard(b) {
                            if (tab == 0) {
                                Button(onClick = { act { api.confirm(b.id) } }) { Text("Đã nhận tiền") }
                                OutlinedButton(onClick = { act { api.decline(b.id) } }) { Text("Từ chối") }
                            } else {
                                Button(onClick = { act { api.refundDone(b.id) } }) { Text("Đã hoàn tiền") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerBookingCard(b: BookingItem, actions: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${b.venue.orEmpty()} · ${b.court.orEmpty()}", style = MaterialTheme.typography.titleMedium)
            Text("Khách: ${b.userName.orEmpty()}")
            Text(timeRange(b.startTime, b.endTime))
            Text("Tổng ${formatVnd(b.totalPrice)} · cọc ${formatVnd(b.depositAmount)}")
            if (b.status == "REFUND_PENDING") {
                Text("Hoàn ${formatVnd(b.refundAmount)} về ${b.refundBankName.orEmpty()} ${b.refundAccountNumber.orEmpty()} (${b.refundAccountName.orEmpty()})")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { actions() }
        }
    }
}
