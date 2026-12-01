package com.agon.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.agon.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * BeeBrowser persistent storage.
 *
 * Everything the user expects to survive an app restart lives here in
 * DataStore (Preferences): Speed Dial, Bookmarks, History, open Tabs,
 * the selected Search Engine, the Theme Mode, the Home Canvas widget
 * layout, the last live Market prices and the last Weather data — so the
 * app can show the last saved data while offline and restore it all
 * when it starts again.
 *
 * Lists are stored as JSON strings through [BrowserDataSerializer].
 */
val Context.beeBrowserDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bee_browser_prefs"
)

class BrowserPreferences(private val context: Context) {

    private val dataStore = context.beeBrowserDataStore

    companion object {
        private val KEY_SPEED_DIALS = stringPreferencesKey("speed_dials")
        private val KEY_BOOKMARKS = stringPreferencesKey("bookmarks")
        private val KEY_HISTORY = stringPreferencesKey("history")
        private val KEY_TABS = stringPreferencesKey("tabs")
        private val KEY_ACTIVE_TAB_ID = stringPreferencesKey("active_tab_id")
        private val KEY_SEARCH_ENGINE = stringPreferencesKey("search_engine")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_SECTION_VISIBILITY = stringPreferencesKey("section_visibility")
        private val KEY_WIDGET_LAYOUT = stringPreferencesKey("widget_layout")
        private val KEY_MARKET_CACHE = stringPreferencesKey("market_cache")
        private val KEY_MARKET_UPDATED_AT = stringPreferencesKey("market_updated_at")
        private val KEY_WEATHER_CITY = stringPreferencesKey("weather_city")
        private val KEY_WEATHER_CACHE = stringPreferencesKey("weather_cache")
    }

    // ---- Flows (live) ----

    val speedDialsFlow: Flow<List<SpeedDialItem>> = dataStore.data.map { prefs ->
        prefs[KEY_SPEED_DIALS]?.let { BrowserDataSerializer.decodeSpeedDials(it) }
            ?: MockData.defaultSpeedDials
    }

    val bookmarksFlow: Flow<List<BookmarkItem>> = dataStore.data.map { prefs ->
        prefs[KEY_BOOKMARKS]?.let { BrowserDataSerializer.decodeBookmarks(it) }
            ?: MockData.bookmarks
    }

    val historyFlow: Flow<List<RecentVisitedItem>> = dataStore.data.map { prefs ->
        prefs[KEY_HISTORY]?.let { BrowserDataSerializer.decodeHistory(it) }
            ?: MockData.recents
    }

    val tabsFlow: Flow<List<TabItem>> = dataStore.data.map { prefs ->
        prefs[KEY_TABS]?.let { BrowserDataSerializer.decodeTabs(it) }
            ?: MockData.initialTabs
    }

    val activeTabIdFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_TAB_ID]
    }

    val searchEngineFlow: Flow<SearchEngine> = dataStore.data.map { prefs ->
        prefs[KEY_SEARCH_ENGINE]?.let { BrowserDataSerializer.decodeSearchEngine(it) }
            ?: MockData.searchEngines.first()
    }

    val themeModeFlow: Flow<ThemeMode> = dataStore.data.map { prefs ->
        prefs[KEY_THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.DARK
    }

    val sectionVisibilityFlow: Flow<SectionVisibility> = dataStore.data.map { prefs ->
        prefs[KEY_SECTION_VISIBILITY]?.let { BrowserDataSerializer.decodeSectionVisibility(it) }
            ?: SectionVisibility()
    }

    val widgetLayoutFlow: Flow<List<HomeWidgetSlot>> = dataStore.data.map { prefs ->
        prefs[KEY_WIDGET_LAYOUT]?.let { HomeWidgetLayout.decode(it) }
            ?: HomeWidgetLayout.defaults()
    }

    val marketCacheFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_MARKET_CACHE]
    }

    val marketUpdatedAtFlow: Flow<Long> = dataStore.data.map { prefs ->
        prefs[KEY_MARKET_UPDATED_AT]?.toLongOrNull() ?: 0L
    }

    val weatherCityFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_WEATHER_CITY] ?: WeatherCities.defaultCity.name
    }

    val weatherCacheFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_WEATHER_CACHE]
    }

    // ---- One-shot reads (used on startup restore) ----

    suspend fun loadSpeedDials(): List<SpeedDialItem> = speedDialsFlow.first()
    suspend fun loadBookmarks(): List<BookmarkItem> = bookmarksFlow.first()
    suspend fun loadHistory(): List<RecentVisitedItem> = historyFlow.first()
    suspend fun loadTabs(): List<TabItem> = tabsFlow.first()
    suspend fun loadActiveTabId(): String? = activeTabIdFlow.first()
    suspend fun loadSearchEngine(): SearchEngine = searchEngineFlow.first()
    suspend fun loadThemeMode(): ThemeMode = themeModeFlow.first()
    suspend fun loadSectionVisibility(): SectionVisibility = sectionVisibilityFlow.first()
    suspend fun loadWidgetLayout(): List<HomeWidgetSlot> = widgetLayoutFlow.first()
    suspend fun loadMarketCache(): String? = marketCacheFlow.first()
    suspend fun loadMarketUpdatedAt(): Long = marketUpdatedAtFlow.first()
    suspend fun loadWeatherCity(): String = weatherCityFlow.first()
    suspend fun loadWeatherCache(): String? = weatherCacheFlow.first()

    // ---- Writes ----

    suspend fun saveSpeedDials(items: List<SpeedDialItem>) {
        dataStore.edit { prefs ->
            prefs[KEY_SPEED_DIALS] = BrowserDataSerializer.encodeSpeedDials(items)
        }
    }

    suspend fun saveBookmarks(items: List<BookmarkItem>) {
        dataStore.edit { prefs ->
            prefs[KEY_BOOKMARKS] = BrowserDataSerializer.encodeBookmarks(items)
        }
    }

    suspend fun saveHistory(items: List<RecentVisitedItem>) {
        dataStore.edit { prefs ->
            prefs[KEY_HISTORY] = BrowserDataSerializer.encodeHistory(items)
        }
    }

    suspend fun saveTabs(items: List<TabItem>) {
        dataStore.edit { prefs ->
            prefs[KEY_TABS] = BrowserDataSerializer.encodeTabs(items)
        }
    }

    suspend fun saveActiveTabId(id: String) {
        dataStore.edit { prefs -> prefs[KEY_ACTIVE_TAB_ID] = id }
    }

    suspend fun saveSearchEngine(engine: SearchEngine) {
        dataStore.edit { prefs ->
            prefs[KEY_SEARCH_ENGINE] = BrowserDataSerializer.encodeSearchEngine(engine)
        }
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs -> prefs[KEY_THEME_MODE] = mode.name }
    }

    suspend fun saveSectionVisibility(visibility: SectionVisibility) {
        dataStore.edit { prefs ->
            prefs[KEY_SECTION_VISIBILITY] =
                BrowserDataSerializer.encodeSectionVisibility(visibility)
        }
    }

    suspend fun saveWidgetLayout(slots: List<HomeWidgetSlot>) {
        dataStore.edit { prefs ->
            prefs[KEY_WIDGET_LAYOUT] = HomeWidgetLayout.encode(slots)
        }
    }

    suspend fun saveMarketCache(json: String, updatedAtMillis: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_MARKET_CACHE] = json
            prefs[KEY_MARKET_UPDATED_AT] = updatedAtMillis.toString()
        }
    }

    suspend fun saveWeatherCity(cityName: String) {
        dataStore.edit { prefs -> prefs[KEY_WEATHER_CITY] = cityName }
    }

    suspend fun saveWeatherCache(json: String) {
        dataStore.edit { prefs -> prefs[KEY_WEATHER_CACHE] = json }
    }
}
