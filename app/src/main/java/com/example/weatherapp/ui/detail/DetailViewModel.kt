package com.example.weatherapp.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.data.model.ForecastDetail
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class DetailViewModel(
    private val repository: WeatherRepository,
    private val cityName: String,
    private val latitude: Double,
    private val longitude: Double
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = false) }
            try {
                val detail = repository.loadDetail(cityName, latitude, longitude)
                _uiState.update { it.copy(isLoading = false, detail = detail, error = false) }
            } catch (_: IOException) {
                _uiState.update { it.copy(isLoading = false, error = true) }
            } catch (_: HttpException) {
                _uiState.update { it.copy(isLoading = false, error = true) }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, error = true) }
            }
        }
    }
}

data class DetailUiState(
    val isLoading: Boolean = false,
    val detail: ForecastDetail? = null,
    val error: Boolean = false
)
