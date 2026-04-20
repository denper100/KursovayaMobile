package com.example.weatherapp.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.AddCityResult
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.data.model.CityWeatherSummary
import com.example.weatherapp.data.model.SavedCity
import java.io.IOException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class MainViewModel(
    private val repository: WeatherRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<MainUiEvent>()
    val events = _events.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val cities = repository.loadSavedCityWeather()
                _uiState.update { it.copy(isLoading = false, cities = cities) }
            } catch (_: IOException) {
                _uiState.update { it.copy(isLoading = false) }
                _events.emit(MainUiEvent.ShowMessage(UiMessage.Network))
            } catch (_: HttpException) {
                _uiState.update { it.copy(isLoading = false) }
                _events.emit(MainUiEvent.ShowMessage(UiMessage.Network))
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                _events.emit(MainUiEvent.ShowMessage(UiMessage.Unexpected))
            }
        }
    }

    fun addCity(cityName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdding = true) }
            when (val result = repository.addCity(cityName)) {
                is AddCityResult.Success -> {
                    _uiState.update { it.copy(isAdding = false, cities = result.cities) }
                    _events.emit(MainUiEvent.ShowMessage(UiMessage.CityAdded))
                }
                AddCityResult.MissingApiKey -> {
                    _uiState.update { it.copy(isAdding = false) }
                    _events.emit(MainUiEvent.ShowMessage(UiMessage.MissingApiKey))
                }
                AddCityResult.Duplicate -> {
                    _uiState.update { it.copy(isAdding = false) }
                    _events.emit(MainUiEvent.ShowMessage(UiMessage.DuplicateCity))
                }
                AddCityResult.NotFound -> {
                    _uiState.update { it.copy(isAdding = false) }
                    _events.emit(MainUiEvent.ShowMessage(UiMessage.CityNotFound))
                }
                AddCityResult.NetworkError -> {
                    _uiState.update { it.copy(isAdding = false) }
                    _events.emit(MainUiEvent.ShowMessage(UiMessage.Network))
                }
            }
        }
    }

    fun removeCity(city: SavedCity) {
        repository.removeCity(city)
        _uiState.update {
            it.copy(cities = it.cities.filterNot { item -> item.name.equals(city.name, ignoreCase = true) })
        }
        viewModelScope.launch {
            _events.emit(MainUiEvent.ShowMessage(UiMessage.CityRemoved))
        }
    }
}

data class MainUiState(
    val isLoading: Boolean = false,
    val isAdding: Boolean = false,
    val cities: List<CityWeatherSummary> = emptyList()
)

sealed interface MainUiEvent {
    data class ShowMessage(val message: UiMessage) : MainUiEvent
}

sealed interface UiMessage {
    data object CityAdded : UiMessage
    data object CityRemoved : UiMessage
    data object MissingApiKey : UiMessage
    data object DuplicateCity : UiMessage
    data object CityNotFound : UiMessage
    data object Network : UiMessage
    data object Unexpected : UiMessage
}
