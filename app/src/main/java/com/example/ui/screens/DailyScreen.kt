package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DailyActivity
import com.example.data.model.DailyTask
import com.example.data.model.FocusState
import com.example.ui.components.SharpSectionHeader
import com.example.ui.viewmodel.WorkspaceSnapshot
import com.example.util.DateKeyUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyScreen(
    snapshot: WorkspaceSnapshot,
    selectedDateKey: String,
    onSelectDateKey: (String) -> Unit,
    onAddTaskClick: (String) -> Unit,
    onToggleTask: (DailyTask) -> Unit,
    onEditTaskClick: (DailyTask) -> Unit,
    onDeleteTaskClick: (DailyTask) -> Unit,
    onAddActivityClick: (String) -> Unit,
    onEditActivityClick: (DailyActivity) -> Unit,
    onDeleteActivityClick: (DailyActivity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { DateKeyUtils.todayKey() }
    val tomorrow = remember { DateKeyUtils.tomorrowKey() }
    var showDatePicker by remember { mutableStateOf(false) }

    val dayTasks = remember(snapshot.allTasks, selectedDateKey) {
        snapshot.allTasks.filter { it.dateKey == selectedDateKey }
    }
    val completedTasks = dayTasks.count { it.completed }
    val dayActivities = remember(snapshot.allActivities, selectedDateKey) {
        snapshot.allActivities.filter { it.dateKey == selectedDateKey }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Sharp Day Selector Strip: Today | Tomorrow | Pick Date
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DayQuickTab(
                        label = stringResource(R.string.today_label),
                        selected = selectedDateKey == today,
                        onClick = { onSelectDateKey(today) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("day_tab_today"),
                    )
                    DayQuickTab(
                        label = stringResource(R.string.tomorrow_label),
                        selected = selectedDateKey == tomorrow,
                        onClick = { onSelectDateKey(tomorrow) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("day_tab_tomorrow"),
                    )
                    Surface(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("day_tab_pick_date"),
                        shape = RoundedCornerShape(2.dp),
                        color = if (selectedDateKey != today && selectedDateKey != tomorrow) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (selectedDateKey != today && selectedDateKey != tomorrow) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.pick_date_label),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }

                Text(
                    text = DateKeyUtils.formatWeekdayDate(selectedDateKey),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // Section 1: To-Do List for Selected Day
        item {
            SharpSectionHeader(
                title = "To-Do List",
                trailing = "$completedTasks / ${dayTasks.size} DONE",
            )
        }

        if (dayTasks.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No tasks scheduled",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Plan office visits, calls, or paperwork for this day.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = { onAddTaskClick(selectedDateKey) },
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("inline_add_task_button"),
                            shape = RoundedCornerShape(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
            }
        } else {
            items(items = dayTasks, key = { it.id }) { task ->
                DailyTaskRowCard(
                    task = task,
                    onToggle = { onToggleTask(task) },
                    onEdit = { onEditTaskClick(task) },
                    onDelete = { onDeleteTaskClick(task) },
                )
            }

            item {
                OutlinedButton(
                    onClick = { onAddTaskClick(selectedDateKey) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("add_more_task_button"),
                    shape = RoundedCornerShape(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Task for ${DateKeyUtils.formatReadable(selectedDateKey)}")
                }
            }
        }

        // Section 2: Daily Activities & Self-Awareness Log
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SharpSectionHeader(
                title = "Daily Activities & Reflection",
                trailing = "${dayActivities.size} LOGS",
            )
        }

        if (dayActivities.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No activity logged",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Record meetings, filing updates, or founder notes for self-awareness.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = { onAddActivityClick(selectedDateKey) },
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("inline_add_activity_button"),
                            shape = RoundedCornerShape(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Log")
                        }
                    }
                }
            }
        } else {
            items(items = dayActivities, key = { it.id }) { activity ->
                DailyActivityCard(
                    activity = activity,
                    onEdit = { onEditActivityClick(activity) },
                    onDelete = { onDeleteActivityClick(activity) },
                )
            }

            item {
                OutlinedButton(
                    onClick = { onAddActivityClick(selectedDateKey) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("add_more_activity_button"),
                    shape = RoundedCornerShape(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Another Activity")
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateKeyUtils.toMillis(selectedDateKey),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(2.dp),
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onSelectDateKey(DateKeyUtils.fromMillis(millis))
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun DayQuickTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(2.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
fun DailyTaskRowCard(
    task: DailyTask,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(2.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Sharp 2dp architectural checkbox with 48dp accessible hit box via clickable padding
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        if (task.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(2.dp),
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (task.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(2.dp),
                    )
                    .clickable(onClick = onToggle)
                    .testTag("toggle_task_${task.id}"),
                contentAlignment = Alignment.Center,
            ) {
                if (task.completed) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Task completed",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onToggle),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.completed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                if (task.timeSlot.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = task.timeSlot,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                if (task.notes.isNotBlank()) {
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit task",
                        modifier = Modifier.size(17.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete task",
                        modifier = Modifier.size(17.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyActivityCard(
    activity: DailyActivity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val focus = FocusState.fromRaw(activity.focusState)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("activity_card_${activity.id}"),
        shape = RoundedCornerShape(2.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = focus.label.uppercase(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit activity",
                            modifier = Modifier.size(17.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete activity",
                            modifier = Modifier.size(17.dp),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            Text(
                text = activity.title,
                style = MaterialTheme.typography.titleMedium,
            )

            if (activity.details.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Text(
                    text = activity.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
