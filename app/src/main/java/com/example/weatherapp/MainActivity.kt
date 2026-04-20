package com.example.weatherapp

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.data.local.CityStorage
import com.example.weatherapp.data.model.SavedCity
import com.example.weatherapp.data.remote.NetworkModule
import com.example.weatherapp.databinding.ActivityMainBinding
import com.example.weatherapp.ui.common.WeatherViewModelFactory
import com.example.weatherapp.ui.detail.DetailActivity
import com.example.weatherapp.ui.main.CityWeatherAdapter
import com.example.weatherapp.ui.main.MainUiEvent
import com.example.weatherapp.ui.main.MainViewModel
import com.example.weatherapp.ui.main.UiMessage
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        WeatherViewModelFactory(
            repository = WeatherRepository(
                context = applicationContext,
                apiNinjasService = NetworkModule.apiNinjasService,
                openMeteoService = NetworkModule.openMeteoService,
                cityStorage = CityStorage(applicationContext)
            )
        )
    }

    private val cityAdapter = CityWeatherAdapter(
        onCityClicked = ::openCityDetails,
        onRemoveClicked = { city -> viewModel.removeCity(city) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupViews()
        observeState()
        observeEvents()
    }

    private fun setupViews() {
        binding.cityRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cityRecyclerView.adapter = cityAdapter
        binding.addCityButton.setOnClickListener { submitCity() }
        binding.refreshButton.setOnClickListener { viewModel.refresh() }
        binding.cityNameEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitCity()
                true
            } else {
                false
            }
        }
        binding.cityNameEditText.doAfterTextChanged {
            binding.cityInputLayout.error = null
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    cityAdapter.submitList(state.cities)
                    binding.progressBar.visibility =
                        if (state.isLoading || state.isAdding) android.view.View.VISIBLE else android.view.View.GONE
                    binding.emptyStateTextView.visibility =
                        if (!state.isLoading && state.cities.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                    binding.addCityButton.isEnabled = !state.isAdding
                    binding.refreshButton.isEnabled = !state.isLoading && !state.isAdding
                }
            }
        }
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    if (event is MainUiEvent.ShowMessage) {
                        if (event.message == UiMessage.CityAdded) {
                            binding.cityNameEditText.text?.clear()
                        }
                        if (event.message == UiMessage.CityNotFound) {
                            binding.cityInputLayout.error = getString(R.string.message_city_not_found)
                        }
                        Snackbar.make(binding.mainRoot, messageFor(event.message), Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun submitCity() {
        viewModel.addCity(binding.cityNameEditText.text?.toString().orEmpty())
    }

    private fun openCityDetails(city: SavedCity) {
        startActivity(
            Intent(this, DetailActivity::class.java)
                .putExtra(DetailActivity.EXTRA_CITY_NAME, city.name)
                .putExtra(DetailActivity.EXTRA_LATITUDE, city.latitude)
                .putExtra(DetailActivity.EXTRA_LONGITUDE, city.longitude)
        )
    }

    private fun messageFor(message: UiMessage): String = when (message) {
        UiMessage.CityAdded -> getString(R.string.message_city_added)
        UiMessage.CityRemoved -> getString(R.string.message_city_removed)
        UiMessage.MissingApiKey -> getString(R.string.message_missing_api_key)
        UiMessage.DuplicateCity -> getString(R.string.message_duplicate_city)
        UiMessage.CityNotFound -> getString(R.string.message_city_not_found)
        UiMessage.Network -> getString(R.string.message_network_error)
        UiMessage.Unexpected -> getString(R.string.message_unexpected_error)
    }
}
