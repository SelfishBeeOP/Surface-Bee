package com.agon.app.widgets

import android.Manifest
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.Button
import androidx.glance.appwidget.cornerRadius
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.MainActivity
import com.agon.app.data.BrowserPreferences
import com.agon.app.data.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * BeeBrowser home-screen widgets (Glance).
 *
 * Clock, Weather and Calendar in the same Material Glass look as the
 * app. Weather reads the last saved data from DataStore (fetched live
 * by the app, cached for offline). Calendar reads today's events from
 * the system calendar when the permission is granted.
 *
 * Add them from the launcher: long-press the home screen → Widgets →
 * BeeBrowser. They refresh every 30 minutes and on tap of Refresh.
 */

private val WidgetBg = ColorProvider(androidx.compose.ui.graphics.Color(0xFF151C2B))
private val WidgetText = ColorProvider(androidx.compose.ui.graphics.Color(0xFFF8FAFC))
private val WidgetSubtext = ColorProvider(androidx.compose.ui.graphics.Color(0xFFCBD5E1))
private val WidgetAccent = ColorProvider(androidx.compose.ui.graphics.Color(0xFF60A5FA))

private fun openAppAction(context: Context) =
    actionStartActivity(ComponentName(context, MainActivity::class.java))

/** Refreshes all three Bee widgets. */
class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        BeeClockWidget().updateAll(context)
        BeeWeatherWidget().updateAll(context)
        BeeCalendarWidget().updateAll(context)
    }
}

// ---- Clock ----

class BeeClockWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val now = Date()
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        val date = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(now)
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(WidgetBg)
                    .cornerRadius(20.dp)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = time,
                    style = TextStyle(
                        color = WidgetText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = date,
                    style = TextStyle(color = WidgetSubtext, fontSize = 14.sp)
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                Button(
                    text = "Refresh",
                    onClick = actionRunCallback<RefreshWidgetsAction>()
                )
            }
        }
    }
}

class BeeClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BeeClockWidget()
}

// ---- Weather ----

class BeeWeatherWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val weather = withContext(Dispatchers.IO) {
            WeatherRepository(BrowserPreferences(context)).loadCached()
        }
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(WidgetBg)
                    .cornerRadius(20.dp)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (weather != null) {
                    Text(
                        text = weather.temperatureLabel,
                        style = TextStyle(
                            color = WidgetText,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${weather.condition} · ${weather.city}",
                        style = TextStyle(color = WidgetSubtext, fontSize = 14.sp)
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Updated ${weather.updatedLabel}",
                        style = TextStyle(color = WidgetSubtext, fontSize = 12.sp)
                    )
                } else {
                    Text(
                        text = "Weather",
                        style = TextStyle(
                            color = WidgetText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Open BeeBrowser once to load live weather.",
                        style = TextStyle(color = WidgetSubtext, fontSize = 13.sp)
                    )
                }
                Spacer(modifier = GlanceModifier.height(8.dp))
                Button(text = "Open BeeBrowser", onClick = openAppAction(context))
            }
        }
    }
}

class BeeWeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BeeWeatherWidget()
}

// ---- Calendar ----

private data class TodayEvent(val title: String, val timeLabel: String)

class BeeCalendarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
        val events = if (hasPermission) {
            withContext(Dispatchers.IO) { readTodayEvents(context) }
        } else {
            null
        }
        val today = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(WidgetBg)
                    .cornerRadius(20.dp)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Today",
                    style = TextStyle(
                        color = WidgetText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = today,
                    style = TextStyle(color = WidgetSubtext, fontSize = 13.sp)
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                when {
                    events == null -> {
                        Text(
                            text = "Calendar permission needed — open BeeBrowser to allow it.",
                            style = TextStyle(color = WidgetSubtext, fontSize = 13.sp)
                        )
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        Button(text = "Open BeeBrowser", onClick = openAppAction(context))
                    }
                    events.isEmpty() -> {
                        Text(
                            text = "No events today.",
                            style = TextStyle(color = WidgetSubtext, fontSize = 14.sp)
                        )
                    }
                    else -> {
                        events.take(4).forEach { event ->
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = event.timeLabel,
                                    style = TextStyle(
                                        color = WidgetAccent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "  ${event.title}",
                                    style = TextStyle(color = WidgetText, fontSize = 13.sp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun readTodayEvents(context: Context): List<TodayEvent> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val begin = calendar.timeInMillis
        val end = begin + 24L * 60 * 60 * 1000

        val uri = ContentUris.appendId(
            ContentUris.appendId(CalendarContract.Instances.CONTENT_URI.buildUpon(), begin),
            end
        ).build()
        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.ALL_DAY
        )
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val out = ArrayList<TodayEvent>()
        context.contentResolver.query(
            uri, projection, null, null,
            "${CalendarContract.Instances.BEGIN} ASC"
        )?.use { cursor ->
            val titleIndex = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
            val beginIndex = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
            val allDayIndex = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
            while (cursor.moveToNext()) {
                val title = if (titleIndex >= 0) cursor.getString(titleIndex) else null
                if (title.isNullOrBlank()) continue
                val allDay = allDayIndex >= 0 && cursor.getInt(allDayIndex) == 1
                val timeLabel = if (allDay || beginIndex < 0) {
                    "All day"
                } else {
                    timeFormat.format(Date(cursor.getLong(beginIndex)))
                }
                out += TodayEvent(title, timeLabel)
            }
        }
        return out
    }
}

class BeeCalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BeeCalendarWidget()
}
