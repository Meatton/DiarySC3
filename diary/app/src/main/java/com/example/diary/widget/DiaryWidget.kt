package com.example.diary.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.diary.R
import com.example.diary.data.database.AppDatabase
import com.example.diary.data.entity.ScheduleItem
import com.example.diary.utils.ScheduleCalculator
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

/**
 * Home screen widget showing current lesson and upcoming schedule.
 */
class DiaryWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.diary_widget)
            updateWidgetContent(context, views)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Initial update
        getInstance(context).let { widget ->
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, widget::class.java)
            )
            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.diary_widget)
                updateWidgetContent(context, views)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }

    private fun updateWidgetContent(context: Context, views: RemoteViews) {
        GlobalScope.launch {
            try {
                val db = AppDatabase.getInstance(context)
                val dao = db.scheduleDao()
                val allItems = dao.getAllItems().firstOrNull() ?: emptyList()
                val dayOfWeek = ScheduleCalculator.getCurrentDayOfWeek()
                val todayItems = allItems.filter { it.days.contains(dayOfWeek) }
                    .sortedBy { it.startHour * 60 + it.startMinute }

                val now = java.time.LocalTime.now()

                // Find current/next lesson
                var currentLesson = "No lessons"
                var timeRemaining = "--:--"
                var nextLesson = ""

                var foundCurrent = false
                for (item in todayItems) {
                    val start = java.time.LocalTime.of(item.startHour, item.startMinute)
                    val end = java.time.LocalTime.of(item.endHour, item.endMinute)

                    if (now.isAfter(start) && now.isBefore(end) && !foundCurrent) {
                        currentLesson = item.name
                        val remaining = java.time.temporal.ChronoUnit.MINUTES.between(now, end)
                        timeRemaining = "${remaining}m left"
                        foundCurrent = true
                    } else if (now.isBefore(start) && nextLesson.isEmpty()) {
                        nextLesson = "Next: ${item.name} @ ${
                            ScheduleCalculator.formatTime(item.startHour, item.startMinute)
                        }"
                    }
                }

                if (nextLesson.isEmpty() && !foundCurrent) {
                    nextLesson = if (todayItems.isNotEmpty()) {
                        "Next: ${todayItems[0].name} @ ${
                            ScheduleCalculator.formatTime(
                                todayItems[0].startHour,
                                todayItems[0].startMinute
                            )
                        }"
                    } else {
                        "No lessons today"
                    }
                }

                // Update UI on main thread
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    views.setTextViewText(
                        R.id.tvDayName,
                        ScheduleCalculator.getDayName(dayOfWeek)
                    )
                    views.setTextViewText(R.id.tvCurrentLesson, currentLesson)
                    views.setTextViewText(R.id.tvTimeRemaining, timeRemaining)
                    views.setTextViewText(R.id.tvNextLesson, nextLesson)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
