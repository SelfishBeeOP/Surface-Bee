package com.agon.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.browserDataStore by preferencesDataStore(
    name = "bee_browser_preferences"
)

class BrowserPreferences(private val context: Context) {

    private object Keys {
        val SPEED_DIALS = stringPreferencesKey("speed_dials")
        val BOOKMARKS = stringPreferencesKey("bookmarks")
        val HISTORY = stringPreferencesKey("history")
        val TABS = stringPreferencesKey("tabs")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val SECTION_VISIBILITY = stringPreferencesKey("section_visibility")
    }

    val speedDials: Flow<String?> =
        context.browserDataStore.data.map { it[Keys.SPEED_DIALS] }

    val bookmarks: Flow<String?> =
        context.browserDataStore.data.map { it[Keys.BOOKMARKS] }

    val history: Flow<String?> =
        context.browserDataStore.data.map { it[Keys.HISTORY] }

    val tabs: Flow<String?> =
        context.browserDataStore.data.map { it[Keys.TABS] }

    val searchEngine: Flow<String?> =
        context.browserDataStore.data.map { it[Keys.SEARCH_ENGINE] }

    val sectionVisibility: Flow<String?> =
        context.browserDataStore.data.map { it[Keys.SECTION_VISIBILITY] }

    suspend fun saveSpeedDials(value: String) {
        context.browserDataStore.edit { it[Keys.SPEED_DIALS] = value }
    }

    suspend fun saveBookmarks(value: String) {
        context.browserDataStore.edit { it[Keys.BOOKMARKS] = value }
    }

    suspend fun saveHistory(value: String) {
        context.browserDataStore.edit { it[Keys.HISTORY] = value }
    }

    suspend fun saveTabs(value: String) {
        context.browserDataStore.edit { it[Keys.TABS] = value }
    }

    suspend fun saveSearchEngine(value: String) {
        context.browserDataStore.edit { it[Keys.SEARCH_ENGINE] = value }
    }

    suspend fun saveSectionVisibility(value: String) {
        context.browserDataStore.edit { it[Keys.SECTION_VISIBILITY] = value }
    }
}
