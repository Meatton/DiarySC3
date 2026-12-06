package com.example.diary.data.dao

import androidx.room.*
import com.example.diary.data.entity.ScheduleItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {

    @Query("SELECT * FROM schedule_items ORDER BY startHour, startMinute")
    fun getAllItems(): Flow<List<ScheduleItem>>

    @Query("SELECT * FROM schedule_items WHERE :day IN (days) ORDER BY startHour, startMinute")
    fun getItemsForDay(day: Int): Flow<List<ScheduleItem>>

    @Query("SELECT * FROM schedule_items WHERE id = :id")
    suspend fun getItemById(id: Int): ScheduleItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ScheduleItem): Long

    @Update
    suspend fun updateItem(item: ScheduleItem)

    @Delete
    suspend fun deleteItem(item: ScheduleItem)

    @Query("DELETE FROM schedule_items")
    suspend fun deleteAll()
}
