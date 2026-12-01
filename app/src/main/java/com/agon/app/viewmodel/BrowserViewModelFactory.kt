package com.agon.app.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.agon.app.data.BrowserPreferences
import com.agon.app.data.MarketRepository
import com.agon.app.data.WeatherRepository

/**
 * Builds [BrowserViewModel] with its DataStore and live-data repositories.
 * Created once in MainActivity and shared by every screen.
 */
class BrowserViewModelFactory(
    private val application: Application,
    private val preferences: BrowserPreferences,
    private val marketRepository: MarketRepository,
    private val weatherRepository: WeatherRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BrowserViewModel::class.java)) {
            return BrowserViewModel(
                application = application,
                preferences = preferences,
                marketRepository = marketRepository,
                weatherRepository = weatherRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
