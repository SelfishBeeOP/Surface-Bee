package com.agon.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Live weather from the free Open-Meteo API (no key needed).
 * The city is picked in Settings (Dhaka by default) and saved in
 * DataStore together with the last fetched weather, so the Weather
 * widget keeps showing the last saved data while offline.
 */
data class WeatherCity(val name: String, val latitude: Double, val longitude: Double)

object WeatherCities {
    val all = listOf(
        WeatherCity("Dhaka", 23.81, 90.41),
        WeatherCity("Chattogram", 22.36, 91.78),
        WeatherCity("Rajshahi", 24.37, 88.60),
        WeatherCity("Sylhet", 24.89, 91.87),
        WeatherCity("Khulna", 22.84, 89.54),
        WeatherCity("Barishal", 22.70, 90.35),
        WeatherCity("London", 51.50, -0.12),
        WeatherCity("New York", 40.71, -74.00),
        WeatherCity("Dubai", 25.20, 55.27)
    )

    val defaultCity: WeatherCity get() = all.first()

    fun byName(name: String): WeatherCity =
        all.firstOrNull { it.name == name } ?: defaultCity
}

data class WeatherNow(
    val city: String,
    val temperatureC: Double,
    val condition: String,
    val humidity: Int?,
    val windKph: Double?,
    val updatedAtMillis: Long
) {
    val temperatureLabel: String
        get() = String.format(Locale.US, "%.0f°", temperatureC)

    val updatedLabel: String
        get() = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(updatedAtMillis))
}

class WeatherRepository(private val preferences: BrowserPreferences) {

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) BeeBrowser/1.0"
        private const val TIMEOUT_MS = 10_000
        private const val FORECAST_URL =
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=%f&longitude=%f" +
                "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m" +
                "&timezone=auto"
    }

    /** Fetches live weather for [cityName] and saves it to the cache. */
    suspend fun refresh(cityName: String): WeatherNow = withContext(Dispatchers.IO) {
        val city = WeatherCities.byName(cityName)
        val url = String.format(
            Locale.US, FORECAST_URL, city.latitude, city.longitude
        )
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        try {
            val code = connection.responseCode
            require(code in 200..299) { "HTTP $code from Open-Meteo" }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val current = JSONObject(body).getJSONObject("current")
            val weather = WeatherNow(
                city = city.name,
                temperatureC = current.getDouble("temperature_2m"),
                condition = conditionForCode(current.getInt("weather_code")),
                humidity = if (current.has("relative_humidity_2m")) {
                    current.getInt("relative_humidity_2m")
                } else {
                    null
                },
                windKph = current.optDouble("wind_speed_10m").takeIf { it >= 0 },
                updatedAtMillis = System.currentTimeMillis()
            )
            preferences.saveWeatherCache(encodeWeather(weather))
            weather
        } finally {
            connection.disconnect()
        }
    }

    /** Last saved weather, for offline display. Null when never fetched. */
    suspend fun loadCached(): WeatherNow? {
        val cached = preferences.loadWeatherCache() ?: return null
        return runCatching { decodeWeather(cached) }.getOrNull()
    }

    private fun conditionForCode(code: Int): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mostly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm with hail"
        else -> "Cloudy"
    }

    private fun encodeWeather(weather: WeatherNow): String {
        val obj = JSONObject()
        obj.put("city", weather.city)
        obj.put("temperatureC", weather.temperatureC)
        obj.put("condition", weather.condition)
        obj.put("humidity", weather.humidity ?: -1)
        obj.put("windKph", weather.windKph ?: -1.0)
        obj.put("updatedAtMillis", weather.updatedAtMillis)
        return obj.toString()
    }

    private fun decodeWeather(json: String): WeatherNow {
        val obj = JSONObject(json)
        return WeatherNow(
            city = obj.getString("city"),
            temperatureC = obj.getDouble("temperatureC"),
            condition = obj.getString("condition"),
            humidity = obj.optInt("humidity", -1).takeIf { it >= 0 },
            windKph = obj.optDouble("windKph", -1.0).takeIf { it >= 0 },
            updatedAtMillis = obj.getLong("updatedAtMillis")
        )
    }
}
