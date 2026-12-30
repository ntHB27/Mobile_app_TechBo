package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.owner.CourtsScreen
import com.techbo.sportsbooking.ui.owner.MyVenuesScreen
import com.techbo.sportsbooking.ui.owner.VenueFormScreen

fun NavGraphBuilder.ownerRoutes(nav: NavController) {
    composable("owner/venues") { MyVenuesScreen(nav) }
    composable("owner/courts/{venueId}") { CourtsScreen(nav, it.arguments?.getString("venueId").orEmpty()) }
    composable("owner/venue/{id}") { VenueFormScreen(nav, it.arguments?.getString("id").orEmpty()) }
}
