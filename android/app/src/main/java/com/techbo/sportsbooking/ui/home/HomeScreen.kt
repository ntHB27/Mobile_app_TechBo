package com.techbo.sportsbooking.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.SPORTS
import com.techbo.sportsbooking.data.VenueApi
import com.techbo.sportsbooking.ui.common.Field
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.venue.VenueCard
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(nav: NavController) {
    var text by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var sport by rememberSaveable { mutableStateOf<String?>(null) }

    // Wait until the user stops typing before searching.
    LaunchedEffect(text) {
        delay(500)
        query = text.trim()
    }

    Screen("Tìm sân") {
        Column {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Field(text, { text = it }, "Tên sân hoặc địa chỉ")
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(selected = sport == null, onClick = { sport = null }, label = { Text("Tất cả") })
                SPORTS.forEach { (code, label) ->
                    FilterChip(selected = sport == code, onClick = { sport = code }, label = { Text(label) })
                }
            }
            Loadable(
                key = query to sport,
                emptyText = "Không tìm thấy sân phù hợp",
                load = { Network.create<VenueApi>().list(q = query.ifBlank { null }, sport = sport) },
            ) { venues, _ ->
                LazyColumn {
                    items(venues, key = { it.id }) { venue ->
                        VenueCard(venue) { nav.navigate("venue/${venue.id}") }
                    }
                }
            }
        }
    }
}
