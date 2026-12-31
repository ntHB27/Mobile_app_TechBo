package com.techbo.sportsbooking.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

data class AppNotification(
    val id: String,
    val title: String?,
    val body: String?,
    val createdAt: String?,
    val read: Boolean,
    val type: String?,
)

interface NotificationApi {
    @GET("notifications/my-notifications")
    suspend fun mine(): List<AppNotification>

    @PUT("notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String)
}

/** Unread count shown on the bottom tab. */
object Unread {
    var count by mutableIntStateOf(0)
}
