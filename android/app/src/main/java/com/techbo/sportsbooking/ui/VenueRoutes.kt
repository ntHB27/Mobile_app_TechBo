package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.venue.VenueDetailScreen

fun NavGraphBuilder.venueRoutes(nav: NavController) {
    composable("venue/{id}") { VenueDetailScreen(nav, it.arguments?.getString("id").orEmpty()) }
}
