package com.techbo.sportsbooking.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class BookingItem(
    val id: String,
    val venue: String?,
    val court: String?,
    val userName: String?,
    val startTime: String, // yyyy-MM-ddTHH:mm:ss
    val endTime: String,
    val totalPrice: Double?,
    val depositAmount: Double?,
    val status: String,
    val refundAmount: Double?,
    val refundBankName: String?,
    val refundAccountNumber: String?,
    val refundAccountName: String?,
)

data class BookingDetail(
    val id: String,
    val venueId: String?,
    val venue: String?,
    val venueImageUrl: String?,
    val court: String?,
    val startTime: String,
    val endTime: String,
    val createdAt: String?,
    val totalPrice: Double?,
    val depositAmount: Double?,
    val discountAmount: Double?,
    val status: String,
    val refundAmount: Double?,
)

data class CancelRequest(
    @SerializedName("cancel_reason") val reason: String,
    @SerializedName("bank_name") val bankName: String?,
    @SerializedName("account_number") val accountNumber: String?,
    @SerializedName("account_holder_name") val accountHolder: String?,
)

data class CancelResult(val status: String?, val refundAmount: Double?)

data class ReviewRequest(val bookingId: String, val rating: Int, val comment: String)

interface MyBookingApi {
    @GET("bookings")
    suspend fun mine(): List<BookingItem>

    @GET("bookings/{id}")
    suspend fun detail(@Path("id") id: String): BookingDetail

    @PUT("bookings/{id}/cancel")
    suspend fun cancel(@Path("id") id: String, @Body body: CancelRequest): CancelResult

    @POST("reviews")
    suspend fun review(@Body body: ReviewRequest)

    @GET("bookings/owner/pending")
    suspend fun ownerPending(): List<BookingItem>

    @GET("bookings/owner")
    suspend fun ownerByStatus(@Query("statuses") statuses: List<String>): List<BookingItem>

    @PUT("bookings/{id}/confirm-payment")
    suspend fun confirm(@Path("id") id: String)

    @PUT("bookings/{id}/decline")
    suspend fun decline(@Path("id") id: String)

    @PUT("bookings/{id}/refund-confirm")
    suspend fun refundDone(@Path("id") id: String)
}

fun statusLabel(status: String) = when (status) {
    "PENDING", "PENDING_PAYMENT" -> "Chờ thanh toán"
    "AWAITING_CONFIRM" -> "Chờ chủ sân xác nhận"
    "CONFIRMED" -> "Đã xác nhận"
    "COMPLETED" -> "Đã chơi, chưa đánh giá"
    "REVIEWED" -> "Đã đánh giá"
    "REFUND_PENDING" -> "Chờ hoàn tiền"
    "CANCELED" -> "Đã hủy"
    "REJECTED" -> "Bị từ chối"
    "FAILED" -> "Thất bại"
    else -> status
}

/** "2026-12-28T18:00:00" + "…T19:30:00" → "28/12/2026 18:00 - 19:30" */
fun timeRange(start: String, end: String): String {
    val day = start.take(10).split("-").reversed().joinToString("/")
    return "$day ${start.drop(11).take(5)} - ${end.drop(11).take(5)}"
}
