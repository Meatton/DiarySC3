package com.example.diary.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diary.data.entity.ScheduleItem
import com.example.diary.ui.components.*
import com.example.diary.ui.theme.*
import com.example.diary.utils.ScheduleCalculator
import com.example.diary.viewmodel.ScheduleViewModel

@Composable
fun ScheduleScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (ScheduleItem) -> Unit,
    viewModel: ScheduleViewModel = viewModel()
) {
    val allItems by viewModel.allItems.collectAsState()

    // Days of week
    val days = listOf(1, 2, 3, 4, 5, 6, 7)
    var selectedDay by remember { mutableIntStateOf(ScheduleCalculator.getCurrentDayOfWeek()) }

    val dayItems = remember(allItems, selectedDay) {
        allItems.filter { it.days.contains(selectedDay) }
            .sortedBy { it.startHour * 60 + it.startMinute }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Schedule",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextColor
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = TextColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightGray,
                    titleContentColor = TextColor,
                    navigationIconContentColor = TextColor
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = PrimaryBlue,
                contentColor = White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)
                .padding(padding)
        ) {
            // Day selector
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                items(days) { day ->
                    DayChip(
                        day = day,
                        isSelected = day == selectedDay,
                        onClick = { selectedDay = day }
                    )
                }
            }

            Divider()

            // Schedule list
            if (dayItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No lessons on ${ScheduleCalculator.getDayName(selectedDay)}. Tap + to add.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = DarkGray
                        ),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(dayItems) { item ->
                        ScheduleDayItem(
                            item = item,
                            onClick = { onNavigateToEdit(item) },
                            onDelete = { viewModel.deleteItem(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayChip(
    day: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val dayName = ScheduleCalculator.getDayName(day)
    val isToday = day == ScheduleCalculator.getCurrentDayOfWeek()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        Text(
            text = dayName,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) PrimaryBlue else DarkGray
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    if (isSelected) PrimaryBlue
                    else if (isToday) MediumGray
                    else Color.Transparent
                )
        )
    }
}

@Composable
private fun ScheduleDayItem(
    item: ScheduleItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    ScheduleCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        backgroundColor = Color.parseColor(item.color).copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextColor
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${ScheduleCalculator.formatTime(item.startHour, item.startMinute)} - ${ScheduleCalculator.formatTime(item.endHour, item.endMinute)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DarkGray
                    )
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Red
                )
            }
        }
    }
}
