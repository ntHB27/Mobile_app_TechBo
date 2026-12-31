package com.techbo.sportsbooking.ui.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.Availability
import com.techbo.sportsbooking.data.BookingApi
import com.techbo.sportsbooking.data.BookingDraft
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Message
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.formatVnd
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Vietnamese weekday names whatever the phone's language ("EEE" gives "Thu" on an English phone).
private val weekdays = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
private val dayMonth = DateTimeFormatter.ofPattern("dd/MM")
private fun dayLabel(d: LocalDate) = weekdays[d.dayOfWeek.value - 1] + "\n" + d.format(dayMonth)

@Composable
fun ScheduleScreen(nav: NavController, venueId: String) {
    val days = remember { List(14) { LocalDate.now().plusDays(it.toLong()) } }
    var date by remember { mutableStateOf(days.first()) }

    Screen("Chọn giờ", nav) {
        Column {
            LazyRow(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(days) { day ->
                    FilterChip(selected = day == date, onClick = { date = day }, label = { Text(dayLabel(day)) })
                }
            }
            Loadable(key = date, load = { Network.create<BookingApi>().availability(venueId, date.toString()) }) { data, _ ->
                if (data.courts.isEmpty()) Message("Sân chưa có sân con nào") else SlotPicker(nav, data, date)
            }
        }
    }
}

@Composable
private fun SlotPicker(nav: NavController, availability: Availability, date: LocalDate) {
    var courtIndex by remember(availability) { mutableIntStateOf(0) }
    var selected by remember(availability, courtIndex) { mutableStateOf<IntRange?>(null) }
    val court = availability.courts[courtIndex]
    // Slots that already started today cannot be booked.
    val now = LocalTime.now()
    val slots = court.slots.map {
        if (date == LocalDate.now() && LocalTime.parse(it.time) <= now) it.copy(status = "booked") else it
    }
    val range = selected
    val total = range?.sumOf { slots[it].price } ?: 0.0

    Column {
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            availability.courts.forEachIndexed { i, c ->
                FilterChip(selected = i == courtIndex, onClick = { courtIndex = i }, label = { Text(c.courtName) })
            }
        }
        if (slots.isEmpty()) {
            Box(Modifier.weight(1f)) { Message("Sân không mở cửa ngày này") }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(slots) { i, slot ->
                    val isSelected = range != null && i in range
                    val shape = RoundedCornerShape(8.dp)
                    Box(
                        Modifier
                            .height(44.dp)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    !slot.available -> Color.LightGray
                                    else -> Color.Transparent
                                },
                                shape,
                            )
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), shape)
                            .clickable(enabled = slot.available) { selected = tapSlot(selected, i, slots) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(slot.time, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Unspecified)
                    }
                }
            }
        }
        Surface(tonalElevation = 3.dp) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(if (range == null) "Chọn khung giờ" else "${slots[range.first].time} - ${slots[range.last].endTime}")
                    Text(formatVnd(total), color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.weight(1f))
                Button(
                    enabled = range != null,
                    onClick = {
                        val r = range ?: return@Button
                        BookingDraft.venueName = availability.venueName.orEmpty()
                        BookingDraft.courtId = court.courtId
                        BookingDraft.courtName = court.courtName
                        BookingDraft.date = date
                        BookingDraft.start = slots[r.first].time
                        BookingDraft.end = slots[r.last].endTime
                        BookingDraft.total = total
                        nav.navigate("booking/checkout")
                    },
                ) { Text("Tiếp tục") }
            }
        }
    }
}
