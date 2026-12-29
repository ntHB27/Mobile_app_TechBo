package com.techbo.sportsbooking.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class VenueItem(
    val id: String,
    val name: String,
    val address: String?,
    val district: String?,
    val city: String?,
    val phone: String?,
    val imageUrl: String?,
    val avgRating: Double?,
    val minPrice: Double?,
    val maxPrice: Double?,
    val lat: Double?,
    val lng: Double?,
)

data class CourtItem(
    val id: String,
    val name: String,
    val sport: String?,
    val imageUrl: String?,
    val pricePerHour: Double?,
)

data class ReviewItem(
    val id: String,
    val rating: Double?,
    val comment: String?,
    val userName: String?,
    val courtName: String?,
    val createdAt: String?,
)

data class VenueDetail(
    val id: String,
    val name: String,
    val address: String?,
    val district: String?,
    val city: String?,
    val phone: String?,
    val description: String?,
    val imageUrl: String?,
    val openTime: String?,
    val closeTime: String?,
    val avgRating: Double?,
    val reviewCount: Long?,
    val bankBin: String?,
    val bankName: String?,
    val bankAccountNumber: String?,
    val bankAccountName: String?,
    val courts: List<CourtItem>?,
    val reviews: List<ReviewItem>?,
)

/** Sport codes the backend understands, with the label shown to users. */
val SPORTS = linkedMapOf(
    "FOOTBALL" to "Bóng đá",
    "BADMINTON" to "Cầu lông",
    "TENNIS" to "Tennis",
    "BASKETBALL" to "Bóng rổ",
    "VOLLEYBALL" to "Bóng chuyền",
)

fun sportLabel(code: String?) = SPORTS[code] ?: code.orEmpty()

interface VenueApi {
    /** Null filters are left out of the URL. With lat/lng/radius the backend returns venues nearby. */
    @GET("venues")
    suspend fun list(
        @Query("q") q: String? = null,
        @Query("sport") sport: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("radius") radiusKm: Double? = null,
    ): List<VenueItem>

    @GET("venues/{id}")
    suspend fun detail(@Path("id") id: String): VenueDetail
}
