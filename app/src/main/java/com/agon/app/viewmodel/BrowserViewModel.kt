package com.agon.app.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.agon.app.data.BookmarkItem
import com.agon.app.data.RecentVisitedItem
import com.agon.app.data.ToolbarActionEnum
import com.agon.app.data.ToolbarPosition
import com.agon.app.data.WebPageState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BrowserTabItem(
    val id: String,
    val title: String,
    val url: String
)

data class SpeedDialItem(
    val id: String,
    val title: String,
    val url: String,
    val iconLetter: String,
    val color: Color
)

data class DAppItem(
    val id: String,
    val title: String,
    val chain: String,
    val description: String,
    val url: String,
    val iconLetter: String
)

data class SectionVisibilityState(
    val speedDial: Boolean = true,
    val frequentSites: Boolean = true,
    val web3DApps: Boolean = true,
    val bookmarks: Boolean = true,
    val recentVisited: Boolean = true
)

data class ToolbarConfigState(
    val position: ToolbarPosition = ToolbarPosition.BOTTOM,
    val opacity: Float = 0.85f,
    val blur: Float = 16f,
    val tint: Long = 0xFF064E3B,
    val cornerRadius: Float = 24f,
    val size: Float = 1f,
    val iconSpacing: Float = 8f,
    val actions: List<ToolbarActionEnum> = listOf(
        ToolbarActionEnum.BACK,
        ToolbarActionEnum.FORWARD,
        ToolbarActionEnum.RELOAD,
        ToolbarActionEnum.TABS,
        ToolbarActionEnum.MENU
    )
)

class BrowserViewModel : ViewModel() {

    private val defaultHomeUrl = "https://www.google.com"

    // Theme & Home Search State
    private val _themeMode = MutableStateFlow("Dark")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Home Screen Lists
    private val _speedDials = MutableStateFlow(
        listOf(
            SpeedDialItem("1", "GitHub", "https://github.com", "G", Color(0xFF34D399)),
            SpeedDialItem("2", "Uniswap", "https://app.uniswap.org", "U", Color(0xFFF472B6)),
            SpeedDialItem("3", "YouTube", "https://www.youtube.com", "Y", Color(0xFFF87171)),
            SpeedDialItem("4", "X", "https://x.com", "X", Color(0xFF60A5FA))
        )
    )
    val speedDials: StateFlow<List<SpeedDialItem>> = _speedDials.asStateFlow()

    private val _frequentSites = MutableStateFlow(
        listOf(
            SpeedDialItem("f1", "Hacker News", "https://news.ycombinator.com", "H", Color(0xFFFB923C)),
            SpeedDialItem("f2", "DappRadar", "https://dappradar.com", "D", Color(0xFF38BDF8)),
            SpeedDialItem("f3", "CoinGecko", "https://www.coingecko.com", "C", Color(0xFF34D399))
        )
    )
    val frequentSites: StateFlow<List<SpeedDialItem>> = _frequentSites.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<BookmarkItem>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkItem>> = _bookmarks.asStateFlow()

    private val _recents = MutableStateFlow<List<RecentVisitedItem>>(emptyList())
    val recents: StateFlow<List<RecentVisitedItem>> = _recents.asStateFlow()

    private val _dApps = MutableStateFlow(
        listOf(
            DAppItem("d1", "Uniswap V3", "Ethereum", "Decentralized token swaps & liquidity pools.", "https://app.uniswap.org", "U"),
            DAppItem("d2", "Aave", "Mainnet", "Open source liquidity protocol for earning & borrowing.", "https://app.aave.com", "A"),
            DAppItem("d3", "OpenSea", "Multi-chain", "Discover, collect, and sell digital items.", "https://opensea.io", "O")
        )
    )
    val dApps: StateFlow<List<DAppItem>> = _dApps.asStateFlow()

    private val _sectionVisibility = MutableStateFlow(SectionVisibilityState())
    val sectionVisibility: StateFlow<SectionVisibilityState> = _sectionVisibility.asStateFlow()

    // Tabs & Active Browser State
    private val _tabs = MutableStateFlow(
        listOf(
            BrowserTabItem(
                id = "tab_1",
                title = "New Tab",
                url = defaultHomeUrl
            )
        )
    )
    val tabs: StateFlow<List<BrowserTabItem>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow("tab_1")

    private val _activeTabUrl = MutableStateFlow(defaultHomeUrl)
    val activeTabUrl: StateFlow<String> = _activeTabUrl.asStateFlow()

    private val _activeTabTitle = MutableStateFlow("New Tab")
    val activeTabTitle: StateFlow<String> = _activeTabTitle.asStateFlow()

    private val _searchEngine = MutableStateFlow("Google")
    val searchEngine: StateFlow<String> = _searchEngine.asStateFlow()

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

    private val _tabCount = MutableStateFlow(1)
    val tabCount: StateFlow<Int> = _tabCount.asStateFlow()

    private val _toolbarConfig = MutableStateFlow(ToolbarConfigState())
    val toolbarConfig: StateFlow<ToolbarConfigState> = _toolbarConfig.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Home & Settings Actions
    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        showToast("Theme set to $mode")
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
                else -> current
            }
        }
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
            color = Color(0xFF34D399)
        )
        _speedDials.update { it + newItem }
        showToast("Added $cleanTitle to Speed Dial")
    }

    fun removeBookmark(id: String) {
        _bookmarks.update { list -> list.filterNot { it.id == id } }
        _isBookmarked.value = _bookmarks.value.any { it.url == _activeTabUrl.value }
        showToast("Bookmark removed")
    }

    fun clearHistory() {
        _recents.value = emptyList()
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
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> buildSearchUrl(trimmed, _searchEngine.value)
        }

        _activeTabUrl.value = targetUrl
        _activeTabTitle.value = trimmed
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarks.value.any { it.url == targetUrl }
        updateActiveTabMetadata(url = targetUrl, title = trimmed)
        _reloadTrigger.update { it + 1 }
    }

    fun setSearchEngine(engine: String) {
        if (engine.isNotBlank()) {
            _searchEngine.value = engine
        }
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
                url = currentUrl
            )
            _bookmarks.update { list -> listOf(newBookmark) + list }
            _isBookmarked.value = true
            showToast("Bookmarked page")
        }
    }

    // Tab Management
    fun addNewTab(url: String = defaultHomeUrl, title: String = "New Tab") {
        val newId = "tab_${System.currentTimeMillis()}"
        val newTab = BrowserTabItem(id = newId, title = title, url = url)
        _tabs.update { it + newTab }
        _tabCount.value = _tabs.value.size
        _activeTabId.value = newId
        _activeTabUrl.value = url
        _activeTabTitle.value = title
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarks.value.any { it.url == url }
    }

    fun openTab(tabId: String) {
        val target = _tabs.value.find { it.id == tabId } ?: return
        _activeTabId.value = target.id
        _activeTabUrl.value = target.url
        _activeTabTitle.value = target.title
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarks.value.any { it.url == target.url }
    }

    fun closeTab(tabId: String) {
        val currentList = _tabs.value
        if (currentList.size <= 1) {
            _activeTabUrl.value = defaultHomeUrl
            _activeTabTitle.value = "New Tab"
            _tabs.value = listOf(currentList.first().copy(url = defaultHomeUrl, title = "New Tab"))
            _tabCount.value = 1
            return
        }

        val remaining = currentList.filterNot { it.id == tabId }
        _tabs.value = remaining
        _tabCount.value = remaining.size

        if (_activeTabId.value == tabId) {
            val nextTab = remaining.last()
            openTab(nextTab.id)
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
        _toolbarConfig.update { it.copy(blur = blur.coerceAtLeast(0f)) }
    }

    fun setToolbarTint(tint: Long) {
        _toolbarConfig.update { it.copy(tint = tint) }
    }

    fun setToolbarCornerRadius(cornerRadius: Float) {
        _toolbarConfig.update { it.copy(cornerRadius = cornerRadius.coerceAtLeast(0f)) }
    }

    fun setToolbarSize(size: Float) {
        _toolbarConfig.update { it.copy(size = size.coerceIn(0.5f, 2f)) }
    }

    fun setToolbarIconSpacing(spacing: Float) {
        _toolbarConfig.update { it.copy(iconSpacing = spacing.coerceAtLeast(0f)) }
    }

    fun moveActionLeft(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            val list = config.actions.toMutableList()
            val index = list.indexOf(action)
            if (index > 0) {
                val temp = list[index - 1]
                list[index - 1] = list[index]
                list[index] = temp
            }
            config.copy(actions = list)
        }
    }

    fun moveActionRight(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            val list = config.actions.toMutableList()
            val index = list.indexOf(action)
            if (index in 0 until list.lastIndex) {
                val temp = list[index + 1]
                list[index + 1] = list[index]
                list[index] = temp
            }
            config.copy(actions = list)
        }
    }

    fun addActionToToolbar(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            if (config.actions.contains(action)) config
            else config.copy(actions = config.actions + action)
        }
    }

    fun removeActionFromToolbar(action: ToolbarActionEnum) {
        _toolbarConfig.update { config ->
            config.copy(actions = config.actions.filterNot { it == action })
        }
    }

    fun resetToolbarToDefaults() {
        _toolbarConfig.value = ToolbarConfigState()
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
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == activeId) tab.copy(url = url, title = title) else tab
            }
        }
    }

    private fun buildSearchUrl(query: String, engine: String): String {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        return when (engine.lowercase()) {
            "duckduckgo" -> "https://duckduckgo.com/?q=$encoded"
            "bing" -> "https://www.bing.com/search?q=$encoded"
            "brave" -> "https://search.brave.com/search?q=$encoded"
            else -> "https://www.google.com/search?q=$encoded"
        }
    }
}
