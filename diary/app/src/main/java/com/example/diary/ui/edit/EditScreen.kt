package com.example.diary.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diary.data.entity.ItemType
import com.example.diary.data.entity.ScheduleItem
import com.example.diary.ui.theme.*
import com.example.diary.viewmodel.ScheduleViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EditScreen(
    item: ScheduleItem? = null,
    onNavigateBack: () -> Unit,
    viewModel: ScheduleViewModel = viewModel()
) {
    val isEditing = item != null

    // Form state
    var name by remember { mutableStateOf(item?.name ?: "") }
    var startHour by remember { mutableIntStateOf(item?.startHour ?: 8) }
    var startMinute by remember { mutableIntStateOf(item?.startMinute ?: 0) }
    var endHour by remember { mutableIntStateOf(item?.endHour ?: 9) }
    var endMinute by remember { mutableIntStateOf(item?.endMinute ?: 45) }
    var itemType by remember { mutableStateOf(item?.type ?: ItemType.LESSON) }
    var color by remember { mutableStateOf(item?.color ?: "#007AFF") }

    // Days selection
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val initialDays = item?.days ?: listOf(1, 2, 3, 4, 5)
    var selectedDays by remember { mutableStateOf(initialDays.toMutableSet()) }

    val isValid = name.isNotBlank() &&
            (startHour < endHour || (startHour == endHour && startMinute < endMinute))

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Item" else "New Item",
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
                actions = {
                    IconButton(
                        onClick = {
                            val daysList = selectedDays.toList().sorted()
                            val newItem = ScheduleItem(
                                id = item?.id ?: 0,
                                name = name.trim(),
                                startHour = startHour,
                                startMinute = startMinute,
                                endHour = endHour,
                                endMinute = endMinute,
                                days = daysList,
                                type = itemType,
                                color = color
                            )
                            if (isEditing) {
                                viewModel.updateItem(newItem)
                            } else {
                                viewModel.insertItem(newItem)
                            }
                            onNavigateBack()
                        },
                        enabled = isValid
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save",
                            tint = if (isValid) PrimaryBlue else Color.Gray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightGray,
                    titleContentColor = TextColor,
                    navigationIconContentColor = TextColor
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Name input
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = SeparatorGray,
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Time inputs
            Text(
                text = "TIME",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGray
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TimeInputField(
                    label = "Start",
                    hour = startHour,
                    minute = startMinute,
                    onHourChange = { startHour = it },
                    onMinuteChange = { startMinute = it }
                )
                TimeInputField(
                    label = "End",
                    hour = endHour,
                    minute = endMinute,
                    onHourChange = { endHour = it },
                    onMinuteChange = { endMinute = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Type selector
            Text(
                text = "TYPE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGray
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemType.entries.forEach { type ->
                    TypeChip(
                        text = type.name.lowercase().replaceFirstChar { it.uppercase() },
                        isSelected = type == itemType,
                        onClick = { itemType = type }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Days selector
            Text(
                text = "DAYS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGray
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayNames.forEachIndexed { index, dayName ->
                    DayChip(
                        day = dayName,
                        isSelected = selectedDays.contains(index + 1),
                        onClick = {
                            if (selectedDays.contains(index + 1)) {
                                selectedDays.remove(index + 1)
                            } else {
                                selectedDays.add(index + 1)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Color picker
            Text(
                text = "COLOR",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGray
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val colors = listOf(
                    "#007AFF", "#34C759", "#FF9500", "#FF3B30",
                    "#AF52DE", "#FF2D55", "#5AC8FA", "#FFCC00"
                )
                colors.forEach { hexColor ->
                    ColorDot(
                        color = hexColor,
                        isSelected = hexColor == color,
                        onClick = { color = hexColor }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TimeInputField(
    label: String,
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit
) {
    Column(modifier = Modifier.weight(1f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = DarkGray,
                fontWeight = FontWeight.SemiBold
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NumberPicker(
                value = hour,
                onChange = { onHourChange(it) },
                min = 0,
                max = 23,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = ":",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextColor
                ),
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            NumberPicker(
                value = minute,
                onChange = { onMinuteChange(it) },
                min = 0,
                max = 59,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NumberPicker(
    value: Int,
    onChange: (Int) -> Unit,
    min: Int,
    max: Int,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = value.toString().padStart(2, '0'),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = TextColor
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MediumGray)
                .padding(vertical = 8.dp)
        )
        Row {
            IconButton(onClick = { onChange((value + 1).coerceIn(min, max)) }) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ArrowUpward,
                    contentDescription = "Increase",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = { onChange((value - 1).coerceIn(min, max)) }) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ArrowDownward,
                    contentDescription = "Decrease",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TypeChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Medium,
            color = if (isSelected) White else TextColor
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) PrimaryBlue else MediumGray)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun DayChip(
    day: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = day,
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) White else TextColor
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) PrimaryBlue else CardBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

@Composable
private fun ColorDot(
    color: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.parseColor(color))
            .clickable(onClick = onClick)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, White, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            )
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(2.dp, White, RoundedCornerShape(10.dp))
                    .align(Alignment.Center)
            )
        }
    }
}
