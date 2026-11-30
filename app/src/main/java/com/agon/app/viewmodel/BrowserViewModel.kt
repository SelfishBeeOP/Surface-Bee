
package com.agon.app.data

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

object BrowserDataSerializer {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun encodeSpeedDials(items: List<SpeedDialItem>): String =
        json.encodeToString(items.map {
            SpeedDialDto(
                it.id, it.title, it.url, it.iconLetter,
                it.badge, it.color.value.toLong(), it.category
            )
        })

    fun decodeSpeedDials(value: String): List<SpeedDialItem> =
        runCatching {
            json.decodeFromString<List<SpeedDialDto>>(value).map {
                SpeedDialItem(
                    it.id, it.title, it.url, it.iconLetter,
                    it.badge, Color(it.colorArgb.toULong()), it.category
                )
            }
        }.getOrDefault(emptyList())

    fun encodeTabs(items: List<TabItem>): String =
        json.encodeToString(items.map {
            TabDto(
                it.id, it.title, it.url, it.faviconLetter,
                it.previewColor.value.toLong(), it.isActive
            )
        })

    fun decodeTabs(value: String): List<TabItem> =
        runCatching {
            json.decodeFromString<List<TabDto>>(value).map {
                TabItem(
                    it.id, it.title, it.url, it.faviconLetter,
                    Color(it.previewColorArgb.toULong()), it.isActive
                )
            }
        }.getOrDefault(emptyList())

    fun encodeBookmarks(items: List<BookmarkItem>): String =
        json.encodeToString(items.map {
            BookmarkDto(it.id, it.title, it.url, it.time, it.folder)
        })

    fun decodeBookmarks(value: String): List<BookmarkItem> =
        runCatching {
            json.decodeFromString<List<BookmarkDto>>(value).map {
                BookmarkItem(it.id, it.title, it.url, it.time, it.folder)
            }
        }.getOrDefault(emptyList())

    fun encodeHistory(items: List<RecentVisitedItem>): String =
        json.encodeToString(items.map {
            HistoryDto(it.id, it.title, it.url, it.timestamp, it.faviconText)
        })

    fun decodeHistory(value: String): List<RecentVisitedItem> =
        runCatching {
            json.decodeFromString<List<HistoryDto>>(value).map {
                RecentVisitedItem(
                    it.id, it.title, it.url, it.timestamp, it.faviconText
                )
            }
        }.getOrDefault(emptyList())

    fun encodeSearchEngine(item: SearchEngine): String =
        json.encodeToString(
            SearchEngineDto(item.id, item.name, item.icon, item.searchUrl)
        )

    fun decodeSearchEngine(value: String): SearchEngine? =
        runCatching {
            json.decodeFromString<SearchEngineDto>(value).let {
                SearchEngine(it.id, it.name, it.icon, it.searchUrl)
            }
        }.getOrNull()

    fun encodeSectionVisibility(item: SectionVisibility): String =
        json.encodeToString(
            SectionVisibilityDto(
                item.speedDial,
                item.frequentSites,
                item.bookmarks,
                item.recentVisited,
                item.web3DApps,
                item.quickNews
            )
        )

    fun decodeSectionVisibility(value: String): SectionVisibility =
        runCatching {
            json.decodeFromString<SectionVisibilityDto>(value).let {
                SectionVisibility(
                    it.speedDial,
                    it.frequentSites,
                    it.bookmarks,
                    it.recentVisited,
                    it.web3DApps,
                    it.quickNews
                )
            }
        }.getOrDefault(SectionVisibility())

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

    @Serializable
    private data class BookmarkDto(
        val id: String,
        val title: String,
        val url: String,
        val time: String,
        val folder: String
    )

    @Serializable
    private data class HistoryDto(
        val id: String,
        val title: String,
        val url: String,
        val timestamp: String,
        val faviconText: String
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
