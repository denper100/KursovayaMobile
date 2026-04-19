package com.example.weatherapp.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiNinjasService {
    @GET("v1/city")
    suspend fun searchCity(
        @Query("name") cityName: String,
        @Header("X-Api-Key") apiKey: String
    ): List<ApiNinjasCityDto>
}

data class ApiNinjasCityDto(
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("country") val country: String?
)
