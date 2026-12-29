package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.owner.MyVenuesScreen

fun NavGraphBuilder.ownerRoutes(nav: NavController) {
    composable("owner/venues") { MyVenuesScreen(nav) }
}
