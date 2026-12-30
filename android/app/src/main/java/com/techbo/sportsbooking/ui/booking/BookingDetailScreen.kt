package com.techbo.sportsbooking.ui.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.techbo.sportsbooking.data.BookingDetail
import com.techbo.sportsbooking.data.CancelRequest
import com.techbo.sportsbooking.data.MyBookingApi
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.data.statusLabel
import com.techbo.sportsbooking.data.timeRange
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import com.techbo.sportsbooking.ui.common.formatVnd
import com.techbo.sportsbooking.ui.common.rememberResumeKey
import kotlinx.coroutines.launch

private val CANCELABLE = setOf("PENDING", "PENDING_PAYMENT", "AWAITING_CONFIRM", "CONFIRMED")

@Composable
fun BookingDetailScreen(nav: NavController, id: String) {
    var version by remember { mutableIntStateOf(0) }
    Screen("Chi tiết đặt sân", nav) {
        Loadable(key = Triple(id, version, rememberResumeKey()), load = { Network.create<MyBookingApi>().detail(id) }) { b, _ ->
            BookingDetailContent(nav, b) { version++ }
        }
    }
}

@Composable
private fun BookingDetailContent(nav: NavController, b: BookingDetail, changed: () -> Unit) {
    var cancelling by remember { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AsyncImage(b.venueImageUrl, b.venue, Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Crop)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(b.venue.orEmpty(), style = MaterialTheme.typography.headlineSmall)
            Text("Sân: ${b.court.orEmpty()}")
            Text("Thời gian: ${timeRange(b.startTime, b.endTime)}")
            Text("Tổng tiền: ${formatVnd(b.totalPrice)}")
            b.depositAmount?.let { Text("Đã cọc: ${formatVnd(it)}") }
            b.refundAmount?.takeIf { it > 0 }?.let { Text("Hoàn lại: ${formatVnd(it)}") }
            Text(statusLabel(b.status), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            if (b.status == "COMPLETED") {
                Button(onClick = { nav.navigate("booking/review/${b.id}") }, modifier = Modifier.fillMaxWidth()) { Text("Đánh giá sân") }
            }
            if (b.status in CANCELABLE) {
                Text(
                    "Chính sách hủy: trước 6 tiếng hoàn 100% tiền cọc, từ 2 đến 6 tiếng hoàn 50%, dưới 2 tiếng không hoàn.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedButton(onClick = { cancelling = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Hủy đặt sân", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (cancelling) CancelDialog(b.id, onDismiss = { cancelling = false }) { cancelling = false; changed() }
}

@Composable
private fun CancelDialog(id: String, onDismiss: () -> Unit, onDone: () -> Unit) {
    var reason by remember { mutableStateOf("") }
    var bank by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val reasonError = Validate.required(reason, "lý do")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hủy đặt sân") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Field(reason, { reason = it }, "Lý do hủy", if (showErrors) reasonError else null)
                Text("Tài khoản nhận tiền hoàn (nếu có)", style = MaterialTheme.typography.bodySmall)
                Field(bank, { bank = it }, "Ngân hàng")
                Field(account, { account = it }, "Số tài khoản")
                Field(holder, { holder = it }, "Chủ tài khoản")
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                showErrors = true
                if (reasonError != null) return@TextButton
                busy = true
                scope.launch {
                    runCatching {
                        Network.create<MyBookingApi>().cancel(
                            id,
                            CancelRequest(reason.trim(), bank.ifBlank { null }, account.ifBlank { null }, holder.ifBlank { null }),
                        )
                    }.onSuccess { onDone() }.onFailure { error = errorMessage(it) }
                    busy = false
                }
            }) { Text(if (busy) "Đang hủy..." else "Xác nhận hủy") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}
