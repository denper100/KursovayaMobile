package com.example.weatherapp.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.ui.detail.DetailViewModel
import com.example.weatherapp.ui.main.MainViewModel

class WeatherViewModelFactory(
    private val repository: WeatherRepository,
    private val detailArgs: DetailArgs? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
            modelClass.isAssignableFrom(DetailViewModel::class.java) -> {
                val args = requireNotNull(detailArgs) { "DetailViewModel requires detailArgs" }
                DetailViewModel(repository, args.cityName, args.latitude, args.longitude) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

data class DetailArgs(
    val cityName: String,
    val latitude: Double,
    val longitude: Double
)
