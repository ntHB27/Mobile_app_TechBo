package com.techbo.sportsbooking.data

import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

data class VenueOwner(val fullName: String?, val email: String?)

data class PendingVenue(
    val id: String,
    val name: String,
    val address: String?,
    val district: String?,
    val city: String?,
    val imageUrl: String?,
    val owner: VenueOwner?,
)

data class AdminUser(val uid: String, val email: String?, val fullName: String?, val role: String?)

interface AdminApi {
    @GET("admin/venues/pending")
    suspend fun pendingVenues(): List<PendingVenue>

    @PUT("admin/venues/{id}/approve")
    suspend fun approve(@Path("id") id: String)

    @PUT("admin/venues/{id}/reject")
    suspend fun reject(@Path("id") id: String)

    @GET("admin/users")
    suspend fun users(): List<AdminUser>

    /** USER → OWNER. The user must log in again to get the new role. */
    @PUT("admin/users/{uid}/upgrade")
    suspend fun upgrade(@Path("uid") uid: String)

    @PUT("admin/users/{uid}/degrade")
    suspend fun degrade(@Path("uid") uid: String)
}
