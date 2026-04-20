package com.example.weatherapp.data.model

data class CityWeatherSummary(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureCelsius: Double,
    val description: String,
    val updatedAt: String
)
