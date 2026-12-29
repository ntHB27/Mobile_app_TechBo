package com.techbo.sportsbooking.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

/** Turns any error into a short message the user can read. */
fun errorMessage(e: Throwable): String = when (e) {
    is IOException -> "Không có kết nối mạng. Kiểm tra Wi-Fi/4G rồi thử lại."
    is HttpException -> serverMessage(e) ?: "Lỗi máy chủ (${e.code()})"
    else -> e.message ?: "Đã có lỗi xảy ra"
}

// The backend answers errors either as plain text or as {"message": "..."}.
private fun serverMessage(e: HttpException): String? {
    val body = e.response()?.errorBody()?.string()?.takeIf { it.isNotBlank() } ?: return null
    return runCatching { JSONObject(body).optString("message").ifBlank { null } }.getOrNull()
        ?: body.takeIf { !it.trimStart().startsWith("{") && it.length < 200 }
}

fun formatVnd(amount: Number?): String =
    NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(amount ?: 0) + " đ"

@Composable
fun Loading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun Message(text: String, action: String? = null, onAction: () -> Unit = {}) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (action != null) Button(onClick = onAction) { Text(action) }
    }
}

/**
 * Loads data once (and again when [key] changes or the user taps "Thử lại"),
 * showing a spinner, an error with retry, or an empty message for empty lists.
 */
@Composable
fun <T> Loadable(
    key: Any? = Unit,
    emptyText: String = "Chưa có dữ liệu",
    load: suspend () -> T,
    content: @Composable (data: T, reload: () -> Unit) -> Unit,
) {
    var attempt by remember { mutableIntStateOf(0) }
    var result by remember(key) { mutableStateOf<Result<T>?>(null) }
    LaunchedEffect(key, attempt) {
        result = null
        result = runCatching { load() }
    }
    val reload: () -> Unit = { attempt++ }
    val r = result
    when {
        r == null -> Loading()
        r.isFailure -> Message(errorMessage(r.exceptionOrNull()!!), "Thử lại", reload)
        (r.getOrNull() as? Collection<*>)?.isEmpty() == true -> Message(emptyText, "Tải lại", reload)
        else -> content(r.getOrThrow(), reload)
    }
}
