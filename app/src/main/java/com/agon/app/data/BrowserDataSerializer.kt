
package com.agon.app.data

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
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
        json.encodeToString(items)

    fun decodeBookmarks(value: String): List<BookmarkItem> =
        runCatching {
            json.decodeFromString<List<BookmarkItem>>(value)
        }.getOrDefault(emptyList())

    // Browsing History
    fun encodeHistory(items: List<RecentVisitedItem>): String =
        json.encodeToString(items)

    fun decodeHistory(value: String): List<RecentVisitedItem> =
        runCatching {
            json.decodeFromString<List<RecentVisitedItem>>(value)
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
        json.encodeToString(item)

    fun decodeSearchEngine(value: String): SearchEngine? =
        runCatching {
            json.decodeFromString<SearchEngine>(value)
        }.getOrNull()

    // Homepage Section Visibility
    fun encodeSectionVisibility(item: SectionVisibility): String =
        json.encodeToString(item)

    fun decodeSectionVisibility(value: String): SectionVisibility =
        runCatching {
            json.decodeFromString<SectionVisibility>(value)
        }.getOrDefault(SectionVisibility())

    // Speed Dial conversion
    private fun SpeedDialItem.toDto() = SpeedDialDto(
        id = id,
        title = title,
        url = url,
        iconLetter = iconLetter,
        badge = badge,
        colorArgb = color.value.toLong(),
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

    // Tab conversion
    private fun TabItem.toDto() = TabDto(
        id = id,
        title = title,
        url = url,
        faviconLetter = faviconLetter,
        previewColorArgb = previewColor.value.toLong(),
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
    private data class TabDto(
        val id: String,
        val title: String,
        val url: String,
        val faviconLetter: String,
        val previewColorArgb: Long,
        val isActive: Boolean = false
    )
}
