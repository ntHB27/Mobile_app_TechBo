package com.techbo.sportsbooking.ui.venue

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.VenueApi
import com.techbo.sportsbooking.data.VenueDetail
import com.techbo.sportsbooking.data.sportLabel
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.common.formatVnd

private fun VenueDetail.fullAddress() = listOfNotNull(address, district, city).filter { it.isNotBlank() }.joinToString(", ")

@Composable
fun VenueDetailScreen(nav: NavController, id: String) {
    Screen("Chi tiết sân", nav) {
        Loadable(key = id, load = { Network.create<VenueApi>().detail(id) }) { venue, _ ->
            VenueDetailContent(nav, venue)
        }
    }
}

@Composable
private fun VenueDetailContent(nav: NavController, venue: VenueDetail) {
    val context = LocalContext.current
    fun open(uri: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
        } catch (_: ActivityNotFoundException) {
            // No maps or phone app on this device: nothing to open.
        }
    }

    LazyColumn {
        item {
            AsyncImage(
                model = venue.imageUrl,
                contentDescription = venue.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp),
            )
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(venue.name, style = MaterialTheme.typography.headlineSmall)
                Text(venue.fullAddress())
                Text(venue.avgRating?.let { "★ %.1f (%d đánh giá)".format(it, venue.reviewCount ?: 0) } ?: "Chưa có đánh giá")
                if (venue.openTime != null && venue.closeTime != null) {
                    Text("Giờ mở cửa: ${venue.openTime.take(5)} - ${venue.closeTime.take(5)}")
                }
                venue.description?.takeIf { it.isNotBlank() }?.let { Text(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { open("geo:0,0?q=" + Uri.encode(venue.fullAddress())) }) { Text("Chỉ đường") }
                    venue.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                        OutlinedButton(onClick = { open("tel:$phone") }) { Text("Gọi $phone") }
                    }
                }
                Button(onClick = { nav.navigate("booking/schedule/${venue.id}") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Đặt sân")
                }
            }
            HorizontalDivider()
            Text("Sân con", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
        }
        val courts = venue.courts.orEmpty()
        if (courts.isEmpty()) item { Text("Chưa có sân con", Modifier.padding(horizontal = 16.dp)) }
        items(courts, key = { it.id }) { court ->
            ListItem(
                headlineContent = { Text(court.name) },
                supportingContent = { Text(sportLabel(court.sport)) },
                trailingContent = { Text("${formatVnd(court.pricePerHour)}/giờ") },
            )
        }
        item {
            HorizontalDivider()
            Text("Đánh giá", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
        }
        val reviews = venue.reviews.orEmpty()
        if (reviews.isEmpty()) item { Text("Chưa có đánh giá", Modifier.padding(horizontal = 16.dp)) }
        items(reviews, key = { it.id }) { review ->
            ListItem(
                headlineContent = { Text("${review.userName ?: "Ẩn danh"}  ★ ${review.rating?.toInt() ?: 0}") },
                supportingContent = { Text(listOfNotNull(review.courtName, review.comment).joinToString(" · ")) },
            )
        }
    }
}
