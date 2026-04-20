package com.example.weatherapp.data.model

data class ForecastDetail(
    val cityName: String,
    val currentTemperatureCelsius: Double,
    val currentDescription: String,
    val humidityPercent: Int,
    val windSpeedMetersPerSecond: Double,
    val updatedAt: String,
    val hourlyForecast: List<HourlyForecastItem>
)

data class HourlyForecastItem(
    val time: String,
    val description: String,
    val temperatureCelsius: Double
)
