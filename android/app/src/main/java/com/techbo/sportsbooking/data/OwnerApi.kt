package com.techbo.sportsbooking.data

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

data class OwnerVenue(
    val id: String,
    val name: String,
    val address: String?,
    val district: String?,
    val city: String?,
    val lat: Double?,
    val lng: Double?,
    val phone: String?,
    val description: String?,
    val imageUrl: String?,
    val isActive: Boolean?,
    val bankBin: String?,
    val bankName: String?,
    val bankAccountNumber: String?,
    val bankAccountName: String?,
    val openTime: String?,
    val closeTime: String?,
)

/** Body for creating or editing a venue. Times are "HH:mm". */
data class VenueForm(
    val name: String,
    val address: String,
    val district: String?,
    val city: String?,
    val phone: String?,
    val description: String?,
    val imageUrl: String?,
    val bankBin: String?,
    val bankName: String?,
    val bankAccountNumber: String?,
    val bankAccountName: String,
    val openTime: String,
    val closeTime: String,
)

data class Court(
    val id: String,
    val name: String,
    val sport: String?,
    val pricePerHour: Double?,
    val imageUrl: String?,
    val isActive: Boolean?,
)

data class CourtForm(val name: String, val sport: String, val pricePerHour: Double, val isActive: Boolean = true)

interface OwnerApi {
    @GET("venues/my-venues")
    suspend fun myVenues(): List<OwnerVenue>

    @POST("venues")
    suspend fun createVenue(@Body body: VenueForm)

    @PUT("venues/{id}")
    suspend fun updateVenue(@Path("id") id: String, @Body body: VenueForm)

    @DELETE("venues/{id}")
    suspend fun deleteVenue(@Path("id") id: String)

    @GET("venues/{venueId}/courts")
    suspend fun courts(@Path("venueId") venueId: String): List<Court>

    @POST("venues/{venueId}/courts")
    suspend fun createCourt(@Path("venueId") venueId: String, @Body body: CourtForm)

    @DELETE("venues/{venueId}/courts/{courtId}")
    suspend fun deleteCourt(@Path("venueId") venueId: String, @Path("courtId") courtId: String)

    /** Uploads to Cloudinary through the backend; the answer is the image URL as plain text. */
    @Multipart
    @POST("upload/image")
    suspend fun upload(@Part file: MultipartBody.Part): ResponseBody
}

suspend fun uploadImage(context: Context, uri: Uri): String {
    val resolver = context.contentResolver
    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Không đọc được ảnh")
    val type = resolver.getType(uri) ?: "image/jpeg"
    val part = MultipartBody.Part.createFormData("file", "photo.jpg", bytes.toRequestBody(type.toMediaTypeOrNull()))
    return Network.create<OwnerApi>().upload(part).string().trim()
}

/** A few common banks for VietQR (BIN code to name). */
val BANKS = linkedMapOf(
    "970436" to "Vietcombank",
    "970415" to "VietinBank",
    "970418" to "BIDV",
    "970405" to "Agribank",
    "970422" to "MB Bank",
    "970407" to "Techcombank",
    "970416" to "ACB",
)
