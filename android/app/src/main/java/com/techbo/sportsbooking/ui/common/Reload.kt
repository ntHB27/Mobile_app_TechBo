package com.techbo.sportsbooking.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/** Changes each time the screen comes back into view (for example after closing a form), so its data reloads. */
@Composable
fun rememberResumeKey(): Int {
    var count by remember { mutableIntStateOf(0) }
    var first by remember { mutableStateOf(true) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (first) first = false else count++
    }
    return count
}
