package com.techbo.sportsbooking.data

import android.os.Handler
import android.os.Looper
import com.techbo.sportsbooking.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** One Retrofit for the whole app. Each feature declares its own API interface and calls [create]. */
object Network {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val token = Session.token
            val request = chain.request().newBuilder().apply {
                if (token != null) header("Authorization", "Bearer $token")
            }.build()
            val response = chain.proceed(request)
            // Firebase tokens expire after 1 hour: send the user back to login.
            if (response.code == 401 && token != null) {
                Handler(Looper.getMainLooper()).post { Session.clear() }
            }
            response
        }
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    inline fun <reified T> create(): T = retrofit.create(T::class.java)
}
