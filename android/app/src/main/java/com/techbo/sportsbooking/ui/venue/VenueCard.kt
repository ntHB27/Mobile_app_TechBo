package com.techbo.sportsbooking.ui.venue

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.techbo.sportsbooking.data.VenueItem
import com.techbo.sportsbooking.ui.common.formatVnd

fun VenueItem.fullAddress() = listOfNotNull(address, district, city).filter { it.isNotBlank() }.joinToString(", ")

fun priceRange(min: Double?, max: Double?) = when {
    min == null -> "Chưa có giá"
    max == null || max == min -> "${formatVnd(min)}/giờ"
    else -> "${formatVnd(min)} - ${formatVnd(max)}/giờ"
}

@Composable
fun VenueCard(venue: VenueItem, extra: String? = null, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        AsyncImage(
            model = venue.imageUrl,
            contentDescription = venue.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(140.dp),
        )
        Column(Modifier.padding(12.dp)) {
            Text(venue.name, style = MaterialTheme.typography.titleMedium)
            Text(venue.fullAddress(), style = MaterialTheme.typography.bodySmall)
            Row {
                Text(priceRange(venue.minPrice, venue.maxPrice), color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.weight(1f))
                Text(venue.avgRating?.let { "★ %.1f".format(it) } ?: "Chưa có đánh giá")
            }
            extra?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
