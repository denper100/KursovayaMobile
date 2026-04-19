package com.example.weatherapp.data.model

import android.content.Context
import androidx.annotation.StringRes
import com.example.weatherapp.R

object WeatherCodeMapper {
    fun descriptionFor(context: Context, code: Int): String {
        return context.getString(descriptionResFor(code))
    }

    @StringRes
    private fun descriptionResFor(code: Int): Int = when (code) {
        0 -> R.string.weather_code_clear
        1 -> R.string.weather_code_mostly_clear
        2 -> R.string.weather_code_partly_cloudy
        3 -> R.string.weather_code_overcast
        45, 48 -> R.string.weather_code_fog
        51, 53, 55 -> R.string.weather_code_drizzle
        56, 57 -> R.string.weather_code_freezing_drizzle
        61, 63, 65 -> R.string.weather_code_rain
        66, 67 -> R.string.weather_code_freezing_rain
        71, 73, 75 -> R.string.weather_code_snow
        77 -> R.string.weather_code_snow_grains
        80, 81, 82 -> R.string.weather_code_showers
        85, 86 -> R.string.weather_code_snow_showers
        95 -> R.string.weather_code_thunderstorm
        96, 99 -> R.string.weather_code_hail_thunderstorm
        else -> R.string.weather_code_unknown
    }
}
