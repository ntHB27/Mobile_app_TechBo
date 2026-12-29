package com.techbo.sportsbooking.ui.nearby

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.CancellationSignal
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavController
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.VenueApi
import com.techbo.sportsbooking.data.VenueItem
import com.techbo.sportsbooking.ui.common.Loadable
import com.techbo.sportsbooking.ui.common.Loading
import com.techbo.sportsbooking.ui.common.Message
import com.techbo.sportsbooking.ui.common.Screen
import com.techbo.sportsbooking.ui.venue.VenueCard
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private val PERMISSIONS = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

private fun hasPermission(context: Context) = PERMISSIONS.any {
    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
}

/** Last known fix if there is one, otherwise waits up to 15 s for a fresh one. Null if location is off. */
@SuppressLint("MissingPermission") // only called after hasPermission()
private suspend fun currentLocation(context: Context): Location? {
    val lm = context.getSystemService(LocationManager::class.java)
    val providers = lm.getProviders(true)
    providers.firstNotNullOfOrNull { lm.getLastKnownLocation(it) }?.let { return it }
    val provider = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        .firstOrNull { it in providers } ?: return null
    return withTimeoutOrNull(15_000) {
        suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            LocationManagerCompat.getCurrentLocation(lm, provider, signal, ContextCompat.getMainExecutor(context)) { loc: Location? ->
                cont.resume(loc)
            }
        }
    }
}

private fun distanceKm(from: Location, venue: VenueItem): String? {
    if (venue.lat == null || venue.lng == null) return null
    val out = FloatArray(1)
    Location.distanceBetween(from.latitude, from.longitude, venue.lat, venue.lng, out)
    return "Cách %.1f km".format(out[0] / 1000)
}

@Composable
fun NearbyScreen(nav: NavController) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasPermission(context)) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        granted = result.values.any { it }
        asked = true
    }
    // Coming back from the system settings screen: check again.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = hasPermission(context) }

    Screen("Sân gần tôi") {
        when {
            granted -> NearbyList(nav)
            !asked -> Message("Cho phép truy cập vị trí để tìm sân gần bạn.", "Cho phép") { launcher.launch(PERMISSIONS) }
            else -> Message("Bạn đã từ chối quyền vị trí nên không thể tìm sân gần bạn. Bạn vẫn có thể tìm sân ở tab Trang chủ.", "Mở cài đặt") {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                )
            }
        }
    }
}

@Composable
private fun NearbyList(nav: NavController) {
    val context = LocalContext.current
    var radius by rememberSaveable { mutableDoubleStateOf(5.0) }
    var location by remember { mutableStateOf<Location?>(null) }
    var locating by remember { mutableStateOf(true) }
    var retry by remember { mutableIntStateOf(0) }
    LaunchedEffect(retry) {
        locating = true
        location = currentLocation(context)
        locating = false
    }

    val here = location
    when {
        locating -> Loading()
        here == null -> Message("Không lấy được vị trí. Hãy bật định vị (GPS) rồi thử lại.", "Thử lại") { retry++ }
        else -> Column {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2.0, 5.0, 10.0, 20.0).forEach { km ->
                    FilterChip(selected = radius == km, onClick = { radius = km }, label = { Text("${km.toInt()} km") })
                }
            }
            Loadable(
                key = here to radius,
                emptyText = "Không có sân nào trong bán kính ${radius.toInt()} km",
                load = { Network.create<VenueApi>().list(lat = here.latitude, lng = here.longitude, radiusKm = radius) },
            ) { venues, _ ->
                LazyColumn {
                    items(venues, key = { it.id }) { venue ->
                        VenueCard(venue, extra = distanceKm(here, venue)) { nav.navigate("venue/${venue.id}") }
                    }
                }
            }
        }
    }
}
