package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.booking.ScheduleScreen

fun NavGraphBuilder.bookingRoutes(nav: NavController) {
    composable("booking/schedule/{venueId}") { ScheduleScreen(nav, it.arguments?.getString("venueId").orEmpty()) }
}
