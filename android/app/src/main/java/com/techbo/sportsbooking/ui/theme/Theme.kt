package com.techbo.sportsbooking.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF16A34A)
private val GreenDark = Color(0xFF4ADE80)
private val GreenDeep = Color(0xFF15803D)
private val GreenLight = Color(0xFFDCFCE7)
private val Orange = Color(0xFFF97316)

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    secondary = GreenDeep,
    secondaryContainer = GreenLight,
    onSecondaryContainer = GreenDeep,
    tertiary = Orange,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = GreenDark,
    onPrimary = Color.Black,
    secondary = GreenDark,
    tertiary = Orange,
)

@Composable
fun SportsBookingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
