package com.techbo.sportsbooking.ui.owner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.OwnerApi
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.rememberResumeKey

@Composable
fun MyVenuesScreen(nav: NavController) {
    Screen("Sân của tôi", nav, actions = {
        IconButton(onClick = { nav.navigate("owner/venue/new") }) { Icon(Icons.Filled.Add, "Thêm sân") }
    }) {
        Loadable(
            key = rememberResumeKey(),
            emptyText = "Bạn chưa có sân nào. Bấm + để thêm sân.",
            load = { Network.create<OwnerApi>().myVenues() },
        ) { venues, _ ->
            LazyColumn {
                items(venues, key = { it.id }) { venue ->
                    ListItem(
                        leadingContent = {
                            AsyncImage(venue.imageUrl, venue.name, Modifier.size(56.dp), contentScale = ContentScale.Crop)
                        },
                        headlineContent = { Text(venue.name) },
                        supportingContent = {
                            Text(
                                if (venue.isActive == true) "Đang hoạt động" else "Chờ admin duyệt",
                                color = if (venue.isActive == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                            )
                        },
                        trailingContent = {
                            Row {
                                TextButton(onClick = { nav.navigate("owner/courts/${venue.id}") }) { Text("Sân con") }
                            }
                        },
                        modifier = Modifier.clickable { nav.navigate("owner/venue/${venue.id}") },
                    )
                }
            }
        }
    }
}
