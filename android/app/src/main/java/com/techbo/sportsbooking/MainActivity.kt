package com.techbo.sportsbooking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import com.techbo.sportsbooking.data.Session
import com.techbo.sportsbooking.ui.theme.SportsBookingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Session.init(this)
        enableEdgeToEdge()
        setContent {
            SportsBookingTheme {
                Text("SportsBooking")
            }
        }
    }
}
