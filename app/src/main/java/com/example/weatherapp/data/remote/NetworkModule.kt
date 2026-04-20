package com.example.weatherapp.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
    private val apiNinjasRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.api-ninjas.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val openMeteoRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiNinjasService: ApiNinjasService = apiNinjasRetrofit.create(ApiNinjasService::class.java)
    val openMeteoService: OpenMeteoService = openMeteoRetrofit.create(OpenMeteoService::class.java)
}
