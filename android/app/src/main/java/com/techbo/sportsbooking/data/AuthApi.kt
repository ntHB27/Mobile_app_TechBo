package com.techbo.sportsbooking.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

data class LoginRequest(val email: String, val password: String)

data class LoginUser(
    val email: String?,
    @SerializedName("full_name") val fullName: String?,
    val role: String?,
)

data class LoginResponse(val accessToken: String, val user: LoginUser?)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val phone: String?,
    val password: String,
)

data class EmailRequest(val email: String)

data class ChangePasswordRequest(val email: String, val currentPassword: String, val newPassword: String)

data class Profile(
    val id: String?,
    @SerializedName("full_name") val fullName: String?,
    val email: String?,
    val phone: String?,
    val role: String?,
)

data class ProfileUpdate(@SerializedName("full_name") val fullName: String, val phone: String)

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    // The register answer carries a Firebase custom token, not a login token, so we log in right after.
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest)

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: EmailRequest)

    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest)

    @GET("users/me")
    suspend fun me(): Profile

    @PUT("users/me")
    suspend fun updateMe(@Body body: ProfileUpdate): Profile
}

/** Small checks shared by the auth and profile forms. */
object Validate {
    fun email(s: String) = if (android.util.Patterns.EMAIL_ADDRESS.matcher(s.trim()).matches()) null else "Email không hợp lệ"
    fun password(s: String) = if (s.length >= 6) null else "Mật khẩu ít nhất 6 ký tự"
    fun required(s: String, what: String) = if (s.isNotBlank()) null else "Vui lòng nhập $what"
    fun phone(s: String) = if (s.isBlank() || Regex("^0\\d{9}$").matches(s.trim())) null else "Số điện thoại gồm 10 số, bắt đầu bằng 0"
}
