package com.techbo.sportsbooking.ui.owner

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.techbo.sportsbooking.data.BANKS
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.OwnerApi
import com.techbo.sportsbooking.data.OwnerVenue
import com.techbo.sportsbooking.data.Validate
import com.techbo.sportsbooking.data.VenueForm
import com.techbo.sportsbooking.data.uploadImage
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.errorMessage
import kotlinx.coroutines.launch

private val TIME = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

/** [id] is "new" to create a venue, otherwise the venue to edit. */
@Composable
fun VenueFormScreen(nav: NavController, id: String) {
    val isNew = id == "new"
    Screen(if (isNew) "Thêm sân" else "Sửa sân", nav) {
        if (isNew) {
            VenueForm(nav, null)
        } else {
            Loadable(key = id, load = { Network.create<OwnerApi>().myVenues().first { it.id == id } }) { venue, _ ->
                VenueForm(nav, venue)
            }
        }
    }
}

@Composable
private fun VenueForm(nav: NavController, venue: OwnerVenue?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(venue?.name.orEmpty()) }
    var address by rememberSaveable { mutableStateOf(venue?.address.orEmpty()) }
    var district by rememberSaveable { mutableStateOf(venue?.district.orEmpty()) }
    var city by rememberSaveable { mutableStateOf(venue?.city ?: "TP. Hồ Chí Minh") }
    var phone by rememberSaveable { mutableStateOf(venue?.phone.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(venue?.description.orEmpty()) }
    var open by rememberSaveable { mutableStateOf(venue?.openTime?.take(5) ?: "06:00") }
    var close by rememberSaveable { mutableStateOf(venue?.closeTime?.take(5) ?: "22:00") }
    var bankBin by rememberSaveable { mutableStateOf(venue?.bankBin.orEmpty()) }
    var account by rememberSaveable { mutableStateOf(venue?.bankAccountNumber.orEmpty()) }
    var holder by rememberSaveable { mutableStateOf(venue?.bankAccountName.orEmpty()) }
    var imageUrl by rememberSaveable { mutableStateOf(venue?.imageUrl) }
    var uploading by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var showErrors by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        uploading = true
        scope.launch {
            runCatching { uploadImage(context, uri) }
                .onSuccess { imageUrl = it }
                .onFailure { error = "Tải ảnh thất bại: " + errorMessage(it) }
            uploading = false
        }
    }

    val errors = mapOf(
        "name" to Validate.required(name, "tên sân"),
        "address" to Validate.required(address, "địa chỉ"),
        "district" to Validate.required(district, "quận/huyện"),
        "city" to Validate.required(city, "thành phố"),
        "phone" to Validate.phone(phone),
        "open" to if (TIME.matches(open)) null else "Giờ dạng HH:mm",
        "close" to if (!TIME.matches(close)) "Giờ dạng HH:mm" else if (close <= open) "Giờ đóng phải sau giờ mở" else null,
        "holder" to Validate.required(holder, "tên chủ tài khoản"),
    )
    fun err(key: String) = if (showErrors) errors[key] else null

    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AsyncImage(imageUrl, "Ảnh sân", Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Crop)
        OutlinedButton(enabled = !uploading, onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text(if (uploading) "Đang tải ảnh..." else "Chọn ảnh") }
        Field(name, { name = it }, "Tên sân", err("name"))
        Field(address, { address = it }, "Địa chỉ", err("address"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) { Field(district, { district = it }, "Quận/huyện", err("district")) }
            Column(Modifier.weight(1f)) { Field(city, { city = it }, "Thành phố", err("city")) }
        }
        Field(phone, { phone = it }, "Số điện thoại", err("phone"), KeyboardType.Phone)
        Field(description, { description = it }, "Mô tả", singleLine = false)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) { Field(open, { open = it }, "Giờ mở (HH:mm)", err("open")) }
            Column(Modifier.weight(1f)) { Field(close, { close = it }, "Giờ đóng (HH:mm)", err("close")) }
        }
        Text("Tài khoản nhận tiền (VietQR)", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BANKS.forEach { (bin, bank) ->
                FilterChip(selected = bankBin == bin, onClick = { bankBin = bin }, label = { Text(bank) })
            }
        }
        Field(account, { account = it }, "Số tài khoản", keyboard = KeyboardType.Number)
        Field(holder, { holder = it }, "Tên chủ tài khoản", err("holder"))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !busy && !uploading,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                showErrors = true
                if (errors.values.any { it != null }) return@Button
                busy = true
                error = null
                val form = VenueForm(
                    name.trim(), address.trim(), district.trim().ifBlank { null }, city.trim().ifBlank { null },
                    phone.trim().ifBlank { null }, description.trim().ifBlank { null }, imageUrl,
                    bankBin.ifBlank { null }, BANKS[bankBin], account.trim().ifBlank { null }, holder.trim(), open, close,
                )
                scope.launch {
                    runCatching {
                        val api = Network.create<OwnerApi>()
                        if (venue == null) api.createVenue(form) else api.updateVenue(venue.id, form)
                    }.onSuccess { nav.popBackStack() }.onFailure { error = errorMessage(it) }
                    busy = false
                }
            },
        ) { Text(if (busy) "Đang lưu..." else if (venue == null) "Tạo sân (chờ admin duyệt)" else "Lưu") }
        if (venue != null) {
            TextButton(onClick = { confirmDelete = true }) { Text("Xóa sân", color = MaterialTheme.colorScheme.error) }
        }
    }

    if (confirmDelete && venue != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Xóa sân ${venue.name}?") },
            text = { Text("Không thể hoàn tác.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        runCatching { Network.create<OwnerApi>().deleteVenue(venue.id) }
                            .onSuccess { nav.popBackStack() }.onFailure { error = errorMessage(it) }
                    }
                }) { Text("Xóa") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Hủy") } },
        )
    }
}
