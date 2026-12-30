package com.techbo.sportsbooking.ui.owner

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.Court
import com.techbo.sportsbooking.data.CourtForm
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.OwnerApi
import com.techbo.sportsbooking.data.SPORTS
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.data.sportLabel
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import com.techbo.sportsbooking.ui.common.formatVnd
import kotlinx.coroutines.launch

@Composable
fun CourtsScreen(nav: NavController, venueId: String) {
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Court?>(null) }
    var version by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Screen("Sân con", nav, actions = {
        IconButton(onClick = { adding = true }) { Icon(Icons.Filled.Add, "Thêm sân con") }
    }) {
        Column {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Loadable(
                key = version,
                emptyText = "Chưa có sân con. Bấm + để thêm.",
                load = { Network.create<OwnerApi>().courts(venueId) },
            ) { courts, _ ->
                LazyColumn {
                    items(courts, key = { it.id }) { court ->
                        ListItem(
                            headlineContent = { Text(court.name) },
                            supportingContent = { Text("${sportLabel(court.sport)} · ${formatVnd(court.pricePerHour)}/giờ") },
                            trailingContent = {
                                TextButton(onClick = { deleting = court }) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
                            },
                        )
                    }
                }
            }
        }
    }

    if (adding) {
        AddCourtDialog(onDismiss = { adding = false }) { form ->
            Network.create<OwnerApi>().createCourt(venueId, form)
            adding = false
            version++
        }
    }
    deleting?.let { court ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Xóa ${court.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    scope.launch {
                        runCatching { Network.create<OwnerApi>().deleteCourt(venueId, court.id) }
                            .onSuccess { error = null; version++ }.onFailure { error = errorMessage(it) }
                    }
                }) { Text("Xóa") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Hủy") } },
        )
    }
}

@Composable
private fun AddCourtDialog(onDismiss: () -> Unit, save: suspend (CourtForm) -> Unit) {
    var name by remember { mutableStateOf("") }
    var sport by remember { mutableStateOf(SPORTS.keys.first()) }
    var price by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val nameError = Validate.required(name, "tên sân con")
    val priceValue = price.toDoubleOrNull()
    val priceError = if (priceValue == null || priceValue < 1000) "Giá/giờ phải là số, ít nhất 1.000" else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm sân con") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Field(name, { name = it }, "Tên (VD: Sân 1)", if (showErrors) nameError else null)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SPORTS.forEach { (code, label) ->
                        FilterChip(selected = sport == code, onClick = { sport = code }, label = { Text(label) })
                    }
                }
                Field(price, { price = it }, "Giá mỗi giờ (đ)", if (showErrors) priceError else null, KeyboardType.Number)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                showErrors = true
                if (nameError != null || priceError != null) return@TextButton
                busy = true
                scope.launch {
                    runCatching { save(CourtForm(name.trim(), sport, priceValue!!)) }.onFailure { error = errorMessage(it) }
                    busy = false
                }
            }) { Text(if (busy) "Đang lưu..." else "Lưu") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
    )
}
