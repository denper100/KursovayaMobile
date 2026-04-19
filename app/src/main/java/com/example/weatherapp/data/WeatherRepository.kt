package com.example.weatherapp.data

import android.content.Context
import com.example.weatherapp.BuildConfig
import com.example.weatherapp.data.local.CityStorage
import com.example.weatherapp.data.model.CityWeatherSummary
import com.example.weatherapp.data.model.ForecastDetail
import com.example.weatherapp.data.model.HourlyForecastItem
import com.example.weatherapp.data.model.SavedCity
import com.example.weatherapp.data.model.WeatherCodeMapper
import com.example.weatherapp.data.remote.ApiNinjasService
import com.example.weatherapp.data.remote.OpenMeteoService
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import retrofit2.HttpException

class WeatherRepository(
    private val context: Context,
    private val apiNinjasService: ApiNinjasService,
    private val openMeteoService: OpenMeteoService,
    private val cityStorage: CityStorage
) {
    suspend fun loadSavedCityWeather(): List<CityWeatherSummary> {
        return cityStorage.getCities().map { city ->
            val forecast = openMeteoService.getForecast(city.latitude, city.longitude)
            CityWeatherSummary(
                name = city.name,
                latitude = city.latitude,
                longitude = city.longitude,
                temperatureCelsius = forecast.current.temperature,
                description = WeatherCodeMapper.descriptionFor(context, forecast.current.weatherCode),
                updatedAt = formatDateTime(forecast.current.time)
            )
        }
    }

    suspend fun addCity(cityName: String): AddCityResult {
        if (cityName.isBlank()) return AddCityResult.NotFound
        if (BuildConfig.API_NINJAS_KEY.isBlank()) return AddCityResult.MissingApiKey
        if (cityStorage.getCities().any { it.name.equals(cityName.trim(), ignoreCase = true) }) {
            return AddCityResult.Duplicate
        }

        return try {
            val city = apiNinjasService.searchCity(cityName.trim(), BuildConfig.API_NINJAS_KEY)
                .firstOrNull()
                ?.let { SavedCity(name = it.name, latitude = it.latitude, longitude = it.longitude) }
                ?: return AddCityResult.NotFound

            cityStorage.saveCity(city)
            AddCityResult.Success(loadSavedCityWeather())
        } catch (_: IOException) {
            AddCityResult.NetworkError
        } catch (_: HttpException) {
            AddCityResult.NetworkError
        }
    }

    fun removeCity(city: SavedCity) {
        cityStorage.removeCity(city.name)
    }

    suspend fun loadDetail(cityName: String, latitude: Double, longitude: Double): ForecastDetail {
        val forecast = openMeteoService.getForecast(latitude, longitude)
        val hourly = forecast.hourly.time.indices.take(12).map { index ->
            HourlyForecastItem(
                time = formatHour(forecast.hourly.time[index]),
                description = WeatherCodeMapper.descriptionFor(context, forecast.hourly.weatherCode[index]),
                temperatureCelsius = forecast.hourly.temperature[index]
            )
        }

        return ForecastDetail(
            cityName = cityName,
            currentTemperatureCelsius = forecast.current.temperature,
            currentDescription = WeatherCodeMapper.descriptionFor(context, forecast.current.weatherCode),
            humidityPercent = forecast.current.humidity,
            windSpeedMetersPerSecond = forecast.current.windSpeed,
            updatedAt = formatDateTime(forecast.current.time),
            hourlyForecast = hourly
        )
    }

    private fun formatDateTime(raw: String): String {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
        val formatter = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
        val parsed = parser.parse(raw) ?: return raw
        return formatter.format(parsed)
    }

    private fun formatHour(raw: String): String {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        val parsed: Date = parser.parse(raw) ?: return raw
        return formatter.format(parsed)
    }
}

sealed interface AddCityResult {
    data class Success(val cities: List<CityWeatherSummary>) : AddCityResult
    data object MissingApiKey : AddCityResult
    data object Duplicate : AddCityResult
    data object NotFound : AddCityResult
    data object NetworkError : AddCityResult
}
