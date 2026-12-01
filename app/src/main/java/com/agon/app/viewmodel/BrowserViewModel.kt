package com.agon.app.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.BookmarkItem
import com.agon.app.data.BrowserPreferences
import com.agon.app.data.DAppItem
import com.agon.app.data.GlassTint
import com.agon.app.data.HomeWidgetLayout
import com.agon.app.data.HomeWidgetSlot
import com.agon.app.data.HomeWidgetType
import com.agon.app.data.MarketQuote
import com.agon.app.data.MarketRepository
import com.agon.app.data.MockData
import com.agon.app.data.RecentVisitedItem
import com.agon.app.data.SearchEngine
import com.agon.app.data.SectionVisibility
import com.agon.app.data.SpeedDialItem
import com.agon.app.data.TabItem
import com.agon.app.data.ToolbarActionEnum
import com.agon.app.data.ToolbarGlassConfig
import com.agon.app.data.ToolbarPosition
import com.agon.app.data.ToolbarSize
import com.agon.app.data.WeatherNow
import com.agon.app.data.WeatherRepository
import com.agon.app.data.WebPageState
import com.agon.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLEncoder

/**
 * Single source of truth for the browser UI.
 *
 * Everything the user expects to survive a restart — Speed Dial,
 * Bookmarks, History, open Tabs, Search Engine, Theme Mode, section
 * visibility and the Home Canvas widget layout — is restored from
 * DataStore in [init] and saved back on every change. Market prices
 * and Weather are fetched live and cached, so offline the app shows
 * the last saved data with its saved time.
 */
class BrowserViewModel(
    application: Application,
    private val preferences: BrowserPreferences,
    private val marketRepository: MarketRepository,
    private val weatherRepository: WeatherRepository
) : AndroidViewModel(application) {

    private val defaultHomeUrl = "https://www.google.com"

    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    // Theme & Home Search State
    private val _themeMode = MutableStateFlow(ThemeMode.DARK)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Restore / offline state
    private val _isDataLoaded = MutableStateFlow(false)
    val isDataLoaded: StateFlow<Boolean> = _isDataLoaded.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    // Home Screen Lists
    private val _speedDials = MutableStateFlow(MockData.defaultSpeedDials)
    val speedDials: StateFlow<List<SpeedDialItem>> = _speedDials.asStateFlow()

    private val _frequentSites = MutableStateFlow(MockData.frequentSites)
    val frequentSites: StateFlow<List<SpeedDialItem>> = _frequentSites.asStateFlow()

    private val _bookmarks = MutableStateFlow(MockData.bookmarks)
    val bookmarks: StateFlow<List<BookmarkItem>> = _bookmarks.asStateFlow()

    private val _recents = MutableStateFlow(MockData.recents)
    val recents: StateFlow<List<RecentVisitedItem>> = _recents.asStateFlow()

    private val _dApps = MutableStateFlow(MockData.dApps)
    val dApps: StateFlow<List<DAppItem>> = _dApps.asStateFlow()

    private val _sectionVisibility = MutableStateFlow(SectionVisibility())
    val sectionVisibility: StateFlow<SectionVisibility> = _sectionVisibility.asStateFlow()

    // Home Canvas widget layout (Add / Remove / Hide / Show / reorder)
    private val _widgetLayout = MutableStateFlow(HomeWidgetLayout.defaults())
    val widgetLayout: StateFlow<List<HomeWidgetSlot>> = _widgetLayout.asStateFlow()

    // Live Market
    private val _marketQuotes = MutableStateFlow<List<MarketQuote>>(emptyList())
    val marketQuotes: StateFlow<List<MarketQuote>> = _marketQuotes.asStateFlow()

    private val _marketUpdatedAt = MutableStateFlow(0L)
    val marketUpdatedAt: StateFlow<Long> = _marketUpdatedAt.asStateFlow()

    private val _marketLoading = MutableStateFlow(false)
    val marketLoading: StateFlow<Boolean> = _marketLoading.asStateFlow()

    // Live Weather
    private val _weather = MutableStateFlow<WeatherNow?>(null)
    val weather: StateFlow<WeatherNow?> = _weather.asStateFlow()

    private val _weatherCity = MutableStateFlow("Dhaka")
    val weatherCity: StateFlow<String> = _weatherCity.asStateFlow()

    // Voice search: Home mic sets this, SearchScreen consumes it once.
    private val _voiceSearchRequested = MutableStateFlow(false)
    val voiceSearchRequested: StateFlow<Boolean> = _voiceSearchRequested.asStateFlow()

    // Tabs & Active Browser State
    private val _tabs = MutableStateFlow(MockData.initialTabs)
    val tabs: StateFlow<List<TabItem>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow(
        MockData.initialTabs.firstOrNull { it.isActive }?.id
            ?: MockData.initialTabs.firstOrNull()?.id
            ?: "t1"
    )

    private val _activeTabUrl = MutableStateFlow(
        MockData.initialTabs.firstOrNull { it.isActive }?.url ?: defaultHomeUrl
    )
    val activeTabUrl: StateFlow<String> = _activeTabUrl.asStateFlow()

    private val _activeTabTitle = MutableStateFlow(
        MockData.initialTabs.firstOrNull { it.isActive }?.title ?: "New Tab"
    )
    val activeTabTitle: StateFlow<String> = _activeTabTitle.asStateFlow()

    private val _searchEngine = MutableStateFlow(MockData.searchEngines.first())
    val searchEngine: StateFlow<SearchEngine> = _searchEngine.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _pageProgress = MutableStateFlow(0f)
    val pageProgress: StateFlow<Float> = _pageProgress.asStateFlow()

    private val _webPageState = MutableStateFlow(WebPageState.NORMAL)
    val webPageState: StateFlow<WebPageState> = _webPageState.asStateFlow()

    private val _isDesktopSite = MutableStateFlow(false)
    val isDesktopSite: StateFlow<Boolean> = _isDesktopSite.asStateFlow()

    private val _reloadTrigger = MutableStateFlow(0)
    val reloadTrigger: StateFlow<Int> = _reloadTrigger.asStateFlow()

    private val _backTrigger = MutableStateFlow(0)
    val backTrigger: StateFlow<Int> = _backTrigger.asStateFlow()

    private val _forwardTrigger = MutableStateFlow(0)
    val forwardTrigger: StateFlow<Int> = _forwardTrigger.asStateFlow()

    private val _isPrivacyShieldActive = MutableStateFlow(true)
    val isPrivacyShieldActive: StateFlow<Boolean> = _isPrivacyShieldActive.asStateFlow()

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked.asStateFlow()

    private val _tabCount = MutableStateFlow(MockData.initialTabs.size)
    val tabCount: StateFlow<Int> = _tabCount.asStateFlow()

    private val _toolbarConfig = MutableStateFlow(ToolbarGlassConfig())
    val toolbarConfig: StateFlow<ToolbarGlassConfig> = _toolbarConfig.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            val wasOffline = _isOffline.value
            _isOffline.value = false
            if (wasOffline) {
                // Back online: refresh live data quietly.
                viewModelScope.launch {
                    refreshMarketQuietly()
                    refreshWeatherQuietly()
                }
            }
        }

        override fun onLost(network: Network) {
            _isOffline.value = true
        }
    }

    init {
        _isOffline.value = connectivityManager.activeNetwork == null
        connectivityManager.registerDefaultNetworkCallback(networkCallback)
        viewModelScope.launch {
            restoreSavedData()
            _isDataLoaded.value = true
            if (_isOffline.value) {
                loadCachedMarketAndWeather()
            } else {
                refreshMarketQuietly()
                refreshWeatherQuietly()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }

    /** Restores everything saved in DataStore — the restart restore. */
    private suspend fun restoreSavedData() {
        _speedDials.value = preferences.loadSpeedDials()
        _bookmarks.value = preferences.loadBookmarks()
        _recents.value = preferences.loadHistory()
        _searchEngine.value = preferences.loadSearchEngine()
        _themeMode.value = preferences.loadThemeMode()
        _sectionVisibility.value = preferences.loadSectionVisibility()
        _widgetLayout.value = preferences.loadWidgetLayout()
        _weatherCity.value = preferences.loadWeatherCity()

        val savedTabs = preferences.loadTabs()
        if (savedTabs.isNotEmpty()) {
            val savedActiveId = preferences.loadActiveTabId()
            val active = savedTabs.firstOrNull { it.id == savedActiveId }
                ?: savedTabs.firstOrNull { it.isActive }
                ?: savedTabs.first()
            _tabs.value = savedTabs.map { it.copy(isActive = it.id == active.id) }
            _tabCount.value = savedTabs.size
            _activeTabId.value = active.id
            _activeTabUrl.value = active.url
            _activeTabTitle.value = active.title
            _isBookmarked.value = _bookmarks.value.any { it.url == active.url }
        }
    }

    private suspend fun loadCachedMarketAndWeather() {
        _marketQuotes.value = marketRepository.loadCachedQuotes()
        _marketUpdatedAt.value = marketRepository.lastUpdatedAtMillis()
        _weather.value = weatherRepository.loadCached()
    }

    // ---- Live Market & Weather ----

    fun refreshMarket() {
        viewModelScope.launch {
            if (_isOffline.value) {
                showToast("Offline — showing last saved prices")
                loadCachedMarketAndWeather()
                return@launch
            }
            _marketLoading.value = true
            runCatching { marketRepository.refreshQuotes() }
                .onSuccess { quotes ->
                    _marketQuotes.value = quotes
                    _marketUpdatedAt.value = System.currentTimeMillis()
                }
                .onFailure {
                    _marketQuotes.value = marketRepository.loadCachedQuotes()
                    _marketUpdatedAt.value = marketRepository.lastUpdatedAtMillis()
                    showToast("Live prices unavailable — showing last saved")
                }
            _marketLoading.value = false
        }
    }

    private suspend fun refreshMarketQuietly() {
        runCatching { marketRepository.refreshQuotes() }
            .onSuccess { quotes ->
                _marketQuotes.value = quotes
                _marketUpdatedAt.value = System.currentTimeMillis()
            }
            .onFailure {
                _marketQuotes.value = marketRepository.loadCachedQuotes()
                _marketUpdatedAt.value = marketRepository.lastUpdatedAtMillis()
            }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            if (_isOffline.value) {
                showToast("Offline — showing last saved weather")
                _weather.value = weatherRepository.loadCached()
                return@launch
            }
            runCatching { weatherRepository.refresh(_weatherCity.value) }
                .onSuccess { _weather.value = it }
                .onFailure {
                    _weather.value = weatherRepository.loadCached()
                    showToast("Weather unavailable — showing last saved")
                }
        }
    }

    private suspend fun refreshWeatherQuietly() {
        runCatching { weatherRepository.refresh(_weatherCity.value) }
            .onSuccess { _weather.value = it }
            .onFailure { _weather.value = weatherRepository.loadCached() }
    }

    fun setWeatherCity(cityName: String) {
        if (cityName == _weatherCity.value) return
        _weatherCity.value = cityName
        viewModelScope.launch {
            preferences.saveWeatherCity(cityName)
            refreshWeatherQuietly()
        }
    }

    // ---- Home Canvas widgets (Add / Remove / Hide / Show / reorder) ----

    fun setWidgetVisible(type: HomeWidgetType, visible: Boolean) {
        val updated = HomeWidgetLayout.setVisible(_widgetLayout.value, type, visible)
        _widgetLayout.value = updated
        viewModelScope.launch { preferences.saveWidgetLayout(updated) }
    }

    fun moveWidgetUp(type: HomeWidgetType) {
        val updated = HomeWidgetLayout.moveUp(_widgetLayout.value, type)
        _widgetLayout.value = updated
        viewModelScope.launch { preferences.saveWidgetLayout(updated) }
    }

    fun moveWidgetDown(type: HomeWidgetType) {
        val updated = HomeWidgetLayout.moveDown(_widgetLayout.value, type)
        _widgetLayout.value = updated
        viewModelScope.launch { preferences.saveWidgetLayout(updated) }
    }

    // ---- Voice search ----

    fun requestVoiceSearch() {
        _voiceSearchRequested.value = true
    }

    fun clearVoiceSearchRequest() {
        _voiceSearchRequested.value = false
    }

    // Home & Settings Actions
    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        viewModelScope.launch { preferences.saveThemeMode(mode) }
        showToast("Theme set to ${mode.name}")
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSection(key: String, show: Boolean) {
        _sectionVisibility.update { current ->
            when (key.lowercase()) {
                "speeddial", "speed_dial" -> current.copy(speedDial = show)
                "frequentsites", "frequent_sites" -> current.copy(frequentSites = show)
                "web3dapps", "web3_dapps" -> current.copy(web3DApps = show)
                "bookmarks" -> current.copy(bookmarks = show)
                "recentvisited", "recent_visited" -> current.copy(recentVisited = show)
                "quicknews", "quick_news" -> current.copy(quickNews = show)
                else -> current
            }
        }
        viewModelScope.launch { preferences.saveSectionVisibility(_sectionVisibility.value) }
    }

    fun addSpeedDial(title: String, url: String) {
        val cleanTitle = title.trim()
        val cleanUrl = url.trim()
        if (cleanTitle.isEmpty() || cleanUrl.isEmpty()) return

        val formattedUrl = if (cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
            cleanUrl
        } else {
            "https://$cleanUrl"
        }

        val newItem = SpeedDialItem(
            id = "dial_${System.currentTimeMillis()}",
            title = cleanTitle,
            url = formattedUrl,
            iconLetter = cleanTitle.first().uppercaseChar().toString(),
            badge = "Custom",
            color = GlassTint.EMERALD.color,
            category = "Custom"
        )
        _speedDials.update { it + newItem }
        viewModelScope.launch { preferences.saveSpeedDials(_speedDials.value) }
        showToast("Added $cleanTitle to Speed Dial")
    }

    fun removeSpeedDial(id: String) {
        _speedDials.update { list -> list.filterNot { it.id == id } }
        viewModelScope.launch { preferences.saveSpeedDials(_speedDials.value) }
        showToast("Speed Dial removed")
    }

    fun removeBookmark(id: String) {
        _bookmarks.update { list -> list.filterNot { it.id == id } }
        _isBookmarked.value = _bookmarks.value.any { it.url == _activeTabUrl.value }
        viewModelScope.launch { preferences.saveBookmarks(_bookmarks.value) }
        showToast("Bookmark removed")
    }

    fun clearHistory() {
        _recents.value = emptyList()
        viewModelScope.launch { preferences.saveHistory(emptyList()) }
        showToast("History cleared")
    }

    // WebView Lifecycle & Progress Callbacks
    fun onWebPageStarted() {
        _isLoading.value = true
        _pageProgress.value = 0.1f
        _webPageState.value = WebPageState.LOADING
    }

    fun onWebProgressChanged(progress: Int) {
        val normalized = (progress.coerceIn(0, 100)) / 100f
        _pageProgress.value = normalized
        _isLoading.value = progress < 100
    }

    fun onWebPageFinished(pageUrl: String, title: String?) {
        _isLoading.value = false
        _pageProgress.value = 1f
        _webPageState.value = WebPageState.NORMAL

        if (pageUrl.isNotBlank()) {
            _activeTabUrl.value = pageUrl
            _isBookmarked.value = _bookmarks.value.any { it.url == pageUrl }
            addRecentVisit(url = pageUrl, title = title ?: pageUrl)
        }
        if (!title.isNullOrBlank()) {
            _activeTabTitle.value = title
        }

        updateActiveTabMetadata(
            url = _activeTabUrl.value,
            title = _activeTabTitle.value
        )
    }

    fun onWebPageError() {
        _isLoading.value = false
        _pageProgress.value = 0f
        _webPageState.value = WebPageState.ERROR
    }

    // Navigation & Search Actions
    fun submitSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        _searchQuery.value = trimmed
        val targetUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("dapp://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> _searchEngine.value.searchUrl + URLEncoder.encode(trimmed, "UTF-8")
        }

        _activeTabUrl.value = targetUrl
        _activeTabTitle.value = trimmed
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarks.value.any { it.url == targetUrl }
        updateActiveTabMetadata(url = targetUrl, title = trimmed)
        _reloadTrigger.update { it + 1 }
    }

    fun setSearchEngine(engine: SearchEngine) {
        _searchEngine.value = engine
        viewModelScope.launch { preferences.saveSearchEngine(engine) }
    }

    fun reloadPage() {
        _webPageState.value = WebPageState.NORMAL
        _reloadTrigger.update { it + 1 }
    }

    fun goBack() {
        _backTrigger.update { it + 1 }
    }

    fun goForward() {
        _forwardTrigger.update { it + 1 }
    }

    fun toggleDesktopSite() {
        _isDesktopSite.update { !it }
        _reloadTrigger.update { it + 1 }
        showToast(
            if (_isDesktopSite.value) "Desktop site enabled" else "Mobile site enabled"
        )
    }

    fun togglePrivacyShield() {
        _isPrivacyShieldActive.update { !it }
        showToast(
            if (_isPrivacyShieldActive.value) "Privacy Shield active" else "Privacy Shield paused"
        )
    }

    fun setPageState(state: WebPageState) {
        _webPageState.value = state
    }

    fun toggleBookmarkActivePage() {
        val currentUrl = _activeTabUrl.value
        val currentTitle = _activeTabTitle.value.ifBlank { currentUrl }
        if (currentUrl.isBlank()) return

        val existing = _bookmarks.value.find { it.url == currentUrl }
        if (existing != null) {
            _bookmarks.update { list -> list.filterNot { it.url == currentUrl } }
            _isBookmarked.value = false
            showToast("Removed bookmark")
        } else {
            val newBookmark = BookmarkItem(
                id = "bm_${System.currentTimeMillis()}",
                title = currentTitle,
                url = currentUrl,
                time = "Just now",
                folder = "General"
            )
            _bookmarks.update { list -> listOf(newBookmark) + list }
            _isBookmarked.value = true
            showToast("Bookmarked page")
        }
        viewModelScope.launch { preferences.saveBookmarks(_bookmarks.value) }
    }

    // Tab Management
    fun addNewTab(url: String = defaultHomeUrl, title: String = "New Tab") {
        val newId = "tab_${System.currentTimeMillis()}"
        val letter = title.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "B"
        val newTab = TabItem(
            id = newId,
            title = title,
            url = url,
            faviconLetter = letter,
            previewColor = GlassTint.EMERALD.color,
            isActive = true
        )
        _tabs.update { list -> list.map { it.copy(isActive = false) } + newTab }
        _tabCount.value = _tabs.value.size
        _activeTabId.value = newId
        _activeTabUrl.value = url
        _activeTabTitle.value = title
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarks.value.any { it.url == url }
        saveTabs()
    }

    fun openTab(tabId: String) {
        val target = _tabs.value.find { it.id == tabId } ?: return
        _tabs.update { list -> list.map { it.copy(isActive = it.id == tabId) } }
        _activeTabId.value = target.id
        _activeTabUrl.value = target.url
        _activeTabTitle.value = target.title
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarks.value.any { it.url == target.url }
        saveTabs()
    }

    fun closeTab(tabId: String) {
        val currentList = _tabs.value
        if (currentList.size <= 1) {
            val resetTab = currentList.first().copy(
                title = "New Tab",
                url = defaultHomeUrl,
                faviconLetter = "N",
                isActive = true
            )
            _tabs.value = listOf(resetTab)
            _tabCount.value = 1
            _activeTabId.value = resetTab.id
            _activeTabUrl.value = defaultHomeUrl
            _activeTabTitle.value = "New Tab"
            saveTabs()
            return
        }

        val remaining = currentList.filterNot { it.id == tabId }
        _tabs.value = remaining
        _tabCount.value = remaining.size

        if (_activeTabId.value == tabId) {
            val nextTab = remaining.last()
            openTab(nextTab.id)
        } else {
            saveTabs()
        }
    }

    private fun saveTabs() {
        val tabs = _tabs.value
        val activeId = _activeTabId.value
        viewModelScope.launch {
            preferences.saveTabs(tabs)
            preferences.saveActiveTabId(activeId)
        }
    }

    // Toolbar Customization
    fun setToolbarPosition(position: ToolbarPosition) {
        _toolbarConfig.update { it.copy(position = position) }
    }

    fun setToolbarOpacity(opacity: Float) {
        _toolbarConfig.update { it.copy(opacity = opacity.coerceIn(0f, 1f)) }
    }

    fun setToolbarBlur(blur: Float) {
        _toolbarConfig.update { it.copy(blurIntensity = blur.coerceIn(0f, 1f)) }
    }

    fun setToolbarTint(tint: GlassTint) {
        _toolbarConfig.update { it.copy(glassTint = tint) }
    }

    fun setToolbarCornerRadius(cornerRadius: Int) {
        _toolbarConfig.update { it.copy(cornerRadius = cornerRadius.coerceIn(0, 64)) }
    }

    fun setToolbarSize(size: ToolbarSize) {
        _toolbarConfig.update { it.copy(toolbarSize = size) }
    }

    fun setToolbarIconSpacing(spacing: Int) {
        _toolbarConfig.update { it.copy(iconSpacing = spacing.coerceIn(0, 32)) }
    }

    fun moveActionLeft(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            val list = config.activeActions.toMutableList()
            val index = list.indexOf(action)
            if (index > 0) {
                val temp = list[index - 1]
                list[index - 1] = list[index]
                list[index] = temp
            }
            config.copy(activeActions = list)
        }
    }

    fun moveActionRight(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            val list = config.activeActions.toMutableList()
            val index = list.indexOf(action)
            if (index in 0 until list.lastIndex) {
                val temp = list[index + 1]
                list[index + 1] = list[index]
                list[index] = temp
            }
            config.copy(activeActions = list)
        }
    }

    fun addActionToToolbar(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            if (config.activeActions.contains(action)) config
            else config.copy(activeActions = config.activeActions + action)
        }
    }

    fun removeActionFromToolbar(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            config.copy(activeActions = config.activeActions.filterNot { it == action })
        }
    }

    fun resetToolbarToDefaults() {
        _toolbarConfig.value = ToolbarGlassConfig()
    }

    // Toast Helpers
    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun updateActiveTabMetadata(url: String, title: String) {
        val activeId = _activeTabId.value
        val letter = title.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "B"
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == activeId) {
                    tab.copy(url = url, title = title, faviconLetter = letter)
                } else {
                    tab
                }
            }
        }
        saveTabs()
    }

    private fun addRecentVisit(url: String, title: String) {
        val letter = title.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "W"
        val item = RecentVisitedItem(
            id = "rec_${System.currentTimeMillis()}",
            title = title,
            url = url,
            timestamp = "Just now",
            faviconText = letter
        )
        _recents.update { current ->
            listOf(item) + current.filterNot { it.url == url }.take(19)
        }
        viewModelScope.launch { preferences.saveHistory(_recents.value) }
    }
}
