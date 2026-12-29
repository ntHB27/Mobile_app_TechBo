package com.techbo.sportsbooking.ui.auth

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

/** Shown while nobody is logged in. Logging in fills Session.token, which switches the app to the main tabs. */
@Composable
fun AuthFlow() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "login") {
        composable("login") { LoginScreen(nav) }
        composable("register") { RegisterScreen(nav) }
        composable("forgot") { ForgotPasswordScreen(nav) }
    }
}
