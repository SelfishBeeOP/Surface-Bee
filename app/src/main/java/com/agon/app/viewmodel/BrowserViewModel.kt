package com.agon.app.viewmodel

import androidx.lifecycle.ViewModel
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

    private val _bookmarkedUrls = MutableStateFlow(setOf<String>())
    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked.asStateFlow()

    val tabCount: StateFlow<Int>
        get() = MutableStateFlow(_tabs.value.size)

    private val _toolbarConfig = MutableStateFlow(ToolbarConfigState())
    val toolbarConfig: StateFlow<ToolbarConfigState> = _toolbarConfig.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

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
            _isBookmarked.value = _bookmarkedUrls.value.contains(pageUrl)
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

    fun submitSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        val targetUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> buildSearchUrl(trimmed, _searchEngine.value)
        }

        _activeTabUrl.value = targetUrl
        _activeTabTitle.value = trimmed
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarkedUrls.value.contains(targetUrl)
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
        if (currentUrl.isBlank()) return

        val updated = _bookmarkedUrls.value.toMutableSet()
        val nowBookmarked = if (updated.contains(currentUrl)) {
            updated.remove(currentUrl)
            false
        } else {
            updated.add(currentUrl)
            true
        }
        _bookmarkedUrls.value = updated
        _isBookmarked.value = nowBookmarked
        showToast(
            if (nowBookmarked) "Bookmarked page" else "Removed bookmark"
        )
    }

    fun addNewTab(url: String = defaultHomeUrl, title: String = "New Tab") {
        val newId = "tab_${System.currentTimeMillis()}"
        val newTab = BrowserTabItem(id = newId, title = title, url = url)
        _tabs.update { it + newTab }
        _activeTabId.value = newId
        _activeTabUrl.value = url
        _activeTabTitle.value = title
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarkedUrls.value.contains(url)
    }

    fun openTab(tabId: String) {
        val target = _tabs.value.find { it.id == tabId } ?: return
        _activeTabId.value = target.id
        _activeTabUrl.value = target.url
        _activeTabTitle.value = target.title
        _webPageState.value = WebPageState.NORMAL
        _isBookmarked.value = _bookmarkedUrls.value.contains(target.url)
    }

    fun closeTab(tabId: String) {
        val currentList = _tabs.value
        if (currentList.size <= 1) {
            _activeTabUrl.value = defaultHomeUrl
            _activeTabTitle.value = "New Tab"
            _tabs.value = listOf(currentList.first().copy(url = defaultHomeUrl, title = "New Tab"))
            return
        }

        val remaining = currentList.filterNot { it.id == tabId }
        _tabs.value = remaining

        if (_activeTabId.value == tabId) {
            val nextTab = remaining.last()
            openTab(nextTab.id)
        }
    }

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
