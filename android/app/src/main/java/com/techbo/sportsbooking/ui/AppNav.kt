package com.techbo.sportsbooking.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.techbo.sportsbooking.data.Unread
import com.techbo.sportsbooking.ui.booking.MyBookingsScreen
import com.techbo.sportsbooking.ui.home.HomeScreen
import com.techbo.sportsbooking.ui.nearby.NearbyScreen
import com.techbo.sportsbooking.ui.notification.NotificationScreen
import com.techbo.sportsbooking.ui.notification.UnreadWatcher
import com.techbo.sportsbooking.ui.profile.ProfileScreen

private class Tab(val label: String, val icon: ImageVector, val screen: @Composable (NavController) -> Unit)

private val tabs = listOf(
    Tab("Trang chủ", Icons.Filled.Home) { HomeScreen(it) },
    Tab("Gần tôi", Icons.Filled.LocationOn) { NearbyScreen(it) },
    Tab("Lịch đặt", Icons.Filled.DateRange) { MyBookingsScreen(it) },
    Tab("Thông báo", Icons.Filled.Notifications) { NotificationScreen(it) },
    Tab("Tài khoản", Icons.Filled.AccountCircle) { ProfileScreen(it) },
)

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "main") {
        composable("main") { MainTabs(nav) }

        // Each feature PR replaces one line below with its routes, e.g. venueRoutes(nav).
        profileRoutes(nav)

        venueRoutes(nav)

        bookingRoutes(nav)

        ownerRoutes(nav)

        myBookingRoutes(nav)

        adminRoutes(nav)
    }
}

@Composable
private fun MainTabs(nav: NavController) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    UnreadWatcher()
    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { i, tab ->
                    NavigationBarItem(
                        selected = selected == i,
                        onClick = { selected = i },
                        icon = {
                            BadgedBox(badge = { if (tab.label == "Thông báo" && Unread.count > 0) Badge { Text("${Unread.count}") } }) {
                                Icon(tab.icon, contentDescription = tab.label)
                            }
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(bottom = padding.calculateBottomPadding())) {
            tabs[selected].screen(nav)
        }
    }
}
