package com.example.data.remote

import com.example.data.model.AuthSessionResponseDto
import com.example.data.model.BridgeStatusDto
import com.example.data.model.CoursesAndOrdersResponseDto
import com.example.data.model.LogoutBody
import com.example.data.model.OtpRequestBody
import com.example.data.model.OtpRequestResponseDto
import com.example.data.model.OtpVerifyBody
import com.example.data.model.PasswordLoginBody
import com.example.data.model.ProfileResponseDto
import com.example.data.model.RefreshTokenBody
import com.example.data.model.SsoExchangeBody
import com.example.data.model.SsoExchangeResponseDto
import com.example.data.model.UpdateProfileBody
import com.example.data.model.WpRestUserMeDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

interface GeliYorAccountApi {
    @GET("wp-json/geliyor-app/v1/status")
    suspend fun getBridgeStatus(): Response<BridgeStatusDto>

    @POST("wp-json/geliyor-app/v1/auth/otp/request")
    suspend fun requestOtp(
        @Body body: OtpRequestBody,
    ): Response<OtpRequestResponseDto>

    @POST("wp-json/geliyor-app/v1/auth/otp/verify")
    suspend fun verifyOtp(
        @Body body: OtpVerifyBody,
    ): Response<AuthSessionResponseDto>

    @POST("wp-json/geliyor-app/v1/auth/login")
    suspend fun loginWithPassword(
        @Body body: PasswordLoginBody,
    ): Response<AuthSessionResponseDto>

    @POST("wp-json/geliyor-app/v1/auth/refresh")
    suspend fun refreshToken(
        @Body body: RefreshTokenBody,
    ): Response<AuthSessionResponseDto>

    @POST("wp-json/geliyor-app/v1/auth/logout")
    suspend fun logout(
        @Header("Authorization") bearer: String?,
        @Body body: LogoutBody,
    ): Response<Map<String, Any?>>

    @POST("wp-json/geliyor-app/v1/auth/sso-exchange")
    suspend fun exchangeSsoTicket(
        @Header("Authorization") bearer: String,
        @Body body: SsoExchangeBody,
    ): Response<SsoExchangeResponseDto>

    @GET("wp-json/geliyor-app/v1/me")
    suspend fun getProfile(
        @Header("Authorization") bearer: String,
    ): Response<ProfileResponseDto>

    @POST("wp-json/geliyor-app/v1/me")
    suspend fun updateProfile(
        @Header("Authorization") bearer: String,
        @Body body: UpdateProfileBody,
    ): Response<ProfileResponseDto>

    @GET("wp-json/geliyor-app/v1/courses")
    suspend fun getCoursesAndOrders(
        @Header("Authorization") bearer: String,
    ): Response<CoursesAndOrdersResponseDto>

    @GET("wp-json/wp/v2/users/me")
    suspend fun getWpUserMeWithCookie(
        @Header("Cookie") cookieHeader: String,
        @Header("X-WP-Nonce") wpNonce: String,
    ): Response<WpRestUserMeDto>
}

object GeliYorAccountApiClient {
    const val BASE_URL = "https://geliyor.ir/"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    // Dedicated uncached HTTPS-only client for authenticated endpoints (never shares public HTTP cache)
    val authOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .cache(null)
            .build()
    }

    fun create(
        baseUrl: String = BASE_URL,
        okHttpClient: OkHttpClient = authOkHttpClient,
    ): GeliYorAccountApi {
        require(baseUrl.startsWith("https://")) {
            "GeliYor account API must use HTTPS"
        }
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeliYorAccountApi::class.java)
    }
}
