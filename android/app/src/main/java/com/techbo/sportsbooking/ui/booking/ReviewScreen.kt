package com.techbo.sportsbooking.ui.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.MyBookingApi
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.ReviewRequest
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

@Composable
fun ReviewScreen(nav: NavController, bookingId: String) {
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Screen("Đánh giá sân", nav) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Bạn thấy sân thế nào?", style = MaterialTheme.typography.titleMedium)
            Row {
                (1..5).forEach { star ->
                    IconButton(onClick = { rating = star }) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "$star sao",
                            tint = if (star <= rating) Color(0xFFFACC15) else Color.LightGray,
                        )
                    }
                }
            }
            Field(comment, { comment = it }, "Nhận xét (không bắt buộc)", singleLine = false)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = rating > 0 && !busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    busy = true
                    scope.launch {
                        runCatching { Network.create<MyBookingApi>().review(ReviewRequest(bookingId, rating, comment.trim())) }
                            .onSuccess { nav.popBackStack() }
                            .onFailure { error = errorMessage(it) }
                        busy = false
                    }
                },
            ) { Text(if (busy) "Đang gửi..." else if (rating == 0) "Chọn số sao" else "Gửi đánh giá") }
        }
    }
}
