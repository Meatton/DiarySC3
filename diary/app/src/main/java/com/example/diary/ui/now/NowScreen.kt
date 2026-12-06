package com.example.diary.ui.now

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diary.data.entity.ItemType
import com.example.diary.data.entity.ScheduleItem
import com.example.diary.ui.components.*
import com.example.diary.ui.theme.*
import com.example.diary.utils.ScheduleCalculator
import com.example.diary.viewmodel.ScheduleViewModel
import java.time.LocalTime

@Composable
fun NowScreen(
    onNavigateToSchedule: () -> Unit,
    onNavigateToAdd: () -> Unit,
    viewModel: ScheduleViewModel = viewModel()
) {
    val items by viewModel.currentItems.collectAsState()
    val dayOfWeek = ScheduleCalculator.getCurrentDayOfWeek()
    val currentAndUpcoming = remember(items, dayOfWeek) {
        ScheduleCalculator.getCurrentAndUpcoming(items, dayOfWeek)
    }

    val ongoing = currentAndUpcoming.find { it.isOngoing }
    val upcoming = currentAndUpcoming.filter { it.isUpcoming && !it.isOngoing }.take(3)

    var countdownSeconds by remember { mutableLongStateOf(0L) }
    var lastTick by remember { mutableLongStateOf(0L) }

    // Update countdown every second
    LaunchedEffect(ongoing) {
        if (ongoing != null) {
            val interval = 1000L
            while (true) {
                kotlinx.coroutines.delay(interval)
                val now = java.time.LocalTime.now()
                val remaining = java.time.temporal.ChronoUnit.SECONDS.between(now, ongoing!!.endTime)
                countdownSeconds = if (remaining > 0) remaining else 0
                lastTick = System.currentTimeMillis()
            }
        } else {
            kotlinx.coroutines.delay(1000)
            countdownSeconds = 0
        }
    }

    Scaffold(
        topBar = {
            DiaryTopBar(title = "Now", onBack = {})
        },
        floatingActionButton = { AddFAB(onNavigateToAdd) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Current day header
            Text(
                text = ScheduleCalculator.getDayName(dayOfWeek),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGray
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (ongoing != null) {
                // Active lesson card
                val progress = if (ongoing.endTime > LocalTime.now()) {
                    val total = java.time.temporal.ChronoUnit.SECONDS.between(
                        ongoing.startTime, ongoing.endTime
                    ).toFloat()
                    val elapsed = java.time.temporal.ChronoUnit.SECONDS.between(
                        LocalTime.now(), ongoing.endTime
                    ).toFloat()
                    (elapsed / total).coerceIn(0f, 1f)
                } else 0f

                val remainingMinutes = countdownSeconds / 60
                val remainingSeconds = countdownSeconds % 60

                ScheduleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    backgroundColor = Color.parseColor(ongoing.item.color)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CountdownCircle(
                            progress = 1f - progress,
                            color = White,
                            label = "${remainingMinutes}m ${remainingSeconds}s"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = ongoing.item.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = White
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${ScheduleCalculator.formatTime(ongoing.item.startHour, ongoing.item.startMinute)} - ${ScheduleCalculator.formatTime(ongoing.item.endHour, ongoing.item.endMinute)}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = White.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Next events
                if (upcoming.isNotEmpty()) {
                    Section(title = "Up Next") {
                        upcoming.forEach { event ->
                            NextEventRow(event)
                            Divider()
                        }
                    }
                }
            } else {
                // No active lesson
                NoActiveLesson()
            }

            // Quick schedule preview
            Section(title = "Today's Schedule") {
                if (items.isEmpty()) {
                    Text(
                        text = "No lessons scheduled. Tap + to add one.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DarkGray
                        ),
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    items.sortedBy { it.startHour * 60 + it.startMinute }.forEach { item ->
                        ScheduleItemRow(item)
                        Divider()
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun NextEventRow(event: com.example.diary.utils.CurrentEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.width(60.dp)) {
            Text(
                text = ScheduleCalculator.formatTime(event.item.startHour, event.item.startMinute),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = TextColor
                )
            )
            Text(
                text = ScheduleCalculator.formatTime(event.item.endHour, event.item.endMinute),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = DarkGray
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.item.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = TextColor
                )
            )
            Text(
                text = event.item.type.name.lowercase().replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodySmall.copy(
                    color = DarkGray
                )
            )
        }
        val nextIn = java.time.temporal.ChronoUnit.MINUTES.between(
            java.time.LocalTime.now(), event.startTime
        )
        Text(
            text = "in ${nextIn}m",
            style = MaterialTheme.typography.bodySmall.copy(
                color = PrimaryBlue
            )
        )
    }
}

@Composable
private fun ScheduleItemRow(item: ScheduleItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Color indicator
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.parseColor(item.color))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = TextColor
                )
            )
        }
        Text(
            text = "${ScheduleCalculator.formatTime(item.startHour, item.startMinute)} - ${ScheduleCalculator.formatTime(item.endHour, item.endMinute)}",
            style = MaterialTheme.typography.bodySmall.copy(
                color = DarkGray
            )
        )
    }
}

@Composable
private fun NoActiveLesson() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = DarkGray,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No active lesson",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = TextColor
            )
        )
        Text(
            text = "No classes right now. Enjoy your free time!",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = DarkGray
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
