package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.admin.ApproveVenuesScreen
import com.techbo.sportsbooking.ui.admin.ManageUsersScreen

fun NavGraphBuilder.adminRoutes(nav: NavController) {
    composable("admin/venues") { ApproveVenuesScreen(nav) }
    composable("admin/users") { ManageUsersScreen(nav) }
}
