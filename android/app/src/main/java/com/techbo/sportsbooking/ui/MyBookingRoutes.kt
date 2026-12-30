package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.booking.BookingDetailScreen
import com.techbo.sportsbooking.ui.booking.ReviewScreen
import com.techbo.sportsbooking.ui.owner.OwnerBookingsScreen

fun NavGraphBuilder.myBookingRoutes(nav: NavController) {
    composable("booking/detail/{id}") { BookingDetailScreen(nav, it.arguments?.getString("id").orEmpty()) }
    composable("booking/review/{id}") { ReviewScreen(nav, it.arguments?.getString("id").orEmpty()) }
    composable("owner/bookings") { OwnerBookingsScreen(nav) }
}
