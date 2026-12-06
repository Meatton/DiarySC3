package com.example.diary.utils

import com.example.diary.data.entity.ScheduleItem
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlin.math.absoluteValue

/**
 * Represents a scheduled event with computed time info.
 */
data class CurrentEvent(
    val item: ScheduleItem,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val timeRemainingSeconds: Long, // seconds until end
    val isOngoing: Boolean,
    val isUpcoming: Boolean
)

/**
 * Computes the currently active event and upcoming events.
 */
object ScheduleCalculator {

    private const val SECONDS_PER_MINUTE = 60L
    private const val MINUTES_PER_HOUR = 60L

    fun getCurrentAndUpcoming(
        items: List<ScheduleItem>,
        currentDayOfWeek: Int // 1=Monday ... 7=Sunday (Java DayOfWeek: MONDAY=1)
    ): List<CurrentEvent> {
        val now = java.time.LocalTime.now()
        val filtered = items.filter { it.days.contains(currentDayOfWeek) }
            .map { item ->
                val start = LocalTime.of(item.startHour, item.startMinute)
                val end = LocalTime.of(item.endHour, item.endMinute)
                val durationSeconds = ChronoUnit.SECONDS.between(now, end)
                val isOngoing = now.isAfter(start) && now.isBefore(end)
                val isUpcoming = !isOngoing && now.isBefore(end)
                CurrentEvent(item, start, end, durationSeconds.absoluteValue, isOngoing, isUpcoming)
            }

        // Sort by start time
        return filtered.sortedBy { it.startTime }
    }

    /**
     * Format seconds into "mm:ss" or "Xh Ym" format.
     */
    fun formatTimeRemaining(seconds: Long): String {
        if (seconds <= 0) return "00:00"
        val hours = seconds / (MINUTES_PER_HOUR * SECONDS_PER_MINUTE)
        val minutes = (seconds % (MINUTES_PER_HOUR * SECONDS_PER_MINUTE)) / SECONDS_PER_MINUTE
        val secs = seconds % SECONDS_PER_MINUTE
        return when {
            hours > 0 -> String.format("%dh %02dm", hours, minutes)
            else -> String.format("%02d:%02d", minutes, secs)
        }
    }

    /**
     * Format time as "HH:mm".
     */
    fun formatTime(hour: Int, minute: Int): String {
        return String.format("%02d:%02d", hour, minute)
    }

    /**
     * Get day name abbreviation.
     */
    fun getDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            1 -> "Mon"
            2 -> "Tue"
            3 -> "Wed"
            4 -> "Thu"
            5 -> "Fri"
            6 -> "Sat"
            7 -> "Sun"
            else -> ""
        }
    }

    /**
     * Get the current day of week (1=Monday ... 7=Sunday).
     */
    fun getCurrentDayOfWeek(): Int {
        val day = java.time.LocalDate.now().dayOfWeek.value
        return if (day == 0) 7 else day // Sunday = 7
    }
}
