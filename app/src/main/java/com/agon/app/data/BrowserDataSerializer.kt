package com.agon.app.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * BeeBrowser persistent data serializer.
 * Converts browser data models to and from JSON.
 */
object BrowserDataSerializer {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    // Speed Dial
    fun encodeSpeedDials(items: List<SpeedDialItem>): String =
        json.encodeToString(items.map { it.toDto() })

    fun decodeSpeedDials(value: String): List<SpeedDialItem> =
        runCatching {
            json.decodeFromString<List<SpeedDialDto>>(value).map { it.toModel() }
        }.getOrDefault(emptyList())

    // Bookmarks
    fun encodeBookmarks(items: List<BookmarkItem>): String =
        json.encodeToString(items.map { it.toDto() })

    fun decodeBookmarks(value: String): List<BookmarkItem> =
        runCatching {
            json.decodeFromString<List<BookmarkDto>>(value).map { it.toModel() }
        }.getOrDefault(emptyList())

    // Browsing History
    fun encodeHistory(items: List<RecentVisitedItem>): String =
        json.encodeToString(items.map { it.toDto() })

    fun decodeHistory(value: String): List<RecentVisitedItem> =
        runCatching {
            json.decodeFromString<List<RecentVisitedDto>>(value).map { it.toModel() }
        }.getOrDefault(emptyList())

    // Open Tabs
    fun encodeTabs(items: List<TabItem>): String =
        json.encodeToString(items.map { it.toDto() })

    fun decodeTabs(value: String): List<TabItem> =
        runCatching {
            json.decodeFromString<List<TabDto>>(value).map { it.toModel() }
        }.getOrDefault(emptyList())

    // Search Engine
    fun encodeSearchEngine(item: SearchEngine): String =
        json.encodeToString(item.toDto())

    fun decodeSearchEngine(value: String): SearchEngine? =
        runCatching {
            json.decodeFromString<SearchEngineDto>(value).toModel()
        }.getOrNull()

    // Homepage Section Visibility
    fun encodeSectionVisibility(item: SectionVisibility): String =
        json.encodeToString(item.toDto())

    fun decodeSectionVisibility(value: String): SectionVisibility =
        runCatching {
            json.decodeFromString<SectionVisibilityDto>(value).toModel()
        }.getOrDefault(SectionVisibility())

    // Model conversions
    private fun SpeedDialItem.toDto() = SpeedDialDto(
        id = id,
        title = title,
        url = url,
        iconLetter = iconLetter,
        badge = badge,
        colorArgb = color.toArgb().toLong(),
        category = category
    )

    private fun SpeedDialDto.toModel() = SpeedDialItem(
        id = id,
        title = title,
        url = url,
        iconLetter = iconLetter,
        badge = badge,
        color = Color(colorArgb.toInt()),
        category = category
    )

    private fun BookmarkItem.toDto() = BookmarkDto(
        id = id,
        title = title,
        url = url,
        time = time,
        folder = folder
    )

    private fun BookmarkDto.toModel() = BookmarkItem(
        id = id,
        title = title,
        url = url,
        time = time,
        folder = folder
    )

    private fun RecentVisitedItem.toDto() = RecentVisitedDto(
        id = id,
        title = title,
        url = url,
        timestamp = timestamp,
        faviconText = faviconText
    )

    private fun RecentVisitedDto.toModel() = RecentVisitedItem(
        id = id,
        title = title,
        url = url,
        timestamp = timestamp,
        faviconText = faviconText
    )

    private fun TabItem.toDto() = TabDto(
        id = id,
        title = title,
        url = url,
        faviconLetter = faviconLetter,
        previewColorArgb = previewColor.toArgb().toLong(),
        isActive = isActive
    )

    private fun TabDto.toModel() = TabItem(
        id = id,
        title = title,
        url = url,
        faviconLetter = faviconLetter,
        previewColor = Color(previewColorArgb.toInt()),
        isActive = isActive
    )

    private fun SearchEngine.toDto() = SearchEngineDto(
        id = id,
        name = name,
        icon = icon,
        searchUrl = searchUrl
    )

    private fun SearchEngineDto.toModel() = SearchEngine(
        id = id,
        name = name,
        icon = icon,
        searchUrl = searchUrl
    )

    private fun SectionVisibility.toDto() = SectionVisibilityDto(
        speedDial = speedDial,
        frequentSites = frequentSites,
        bookmarks = bookmarks,
        recentVisited = recentVisited,
        web3DApps = web3DApps,
        quickNews = quickNews
    )

    private fun SectionVisibilityDto.toModel() = SectionVisibility(
        speedDial = speedDial,
        frequentSites = frequentSites,
        bookmarks = bookmarks,
        recentVisited = recentVisited,
        web3DApps = web3DApps,
        quickNews = quickNews
    )

    // Serializable DTOs
    @Serializable
    private data class SpeedDialDto(
        val id: String,
        val title: String,
        val url: String,
        val iconLetter: String,
        val badge: String? = null,
        val colorArgb: Long,
        val category: String = "Favorite"
    )

    @Serializable
    private data class BookmarkDto(
        val id: String,
        val title: String,
        val url: String,
        val time: String,
        val folder: String
    )

    @Serializable
    private data class RecentVisitedDto(
        val id: String,
        val title: String,
        val url: String,
        val timestamp: String,
        val faviconText: String
    )

    @Serializable
    private data class TabDto(
        val id: String,
        val title: String,
        val url: String,
        val faviconLetter: String,
        val previewColorArgb: Long,
        val isActive: Boolean = false
    )

    @Serializable
    private data class SearchEngineDto(
        val id: String,
        val name: String,
        val icon: String,
        val searchUrl: String
    )

    @Serializable
    private data class SectionVisibilityDto(
        val speedDial: Boolean = true,
        val frequentSites: Boolean = true,
        val bookmarks: Boolean = true,
        val recentVisited: Boolean = true,
        val web3DApps: Boolean = true,
        val quickNews: Boolean = true
    )
}
