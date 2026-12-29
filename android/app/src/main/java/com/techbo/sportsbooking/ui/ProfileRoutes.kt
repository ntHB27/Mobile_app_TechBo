package com.techbo.sportsbooking.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.techbo.sportsbooking.ui.profile.ChangePasswordScreen
import com.techbo.sportsbooking.ui.profile.EditProfileScreen

fun NavGraphBuilder.profileRoutes(nav: NavController) {
    composable("profile/edit") { EditProfileScreen(nav) }
    composable("profile/password") { ChangePasswordScreen(nav) }
}
