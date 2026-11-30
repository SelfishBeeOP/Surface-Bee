
package com.agon.app.viewmodel

import android.app.Application
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.BookmarkItem
import com.agon.app.data.BrowserDataSerializer
import com.agon.app.data.DAppItem
import com.agon.app.data.GlassTint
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
import com.agon.app.data.WebPageState
import com.agon.app.ui.theme.ThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val Application.dataStore by preferencesDataStore(name = "bee_browser_prefs")

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val THEME_KEY = stringPreferencesKey("theme_mode")
    private val TOOLBAR_POS_KEY = stringPreferencesKey("toolbar_pos")
    private val TOOLBAR_OPACITY_KEY = floatPreferencesKey("toolbar_opacity")
    private val TOOLBAR_BLUR_KEY = floatPreferencesKey("toolbar_blur")
    private val TOOLBAR_TINT_KEY = stringPreferencesKey("toolbar_tint")
    private val TOOLBAR_RADIUS_KEY = intPreferencesKey("toolbar_radius")
    private val TOOLBAR_SIZE_KEY = stringPreferencesKey("toolbar_size")
    private val TOOLBAR_SPACING_KEY = intPreferencesKey("toolbar_spacing")
    private val TOOLBAR_ACTIONS_KEY = stringPreferencesKey("toolbar_actions")

    private val SPEED_DIALS_KEY = stringPreferencesKey("saved_speed_dials")
    private val BOOKMARKS_KEY = stringPreferencesKey("saved_bookmarks")
    private val HISTORY_KEY = stringPreferencesKey("browsing_history")
    private val TABS_KEY = stringPreferencesKey("open_tabs")
    private val SEARCH_ENGINE_KEY = stringPreferencesKey("selected_search_engine")
    private val SECTION_VISIBILITY_KEY = stringPreferencesKey("section_visibility")

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _toolbarConfig = MutableStateFlow(ToolbarGlassConfig())
    val toolbarConfig: StateFlow<ToolbarGlassConfig> = _toolbarConfig.asStateFlow()

    private val _searchEngine = MutableStateFlow(MockData.searchEngines.first())
    val searchEngine: StateFlow<SearchEngine> = _searchEngine.asStateFlow()

    private val _searchQuery = MutableStateFlow("https://app.uniswap.org")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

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

    private val _tabs = MutableStateFlow(MockData.initialTabs)
    val tabs: StateFlow<List<TabItem>> = _tabs.asStateFlow()

    private val _tabCount = MutableStateFlow(MockData.initialTabs.size)
    val tabCount: StateFlow<Int> = _tabCount.asStateFlow()

    private val _activeTabTitle = MutableStateFlow("Uniswap V3 DEX")
    val activeTabTitle: StateFlow<String> = _activeTabTitle.asStateFlow()

    private val _activeTabUrl = MutableStateFlow("https://app.uniswap.org")
    val activeTabUrl: StateFlow<String> = _activeTabUrl.asStateFlow()

    private val _webPageState = MutableStateFlow(WebPageState.NORMAL)
    val webPageState: StateFlow<WebPageState> = _webPageState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _pageProgress = MutableStateFlow(1.0f)
    val pageProgress: StateFlow<Float> = _pageProgress.asStateFlow()

    private val _reloadTrigger = MutableStateFlow(0)
    val reloadTrigger: StateFlow<Int> = _reloadTrigger.asStateFlow()

    private val _backTrigger = MutableStateFlow(0)
    val backTrigger: StateFlow<Int> = _backTrigger.asStateFlow()

    private val _forwardTrigger = MutableStateFlow(0)
    val forwardTrigger: StateFlow<Int> = _forwardTrigger.asStateFlow()

    private val _isDesktopSite = MutableStateFlow(false)
    val isDesktopSite: StateFlow<Boolean> = _isDesktopSite.asStateFlow()

    private val _isPrivacyShieldActive = MutableStateFlow(true)
    val isPrivacyShieldActive: StateFlow<Boolean> = _isPrivacyShieldActive.asStateFlow()

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            getApplication<Application>().dataStore.data.collect { prefs ->

                val modeStr = prefs[THEME_KEY] ?: ThemeMode.SYSTEM.name

                _themeMode.value = try {
                    ThemeMode.valueOf(modeStr)
                } catch (e: Exception) {
                    ThemeMode.SYSTEM
                }

                val pos = try {
                    ToolbarPosition.valueOf(prefs[TOOLBAR_POS_KEY] ?: "BOTTOM")
                } catch (e: Exception) {
                    ToolbarPosition.BOTTOM
                }

                val opacity = prefs[TOOLBAR_OPACITY_KEY] ?: 0.85f
                val blur = prefs[TOOLBAR_BLUR_KEY] ?: 0.8f

                val tint = try {
                    GlassTint.valueOf(prefs[TOOLBAR_TINT_KEY] ?: "ELECTRIC_BLUE")
                } catch (e: Exception) {
                    GlassTint.ELECTRIC_BLUE
                }

                val radius = prefs[TOOLBAR_RADIUS_KEY] ?: 32

                val size = try {
                    ToolbarSize.valueOf(prefs[TOOLBAR_SIZE_KEY] ?: "NORMAL")
                } catch (e: Exception) {
                    ToolbarSize.NORMAL
                }

                val spacing = prefs[TOOLBAR_SPACING_KEY] ?: 8
                val actionsStr = prefs[TOOLBAR_ACTIONS_KEY]

                val actions = if (!actionsStr.isNullOrEmpty()) {
                    actionsStr.split(",").mapNotNull { name ->
                        try {
                            ToolbarActionEnum.valueOf(name)
                        } catch (e: Exception) {
                            null
                        }
                    }
                } else {
                    ToolbarGlassConfig().activeActions
                }

                _toolbarConfig.value = ToolbarGlassConfig(
                    position = pos,
                    opacity = opacity,
                    blurIntensity = blur,
                    glassTint = tint,
                    cornerRadius = radius,
                    toolbarSize = size,
                    iconSpacing = spacing,
                    activeActions = if (actions.isNotEmpty()) {
                        actions
                    } else {
                        ToolbarGlassConfig().activeActions
                    }
                )

                prefs[SPEED_DIALS_KEY]?.let {
                    _speedDials.value = BrowserDataSerializer.decodeSpeedDials(it)
                }

                prefs[BOOKMARKS_KEY]?.let {
                    _bookmarks.value = BrowserDataSerializer.decodeBookmarks(it)
                }

                prefs[HISTORY_KEY]?.let {
                    _recents.value = BrowserDataSerializer.decodeHistory(it)
                }

                prefs[SEARCH_ENGINE_KEY]?.let {
                    BrowserDataSerializer.decodeSearchEngine(it)?.let { engine ->
                        _searchEngine.value = engine
                    }
                }

                prefs[SECTION_VISIBILITY_KEY]?.let {
                    _sectionVisibility.value =
                        BrowserDataSerializer.decodeSectionVisibility(it)
                }

                prefs[TABS_KEY]?.let {
                    val restored = BrowserDataSerializer.decodeTabs(it)

                    if (restored.isNotEmpty()) {
                        val active = restored.firstOrNull { tab -> tab.isActive }
                            ?: restored.first()

                        _tabs.value = restored.map { tab ->
                            tab.copy(isActive = tab.id == active.id)
                        }

                        _tabCount.value = restored.size
                        _activeTabUrl.value = active.url
                        _activeTabTitle.value = active.title
                        _searchQuery.value = active.url

                        _webPageState.value = if (active.url.isBlank()) {
                            WebPageState.EMPTY
                        } else {
                            WebPageState.NORMAL
                        }

                        checkIfBookmarked(active.url)
                    }
                }
            }
        }
    }

    private fun persistBrowserData() {
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[SPEED_DIALS_KEY] =
                    BrowserDataSerializer.encodeSpeedDials(_speedDials.value)

                prefs[BOOKMARKS_KEY] =
                    BrowserDataSerializer.encodeBookmarks(_bookmarks.value)

                prefs[HISTORY_KEY] =
                    BrowserDataSerializer.encodeHistory(_recents.value)

                prefs[TABS_KEY] =
                    BrowserDataSerializer.encodeTabs(_tabs.value)

                prefs[SEARCH_ENGINE_KEY] =
                    BrowserDataSerializer.encodeSearchEngine(_searchEngine.value)

                prefs[SECTION_VISIBILITY_KEY] =
                    BrowserDataSerializer.encodeSectionVisibility(
                        _sectionVisibility.value
                    )
            }
        }
    }

    private fun saveToolbarConfig(config: ToolbarGlassConfig) {
        _toolbarConfig.value = config

        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[TOOLBAR_POS_KEY] = config.position.name
                prefs[TOOLBAR_OPACITY_KEY] = config.opacity
                prefs[TOOLBAR_BLUR_KEY] = config.blurIntensity
                prefs[TOOLBAR_TINT_KEY] = config.glassTint.name
                prefs[TOOLBAR_RADIUS_KEY] = config.cornerRadius
                prefs[TOOLBAR_SIZE_KEY] = config.toolbarSize.name
                prefs[TOOLBAR_SPACING_KEY] = config.iconSpacing
                prefs[TOOLBAR_ACTIONS_KEY] =
                    config.activeActions.joinToString(",") { it.name }
            }
        }
    }

    fun setToolbarPosition(pos: ToolbarPosition) {
        saveToolbarConfig(_toolbarConfig.value.copy(position = pos))
        showToast("Toolbar moved to ${pos.name}")
    }

    fun setToolbarOpacity(opacity: Float) {
        saveToolbarConfig(_toolbarConfig.value.copy(opacity = opacity))
    }

    fun setToolbarBlur(blur: Float) {
        saveToolbarConfig(_toolbarConfig.value.copy(blurIntensity = blur))
    }

    fun setToolbarTint(tint: GlassTint) {
        saveToolbarConfig(_toolbarConfig.value.copy(glassTint = tint))
        showToast("Glass tint: ${tint.displayName}")
    }

    fun setToolbarCornerRadius(radius: Int) {
        saveToolbarConfig(_toolbarConfig.value.copy(cornerRadius = radius))
    }

    fun setToolbarSize(size: ToolbarSize) {
        saveToolbarConfig(_toolbarConfig.value.copy(toolbarSize = size))
    }

    fun setToolbarIconSpacing(spacing: Int) {
        saveToolbarConfig(_toolbarConfig.value.copy(iconSpacing = spacing))
    }

    fun moveActionLeft(action: ToolbarActionEnum) {
        val current = _toolbarConfig.value.activeActions.toMutableList()
        val index = current.indexOf(action)

        if (index > 0) {
            val item = current.removeAt(index)
            current.add(index - 1, item)
            saveToolbarConfig(_toolbarConfig.value.copy(activeActions = current))
        }
    }

    fun moveActionRight(action: ToolbarActionEnum) {
        val current = _toolbarConfig.value.activeActions.toMutableList()
        val index = current.indexOf(action)

        if (index >= 0 && index < current.size - 1) {
            val item = current.removeAt(index)
            current.add(index + 1, item)
            saveToolbarConfig(_toolbarConfig.value.copy(activeActions = current))
        }
    }

    fun addActionToToolbar(action: ToolbarActionEnum) {
        if (!_toolbarConfig.value.activeActions.contains(action)) {
            val updated = _toolbarConfig.value.activeActions + action
            saveToolbarConfig(_toolbarConfig.value.copy(activeActions = updated))
            showToast("Added ${action.displayName}")
        }
    }

    fun removeActionFromToolbar(action: ToolbarActionEnum) {
        if (_toolbarConfig.value.activeActions.size <= 2) {
            showToast("Minimum 2 actions required on toolbar")
            return
        }

        val updated = _toolbarConfig.value.activeActions.filterNot { it == action }
        saveToolbarConfig(_toolbarConfig.value.copy(activeActions = updated))
        showToast("Removed ${action.displayName}")
    }

    fun resetToolbarToDefaults() {
        saveToolbarConfig(ToolbarGlassConfig())
        showToast("Toolbar reset to defaults")
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode

        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[THEME_KEY] = mode.name
            }
        }
    }

    fun setSearchEngine(engine: SearchEngine) {
        _searchEngine.value = engine
        persistBrowserData()
        showToast("Search engine set to ${engine.name}")
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun submitSearch(query: String = _searchQuery.value) {
        if (query.isBlank()) return

        val finalUrl = if (
            query.startsWith("http://") || query.startsWith("https://")
        ) {
            query
        } else if (query.contains(".") && !query.contains(" ")) {
            "https://$query"
        } else {
            "${_searchEngine.value.searchUrl}$query"
        }

        _activeTabUrl.value = finalUrl
        _searchQuery.value = finalUrl
        _activeTabTitle.value = query.take(24)
        checkIfBookmarked(finalUrl)

        _isLoading.value = true
        _webPageState.value = WebPageState.LOADING
        _pageProgress.value = 0f
    }

    fun simulatePageLoad() {
        viewModelScope.launch {
            _isLoading.value = true
            _webPageState.value = WebPageState.LOADING
            _pageProgress.value = 0.15f

            delay(200)
            _pageProgress.value = 0.45f

            delay(250)
            _pageProgress.value = 0.85f

            delay(200)
            _pageProgress.value = 1.0f

            _isLoading.value = false
            _webPageState.value = WebPageState.NORMAL
        }
    }

    fun onWebPageStarted() {
        _isLoading.value = true
        _webPageState.value = WebPageState.LOADING
        _pageProgress.value = 0f
    }

    fun onWebProgressChanged(progress: Int) {
        _pageProgress.value = progress.coerceIn(0, 100) / 100f
    }

    fun onWebPageFinished(url: String, title: String?) {
        _activeTabUrl.value = url
        _activeTabTitle.value = title?.takeIf { it.isNotBlank() } ?: url
        _searchQuery.value = url

        _isLoading.value = false
        _pageProgress.value = 1f
        _webPageState.value = WebPageState.NORMAL

        checkIfBookmarked(url)

        if (
            (url.startsWith("http://") || url.startsWith("https://")) &&
            _recents.value.firstOrNull()?.url != url
        ) {
            val entry = RecentVisitedItem(
                id = System.currentTimeMillis().toString(),
                title = title?.takeIf { it.isNotBlank() } ?: url,
                url = url,
                timestamp = SimpleDateFormat(
                    "HH:mm",
                    Locale.getDefault()
                ).format(Date()),
                faviconText = url
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .firstOrNull()
                    ?.uppercase() ?: "W"
            )

            _recents.update {
                listOf(entry) + it.take(99)
            }
        }

        _tabs.update { list ->
            list.map { tab ->
                if (tab.isActive) {
                    tab.copy(
                        url = url,
                        title = _activeTabTitle.value
                    )
                } else {
                    tab
                }
            }
        }

        persistBrowserData()
    }

    fun onWebPageError() {
        _isLoading.value = false
        _pageProgress.value = 0f
        _webPageState.value = WebPageState.ERROR
    }

    fun reloadPage() {
        _reloadTrigger.value += 1
    }

    fun goBack() {
        _backTrigger.value += 1
    }

    fun goForward() {
        _forwardTrigger.value += 1
    }

    fun setPageState(state: WebPageState) {
        _webPageState.value = state

        when (state) {
            WebPageState.LOADING -> simulatePageLoad()

            WebPageState.OFFLINE ->
                showToast("Simulating Offline Mode")

            WebPageState.ERROR ->
                showToast("Simulating 404 / Connection Error")

            WebPageState.EMPTY -> {
                _activeTabUrl.value = ""
                _searchQuery.value = ""
                _activeTabTitle.value = "New Blank Tab"
            }

            WebPageState.NORMAL -> {
                if (_activeTabUrl.value.isBlank()) {
                    _activeTabUrl.value = "https://app.uniswap.org"
                    _searchQuery.value = "https://app.uniswap.org"
                    _activeTabTitle.value = "Uniswap V3 DEX"
                }
            }
        }
    }

    fun toggleDesktopSite() {
        _isDesktopSite.update { !it }
        showToast(
            if (_isDesktopSite.value) {
                "Desktop site requested"
            } else {
                "Mobile site layout"
            }
        )
    }

    fun togglePrivacyShield() {
        _isPrivacyShieldActive.update { !it }
        showToast(
            if (_isPrivacyShieldActive.value) {
                "BeeShield Privacy Active"
            } else {
                "BeeShield Paused"
            }
        )
    }

    fun toggleBookmarkActivePage() {
        val currentUrl = _activeTabUrl.value
        val currentTitle = _activeTabTitle.value

        if (_isBookmarked.value) {
            _bookmarks.update { list ->
                list.filterNot { it.url == currentUrl }
            }

            _isBookmarked.value = false
            persistBrowserData()
            showToast("Removed from Bookmarks")
        } else {
            val newItem = BookmarkItem(
                id = System.currentTimeMillis().toString(),
                title = if (currentTitle.isNotBlank()) currentTitle else "Saved Page",
                url = if (currentUrl.isNotBlank()) {
                    currentUrl
                } else {
                    "https://bee.browser/page"
                },
                time = "Just now",
                folder = "Mobile Bookmarks"
            )

            _bookmarks.update { listOf(newItem) + it }
            _isBookmarked.value = true
            persistBrowserData()
            showToast("Bookmarked successfully!")
        }
    }

    private fun checkIfBookmarked(url: String) {
        _isBookmarked.value = _bookmarks.value.any { it.url == url }
    }

    fun openTab(tabId: String) {
        _tabs.update { list ->
            list.map { it.copy(isActive = (it.id == tabId)) }
        }

        val selectedTab = _tabs.value.find { it.id == tabId }

        selectedTab?.let {
            _activeTabUrl.value = it.url
            _searchQuery.value = it.url
            _activeTabTitle.value = it.title

            checkIfBookmarked(it.url)
            _webPageState.value = if (it.url.isBlank()) {
                WebPageState.EMPTY
            } else {
                WebPageState.NORMAL
            }
        }

        persistBrowserData()
    }

    fun closeTab(tabId: String) {
        if (_tabs.value.size <= 1) {
            showToast("Cannot close the last tab")
            return
        }

        val newTabs = _tabs.value.filterNot { it.id == tabId }
        _tabs.value = newTabs
        _tabCount.value = newTabs.size

        if (!newTabs.any { it.isActive }) {
            val first = newTabs.first()
            openTab(first.id)
        } else {
            persistBrowserData()
        }
    }

    fun addNewTab() {
        val newId = System.currentTimeMillis().toString()

        val newTab = TabItem(
            id = newId,
            title = "New Tab",
            url = "",
            faviconLetter = "B",
            previewColor = androidx.compose.ui.graphics.Color(0xFF4285FF),
            isActive = true
        )

        _tabs.update { list ->
            list.map { it.copy(isActive = false) } + newTab
        }

        _tabCount.value = _tabs.value.size
        _activeTabTitle.value = "New Tab"
        _activeTabUrl.value = ""
        _searchQuery.value = ""
        _webPageState.value = WebPageState.EMPTY

        persistBrowserData()
        showToast("New tab opened (#${_tabCount.value})")
    }

    fun addSpeedDial(title: String, url: String) {
        if (title.isBlank() || url.isBlank()) return

        val newItem = SpeedDialItem(
            id = System.currentTimeMillis().toString(),
            title = title,
            url = if (url.startsWith("http")) url else "https://$url",
            iconLetter = title.first().uppercase(),
            badge = "Custom",
            color = androidx.compose.ui.graphics.Color(0xFF4285FF)
        )

        _speedDials.update { listOf(newItem) + it }
        persistBrowserData()
        showToast("Added $title to Speed Dial")
    }

    fun removeSpeedDial(id: String) {
        _speedDials.update { list ->
            list.filterNot { it.id == id }
        }

        persistBrowserData()
        showToast("Shortcut removed")
    }

    fun addBookmark(title: String, url: String) {
        val newItem = BookmarkItem(
            id = System.currentTimeMillis().toString(),
            title = title,
            url = url,
            time = "Just now",
            folder = "Saved"
        )

        _bookmarks.update { listOf(newItem) + it }
        persistBrowserData()
        showToast("Bookmarked: $title")
    }

    fun removeBookmark(id: String) {
        _bookmarks.update { list ->
            list.filterNot { it.id == id }
        }

        persistBrowserData()
        showToast("Bookmark deleted")
    }

    fun toggleSection(sectionKey: String, visible: Boolean) {
        _sectionVisibility.update { current ->
            when (sectionKey) {
                "speedDial" -> current.copy(speedDial = visible)
                "frequentSites" -> current.copy(frequentSites = visible)
                "bookmarks" -> current.copy(bookmarks = visible)
                "recentVisited" -> current.copy(recentVisited = visible)
                "web3DApps" -> current.copy(web3DApps = visible)
                "quickNews" -> current.copy(quickNews = visible)
                else -> current
            }
        }

        persistBrowserData()
    }

    fun clearHistory() {
        _recents.value = emptyList()
        persistBrowserData()
        showToast("Browsing history cleared")
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }
}
