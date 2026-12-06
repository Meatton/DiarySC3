package com.example.diary.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.diary.data.database.AppDatabase
import com.example.diary.data.entity.ScheduleItem
import com.example.diary.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScheduleRepository

    val allItems: StateFlow<List<ScheduleItem>>
    private val _currentItems = MutableStateFlow<List<ScheduleItem>>(emptyList())
    val currentItems: StateFlow<List<ScheduleItem>> = _currentItems.asStateFlow()

    init {
        val dao = AppDatabase.getInstance(application).scheduleDao()
        repository = ScheduleRepository(dao)

        allItems = repository.allItems.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Observe current day's items
        viewModelScope.launch {
            repository.allItems.collect { all ->
                val day = com.example.diary.utils.ScheduleCalculator.getCurrentDayOfWeek()
                _currentItems.value = all.filter { it.days.contains(day) }
            }
        }
    }

    fun getItemsForDay(day: Int): StateFlow<List<ScheduleItem>> {
        return repository.getItemsForDay(day).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun insertItem(item: ScheduleItem) {
        viewModelScope.launch {
            repository.insertItem(item)
        }
    }

    fun updateItem(item: ScheduleItem) {
        viewModelScope.launch {
            repository.updateItem(item)
        }
    }

    fun deleteItem(item: ScheduleItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}
