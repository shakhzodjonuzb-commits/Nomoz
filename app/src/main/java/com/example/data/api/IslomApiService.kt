package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class PrayerTimesResponse(
    @Json(name = "region") val region: String,
    @Json(name = "date") val date: String,
    @Json(name = "weekday") val weekday: String,
    @Json(name = "times") val times: Times
)

@JsonClass(generateAdapter = true)
data class Times(
    @Json(name = "tong_saharlik") val tongSaharlik: String,
    @Json(name = "quyosh") val quyosh: String,
    @Json(name = "peshin") val peshin: String,
    @Json(name = "asr") val asr: String,
    @Json(name = "shom_iftor") val shomIftor: String,
    @Json(name = "hufton") val hufton: String
)

interface IslomApiService {
    @GET("api/present/day")
    suspend fun getDailyPrayerTimes(
        @Query("region") region: String
    ): PrayerTimesResponse
}

object IslomApiClient {
    private const val BASE_URL = "https://islomapi.uz/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val service: IslomApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(IslomApiService::class.java)
    }
}
