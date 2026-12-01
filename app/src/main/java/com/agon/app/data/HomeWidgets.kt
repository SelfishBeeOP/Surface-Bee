package com.agon.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Home Canvas widgets.
 *
 * Every widget that can appear on the Home screen — the five original
 * sections plus the new Clock, Weather and Calendar glass widgets.
 * Visibility and order are saved in DataStore through
 * [BrowserPreferences], so Add / Remove / Hide / Show and the layout
 * arrangement survive an app restart.
 */
enum class HomeWidgetType(val title: String, val subtitle: String) {
    SPEED_DIAL("Favorites / Speed Dial", "Quick-launch tiles for your top sites"),
    MARKET("Stock & Crypto Market", "Live prices with sparkline cards"),
    HISTORY("History", "Recently visited pages"),
    BOOKMARKS("Bookmarks", "Your saved favorite pages"),
    WEB3("Web3 Discovery", "Decentralized apps & tools"),
    CLOCK("Clock", "Time and date glass widget"),
    WEATHER("Weather", "Live weather for your city"),
    CALENDAR("Calendar", "Today's events at a glance")
}

data class HomeWidgetSlot(
    val type: HomeWidgetType,
    val visible: Boolean = true,
    val order: Int = 0
)

object HomeWidgetLayout {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    /** Default canvas: the five original sections on, the three new widgets off. */
    fun defaults(): List<HomeWidgetSlot> = listOf(
        HomeWidgetSlot(HomeWidgetType.SPEED_DIAL, visible = true, order = 0),
        HomeWidgetSlot(HomeWidgetType.MARKET, visible = true, order = 1),
        HomeWidgetSlot(HomeWidgetType.HISTORY, visible = true, order = 2),
        HomeWidgetSlot(HomeWidgetType.BOOKMARKS, visible = true, order = 3),
        HomeWidgetSlot(HomeWidgetType.WEB3, visible = true, order = 4),
        HomeWidgetSlot(HomeWidgetType.CLOCK, visible = false, order = 5),
        HomeWidgetSlot(HomeWidgetType.WEATHER, visible = false, order = 6),
        HomeWidgetSlot(HomeWidgetType.CALENDAR, visible = false, order = 7)
    )

    fun encode(slots: List<HomeWidgetSlot>): String =
        json.encodeToString(slots.map { SlotDto(it.type.name, it.visible, it.order) })

    fun decode(value: String): List<HomeWidgetSlot> {
        val decoded = runCatching {
            json.decodeFromString<List<SlotDto>>(value).mapNotNull { dto ->
                runCatching {
                    HomeWidgetSlot(HomeWidgetType.valueOf(dto.type), dto.visible, dto.order)
                }.getOrNull()
            }
        }.getOrDefault(emptyList())
        // Keep any widget type added in a later version, even if an old
        // saved layout does not mention it yet.
        val byType = decoded.associateBy { it.type }
        return defaults().map { def -> byType[def.type] ?: def }
    }

    /** Ordered list of the visible widgets, for rendering the Home canvas. */
    fun visibleInOrder(slots: List<HomeWidgetSlot>): List<HomeWidgetSlot> =
        slots.filter { it.visible }.sortedBy { it.order }

    fun setVisible(slots: List<HomeWidgetSlot>, type: HomeWidgetType, visible: Boolean): List<HomeWidgetSlot> =
        slots.map { if (it.type == type) it.copy(visible = visible) else it }

    /** Moves a widget one step up (towards the top) in the saved order. */
    fun moveUp(slots: List<HomeWidgetSlot>, type: HomeWidgetType): List<HomeWidgetSlot> {
        val ordered = slots.sortedBy { it.order }
        val index = ordered.indexOfFirst { it.type == type }
        if (index <= 0) return slots
        val swapped = ordered.toMutableList()
        val temp = swapped[index - 1]
        swapped[index - 1] = swapped[index]
        swapped[index] = temp
        return swapped.mapIndexed { i, slot -> slot.copy(order = i) }
    }

    /** Moves a widget one step down (towards the bottom) in the saved order. */
    fun moveDown(slots: List<HomeWidgetSlot>, type: HomeWidgetType): List<HomeWidgetSlot> {
        val ordered = slots.sortedBy { it.order }
        val index = ordered.indexOfFirst { it.type == type }
        if (index < 0 || index >= ordered.lastIndex) return slots
        val swapped = ordered.toMutableList()
        val temp = swapped[index + 1]
        swapped[index + 1] = swapped[index]
        swapped[index] = temp
        return swapped.mapIndexed { i, slot -> slot.copy(order = i) }
    }

    @Serializable
    private data class SlotDto(
        val type: String,
        val visible: Boolean = true,
        val order: Int = 0
    )
}
