package com.example.weatherapp.ui.detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapp.R
import com.example.weatherapp.data.model.HourlyForecastItem

class HourlyForecastAdapter :
    ListAdapter<HourlyForecastItem, HourlyForecastAdapter.HourlyForecastViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyForecastViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hourly_forecast, parent, false)
        return HourlyForecastViewHolder(view)
    }

    override fun onBindViewHolder(holder: HourlyForecastViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class HourlyForecastViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val timeTextView: TextView = itemView.findViewById(R.id.timeTextView)
        private val statusTextView: TextView = itemView.findViewById(R.id.statusTextView)
        private val temperatureTextView: TextView = itemView.findViewById(R.id.temperatureTextView)

        fun bind(item: HourlyForecastItem) {
            timeTextView.text = item.time
            statusTextView.text = item.description
            temperatureTextView.text =
                itemView.context.getString(R.string.temperature_value, item.temperatureCelsius)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<HourlyForecastItem>() {
        override fun areItemsTheSame(oldItem: HourlyForecastItem, newItem: HourlyForecastItem): Boolean {
            return oldItem.time == newItem.time
        }

        override fun areContentsTheSame(oldItem: HourlyForecastItem, newItem: HourlyForecastItem): Boolean {
            return oldItem == newItem
        }
    }
}
