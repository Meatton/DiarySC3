package com.example.diary.data.repository

import com.example.diary.data.dao.ScheduleDao
import com.example.diary.data.entity.ScheduleItem
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(private val scheduleDao: ScheduleDao) {

    val allItems: Flow<List<ScheduleItem>> = scheduleDao.getAllItems()

    fun getItemsForDay(day: Int): Flow<List<ScheduleItem>> = scheduleDao.getItemsForDay(day)

    suspend fun getItemById(id: Int): ScheduleItem? = scheduleDao.getItemById(id)

    suspend fun insertItem(item: ScheduleItem): Long = scheduleDao.insertItem(item)

    suspend fun updateItem(item: ScheduleItem) = scheduleDao.updateItem(item)

    suspend fun deleteItem(item: ScheduleItem) = scheduleDao.deleteItem(item)

    suspend fun deleteAll() = scheduleDao.deleteAll()
}
