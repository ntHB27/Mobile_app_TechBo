package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.booking.BookingDetailScreen

fun NavGraphBuilder.myBookingRoutes(nav: NavController) {
    composable("booking/detail/{id}") { BookingDetailScreen(nav, it.arguments?.getString("id").orEmpty()) }
}
