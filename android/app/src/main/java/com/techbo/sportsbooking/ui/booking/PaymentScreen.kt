package com.techbo.sportsbooking.ui.booking

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import coil3.compose.AsyncImage
import com.techbo.sportsbooking.data.BookingApi
import com.techbo.sportsbooking.data.BookingCreated
import com.techbo.sportsbooking.data.BookingDraft
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.ui.common.Message
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import com.techbo.sportsbooking.ui.common.formatVnd
import kotlinx.coroutines.launch

/** VietQR draws a bank-transfer QR code with the amount and message already filled in. */
fun vietQrUrl(b: BookingCreated, content: String) =
    "https://img.vietqr.io/image/${b.bankBin}-${b.bankAccountNumber}-compact2.png" +
        "?amount=${b.amountToPay.toLong()}&addInfo=${Uri.encode(content)}&accountName=${Uri.encode(b.bankAccountName.orEmpty())}"

@Composable
fun PaymentScreen(nav: NavController) {
    val booking = BookingDraft.created
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Screen("Thanh toán", nav) {
        if (booking == null) {
            Message("Không tìm thấy đơn đặt sân")
            return@Screen
        }
        val content = "DAT SAN " + booking.id.take(8).uppercase()
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Số tiền cần chuyển: ${formatVnd(booking.amountToPay)}", style = MaterialTheme.typography.titleMedium)
            if (booking.bankBin.isNullOrBlank() || booking.bankAccountNumber.isNullOrBlank()) {
                Text("Sân chưa cài tài khoản ngân hàng. Hãy liên hệ chủ sân để thanh toán.")
            } else {
                AsyncImage(model = vietQrUrl(booking, content), contentDescription = "Mã QR chuyển khoản", modifier = Modifier.size(280.dp))
                Text("Chủ tài khoản: ${booking.bankAccountName.orEmpty()}")
                Text("Số tài khoản: ${booking.bankAccountNumber}")
                Text("Nội dung: $content")
            }
            Text("Đơn sẽ tự hủy nếu không thanh toán trong 10 phút.", color = MaterialTheme.colorScheme.tertiary)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    busy = true
                    scope.launch {
                        runCatching { Network.create<BookingApi>().markPaid(booking.id) }
                            .onSuccess { nav.navigate("booking/success") { popUpTo("main") } }
                            .onFailure { error = errorMessage(it) }
                        busy = false
                    }
                },
            ) { Text(if (busy) "Đang gửi..." else "Tôi đã chuyển khoản") }
        }
    }
}

@Composable
fun SuccessScreen(nav: NavController) {
    Screen("Đặt sân thành công") {
        Message("Đã gửi xác nhận thanh toán. Chủ sân sẽ kiểm tra và xác nhận đơn của bạn.", "Về trang chủ") {
            nav.popBackStack("main", inclusive = false)
        }
    }
}
