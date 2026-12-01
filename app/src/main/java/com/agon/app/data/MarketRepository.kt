package com.agon.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Live market prices — no fake data.
 *
 * Crypto (BTC, ETH) comes from the free CoinGecko public API (no key),
 * stocks (NVDA, AAPL) from the free Stooq daily history CSV (no key).
 * Every successful refresh is cached in DataStore, so while offline the
 * Home screen shows the last saved prices with the saved time instead
 * of inventing numbers.
 */
data class MarketQuote(
    val symbol: String,
    val name: String,
    val priceLabel: String,
    val changeLabel: String,
    val isPositive: Boolean,
    /** Sparkline points normalised to 0..1. */
    val points: List<Float>,
    val tradingViewUrl: String
)

class MarketRepository(private val preferences: BrowserPreferences) {

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) BeeBrowser/1.0"
        private const val TIMEOUT_MS = 10_000
        private const val CRYPTO_PRICE_URL =
            "https://api.coingecko.com/api/v3/simple/price" +
                "?ids=bitcoin,ethereum&vs_currencies=usd&include_24hr_change=true"
        private const val CRYPTO_CHART_URL =
            "https://api.coingecko.com/api/v3/coins/%s/market_chart?vs_currency=usd&days=7"
        private const val STOOQ_HISTORY_URL =
            "https://stooq.com/q/d/l/?s=%s&i=d"

        private val cryptoDefs = listOf(
            Triple("bitcoin", "BTC", "Bitcoin"),
            Triple("ethereum", "ETH", "Ethereum")
        )
        private val stockDefs = listOf(
            Triple("nvda.us", "NVDA", "NVIDIA"),
            Triple("aapl.us", "AAPL", "Apple")
        )
    }

    /** Fetches live prices and saves them to the cache. Throws on failure. */
    suspend fun refreshQuotes(): List<MarketQuote> = withContext(Dispatchers.IO) {
        val quotes = ArrayList<MarketQuote>()
        for ((coinId, symbol, name) in cryptoDefs) {
            quotes += fetchCrypto(coinId, symbol, name)
        }
        for ((stooqSymbol, symbol, name) in stockDefs) {
            quotes += fetchStock(stooqSymbol, symbol, name)
        }
        preferences.saveMarketCache(encodeQuotes(quotes), System.currentTimeMillis())
        quotes
    }

    /** Last saved prices, for offline display. Empty when nothing was ever saved. */
    suspend fun loadCachedQuotes(): List<MarketQuote> {
        val cached = preferences.loadMarketCache() ?: return emptyList()
        return runCatching { decodeQuotes(cached) }.getOrDefault(emptyList())
    }

    suspend fun lastUpdatedAtMillis(): Long = preferences.loadMarketUpdatedAt()

    // ---- Crypto (CoinGecko) ----

    private fun fetchCrypto(coinId: String, symbol: String, name: String): MarketQuote {
        val priceJson = JSONObject(httpGet(CRYPTO_PRICE_URL))
        val coin = priceJson.getJSONObject(coinId)
        val price = coin.getDouble("usd")
        val change = coin.optDouble("usd_24h_change", 0.0)

        val chartJson = JSONObject(
            httpGet(String.format(Locale.US, CRYPTO_CHART_URL, coinId))
        )
        val prices = chartJson.getJSONArray("prices")
        val closes = ArrayList<Double>()
        val step = (prices.length() / 7).coerceAtLeast(1)
        var i = 0
        while (i < prices.length()) {
            closes += prices.getJSONArray(i).getDouble(1)
            i += step
        }
        if (closes.isEmpty() || closes.last() != price) closes += price

        return MarketQuote(
            symbol = symbol,
            name = name,
            priceLabel = formatPrice(price),
            changeLabel = formatChange(change),
            isPositive = change >= 0.0,
            points = normalize(closes),
            tradingViewUrl = "https://www.tradingview.com/symbols/${symbol}USDT/"
        )
    }

    // ---- Stocks (Stooq daily history) ----

    private fun fetchStock(stooqSymbol: String, symbol: String, name: String): MarketQuote {
        val csv = httpGet(String.format(Locale.US, STOOQ_HISTORY_URL, stooqSymbol))
        val lines = csv.lines().filter { it.isNotBlank() }.drop(1) // drop header
        require(lines.size >= 2) { "Not enough history for $symbol" }
        // Stooq daily CSV is oldest-first: Date,Open,High,Low,Close,Volume
        val closes = lines.takeLast(7).map { line ->
            line.split(",")[4].toDouble()
        }
        val last = closes.last()
        val previous = closes[closes.size - 2]
        val change = (last - previous) / previous * 100.0

        return MarketQuote(
            symbol = symbol,
            name = name,
            priceLabel = formatPrice(last),
            changeLabel = formatChange(change),
            isPositive = change >= 0.0,
            points = normalize(closes),
            tradingViewUrl = "https://www.tradingview.com/symbols/NASDAQ-$symbol/"
        )
    }

    // ---- Helpers ----

    private fun httpGet(urlString: String): String {
        val connection = URL(urlString).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Accept", "application/json, text/csv, */*")
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        try {
            val code = connection.responseCode
            require(code in 200..299) { "HTTP $code from $urlString" }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun formatPrice(price: Double): String =
        "$" + String.format(Locale.US, "%,.2f", price)

    private fun formatChange(change: Double): String {
        val sign = if (change >= 0.0) "+" else ""
        return sign + String.format(Locale.US, "%.2f%%", change)
    }

    private fun normalize(values: List<Double>): List<Float> {
        if (values.isEmpty()) return listOf(0.5f)
        val min = values.minOrNull() ?: 0.0
        val max = values.maxOrNull() ?: 0.0
        if (max - min < 0.000001) return values.map { 0.5f }
        return values.map { ((it - min) / (max - min)).toFloat().coerceIn(0.05f, 0.95f) }
    }

    // ---- Cache encode / decode ----

    private fun encodeQuotes(quotes: List<MarketQuote>): String {
        val array = JSONArray()
        for (q in quotes) {
            val obj = JSONObject()
            obj.put("symbol", q.symbol)
            obj.put("name", q.name)
            obj.put("priceLabel", q.priceLabel)
            obj.put("changeLabel", q.changeLabel)
            obj.put("isPositive", q.isPositive)
            val points = JSONArray()
            q.points.forEach { points.put(it.toDouble()) }
            obj.put("points", points)
            obj.put("tradingViewUrl", q.tradingViewUrl)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeQuotes(json: String): List<MarketQuote> {
        val array = JSONArray(json)
        val out = ArrayList<MarketQuote>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val pointsJson = obj.getJSONArray("points")
            val points = ArrayList<Float>()
            for (j in 0 until pointsJson.length()) {
                points += pointsJson.getDouble(j).toFloat()
            }
            out += MarketQuote(
                symbol = obj.getString("symbol"),
                name = obj.getString("name"),
                priceLabel = obj.getString("priceLabel"),
                changeLabel = obj.getString("changeLabel"),
                isPositive = obj.getBoolean("isPositive"),
                points = points,
                tradingViewUrl = obj.getString("tradingViewUrl")
            )
        }
        return out
    }
}
