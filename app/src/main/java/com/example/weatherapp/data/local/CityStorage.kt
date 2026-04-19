package com.example.weatherapp.data.local

import android.content.Context
import com.example.weatherapp.data.model.SavedCity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CityStorage(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getCities(): List<SavedCity> {
        val raw = preferences.getString(KEY_CITIES, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        val type = object : TypeToken<List<SavedCity>>() {}.type
        return gson.fromJson(raw, type) ?: emptyList()
    }

    fun saveCity(city: SavedCity) {
        val updated = getCities().toMutableList().apply { add(city) }
        persist(updated)
    }

    fun removeCity(cityName: String) {
        persist(getCities().filterNot { it.name.equals(cityName, ignoreCase = true) })
    }

    private fun persist(cities: List<SavedCity>) {
        preferences.edit()
            .putString(KEY_CITIES, gson.toJson(cities))
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "weather_app_prefs"
        const val KEY_CITIES = "saved_cities"
    }
}
