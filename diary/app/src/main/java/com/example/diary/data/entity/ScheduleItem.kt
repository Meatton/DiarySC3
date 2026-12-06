package com.example.diary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a single lesson or event in the schedule.
 */
@Entity(tableName = "schedule_items")
data class ScheduleItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,                // Lesson name: "Math", "Break", "Lunch"
    val startHour: Int,              // Start hour (0-23)
    val startMinute: Int,            // Start minute (0-59)
    val endHour: Int,                // End hour (0-23)
    val endMinute: Int,              // End minute (0-59)
    val days: List<Int>,             // Days of week: 1=Mon ... 7=Sun
    val type: ItemType = ItemType.LESSON, // LESSON, BREAK, LUNCH, EXTRA
    val color: String = "#6200EE"     // Hex color for visual distinction
)

enum class ItemType {
    LESSON, BREAK, LUNCH, EXTRA
}
