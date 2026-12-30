package com.techbo.sportsbooking.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.time.LocalDate

data class Slot(val time: String, val endTime: String, val price: Double, val status: String) {
    val available get() = status == "available"
}

data class CourtSlots(val courtId: String, val courtName: String, val slots: List<Slot>)

data class Availability(val venueId: String, val venueName: String?, val courts: List<CourtSlots>)

data class BookingCreate(
    @SerializedName("court_id") val courtId: String,
    @SerializedName("start_time") val startTime: String, // yyyy-MM-ddTHH:mm:ss
    @SerializedName("end_time") val endTime: String,
    @SerializedName("payment_option") val paymentOption: String, // DEPOSIT or FULL_PAYMENT
)

data class BookingCreated(
    val id: String,
    val totalAmount: Double,
    val amountToPay: Double,
    val depositAmount: Double?,
    val status: String?,
    val bankBin: String?,
    val bankAccountNumber: String?,
    val bankAccountName: String?,
)

interface BookingApi {
    @GET("venues/{id}/availability")
    suspend fun availability(@Path("id") venueId: String, @Query("date") date: String): Availability

    @POST("bookings")
    suspend fun create(@Body body: BookingCreate): BookingCreated

    /** The player says they transferred the money; the owner then confirms. */
    @PUT("bookings/{id}/mark-paid")
    suspend fun markPaid(@Path("id") id: String)
}

/** What the player picked, carried from the schedule screen to checkout and payment. */
object BookingDraft {
    var venueName = ""
    var courtId = ""
    var courtName = ""
    var date: LocalDate = LocalDate.now()
    var start = "" // HH:mm
    var end = ""
    var total = 0.0
    var created: BookingCreated? = null
}
