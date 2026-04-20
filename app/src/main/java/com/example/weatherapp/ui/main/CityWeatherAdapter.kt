package com.example.weatherapp.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapp.R
import com.example.weatherapp.data.model.CityWeatherSummary
import com.example.weatherapp.data.model.SavedCity

class CityWeatherAdapter(
    private val onCityClicked: (SavedCity) -> Unit,
    private val onRemoveClicked: (SavedCity) -> Unit
) : ListAdapter<CityWeatherSummary, CityWeatherAdapter.CityWeatherViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityWeatherViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city_weather, parent, false)
        return CityWeatherViewHolder(view)
    }

    override fun onBindViewHolder(holder: CityWeatherViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CityWeatherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cityNameTextView: TextView = itemView.findViewById(R.id.cityNameTextView)
        private val weatherDescriptionTextView: TextView =
            itemView.findViewById(R.id.weatherDescriptionTextView)
        private val updatedAtTextView: TextView = itemView.findViewById(R.id.updatedAtTextView)
        private val temperatureTextView: TextView = itemView.findViewById(R.id.temperatureTextView)
        private val removeButton: ImageButton = itemView.findViewById(R.id.removeButton)

        fun bind(item: CityWeatherSummary) {
            val city = SavedCity(item.name, item.latitude, item.longitude)
            cityNameTextView.text = item.name
            weatherDescriptionTextView.text = item.description
            updatedAtTextView.text =
                itemView.context.getString(R.string.updated_prefix, item.updatedAt)
            temperatureTextView.text =
                itemView.context.getString(R.string.temperature_value, item.temperatureCelsius)

            itemView.setOnClickListener { onCityClicked(city) }
            removeButton.setOnClickListener { onRemoveClicked(city) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<CityWeatherSummary>() {
        override fun areItemsTheSame(oldItem: CityWeatherSummary, newItem: CityWeatherSummary): Boolean {
            return oldItem.name.equals(newItem.name, ignoreCase = true)
        }

        override fun areContentsTheSame(oldItem: CityWeatherSummary, newItem: CityWeatherSummary): Boolean {
            return oldItem == newItem
        }
    }
}
