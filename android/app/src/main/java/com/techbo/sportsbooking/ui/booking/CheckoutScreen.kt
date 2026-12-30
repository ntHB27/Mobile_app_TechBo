package com.techbo.sportsbooking.ui.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.BookingApi
import com.techbo.sportsbooking.data.BookingCreate
import com.techbo.sportsbooking.data.BookingDraft
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import com.techbo.sportsbooking.ui.common.formatVnd
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

@Composable
fun CheckoutScreen(nav: NavController) {
    val d = BookingDraft
    var option by remember { mutableStateOf("DEPOSIT") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Screen("Xác nhận đặt sân", nav) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(d.venueName, style = MaterialTheme.typography.titleMedium)
                    Text("Sân: ${d.courtName}")
                    Text("Ngày: ${d.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
                    Text("Giờ: ${d.start} - ${d.end}")
                    Text("Tổng tiền: ${formatVnd(d.total)}", color = MaterialTheme.colorScheme.primary)
                }
            }
            Text("Hình thức thanh toán", style = MaterialTheme.typography.titleMedium)
            listOf(
                "DEPOSIT" to "Đặt cọc 30% (${formatVnd(d.total * 0.3)})",
                "FULL_PAYMENT" to "Thanh toán toàn bộ (${formatVnd(d.total)})",
            ).forEach { (value, label) ->
                Row(
                    Modifier.fillMaxWidth().selectable(selected = option == value, onClick = { option = value }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = option == value, onClick = null)
                    Text(label)
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    busy = true
                    error = null
                    scope.launch {
                        runCatching {
                            Network.create<BookingApi>().create(
                                BookingCreate(d.courtId, "${d.date}T${d.start}:00", "${d.date}T${d.end}:00", option),
                            )
                        }.onSuccess {
                            d.created = it
                            nav.navigate("booking/payment") { popUpTo("main") }
                        }.onFailure { error = errorMessage(it) }
                        busy = false
                    }
                },
            ) { Text(if (busy) "Đang đặt..." else "Đặt sân") }
        }
    }
}
