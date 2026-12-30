package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.booking.CheckoutScreen
import com.techbo.sportsbooking.ui.booking.PaymentScreen
import com.techbo.sportsbooking.ui.booking.ScheduleScreen
import com.techbo.sportsbooking.ui.booking.SuccessScreen

fun NavGraphBuilder.bookingRoutes(nav: NavController) {
    composable("booking/schedule/{venueId}") { ScheduleScreen(nav, it.arguments?.getString("venueId").orEmpty()) }
    composable("booking/checkout") { CheckoutScreen(nav) }
    composable("booking/payment") { PaymentScreen(nav) }
    composable("booking/success") { SuccessScreen(nav) }
}
