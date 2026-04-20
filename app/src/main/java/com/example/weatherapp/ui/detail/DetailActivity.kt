package com.example.weatherapp.ui.detail

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.weatherapp.R
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.data.local.CityStorage
import com.example.weatherapp.data.remote.NetworkModule
import com.example.weatherapp.databinding.ActivityDetailBinding
import com.example.weatherapp.ui.common.DetailArgs
import com.example.weatherapp.ui.common.WeatherViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    private val cityName: String by lazy { intent.getStringExtra(EXTRA_CITY_NAME).orEmpty() }
    private val latitude: Double by lazy { intent.getDoubleExtra(EXTRA_LATITUDE, 0.0) }
    private val longitude: Double by lazy { intent.getDoubleExtra(EXTRA_LONGITUDE, 0.0) }

    private val viewModel: DetailViewModel by viewModels {
        WeatherViewModelFactory(
            repository = WeatherRepository(
                context = applicationContext,
                apiNinjasService = NetworkModule.apiNinjasService,
                openMeteoService = NetworkModule.openMeteoService,
                cityStorage = CityStorage(applicationContext)
            ),
            detailArgs = DetailArgs(cityName, latitude, longitude)
        )
    }

    private val hourlyAdapter = HourlyForecastAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsets()
        setupToolbar()
        setupList()
        observeState()
    }

    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.detailRoot) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = cityName.ifBlank { getString(R.string.details_title) }
    }

    private fun setupList() {
        binding.hourlyRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.hourlyRecyclerView.adapter = hourlyAdapter
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    val detail = state.detail
                    if (detail != null) {
                        binding.cityNameTextView.text = detail.cityName
                        binding.currentStatusTextView.text = detail.currentDescription
                        binding.currentTempTextView.text =
                            getString(R.string.temperature_value, detail.currentTemperatureCelsius)
                        binding.currentHumidityTextView.text =
                            getString(R.string.humidity_value, detail.humidityPercent)
                        binding.currentWindTextView.text =
                            getString(R.string.wind_value, detail.windSpeedMetersPerSecond)
                        binding.updatedAtTextView.text =
                            getString(R.string.updated_prefix, detail.updatedAt)
                        hourlyAdapter.submitList(detail.hourlyForecast)
                    }

                    if (state.error) {
                        Snackbar.make(binding.detailRoot, R.string.forecast_unavailable, Snackbar.LENGTH_LONG)
                            .setAction(R.string.retry) { viewModel.load() }
                            .show()
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_LATITUDE = "extra_latitude"
        const val EXTRA_LONGITUDE = "extra_longitude"
    }
}
