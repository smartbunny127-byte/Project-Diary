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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyTask
import com.example.data.model.StageStatus
import com.example.ui.components.SharpSectionHeader
import com.example.ui.viewmodel.WorkspaceSnapshot
import com.example.util.DateKeyUtils
import com.example.util.InrFormatter

@Composable
fun PlannerScreen(
    snapshot: WorkspaceSnapshot,
    yearMonth: Pair<Int, Int>,
    selectedDateKey: String,
    onShiftMonth: (Int) -> Unit,
    onSelectDateKey: (String) -> Unit,
    onToggleTask: (DailyTask) -> Unit,
    onEditTask: (DailyTask) -> Unit,
    onDeleteTask: (DailyTask) -> Unit,
    onAddTaskForSelectedDay: (String) -> Unit,
    onAddCostForSelectedDay: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (year, month) = yearMonth
    val todayKey = remember { DateKeyUtils.todayKey() }
    val monthPrefix = remember(year, month) { DateKeyUtils.monthPrefix(year, month) }
    val monthTitle = remember(year, month) { DateKeyUtils.formatMonthTitle(year, month) }
    val cells = remember(year, month) { DateKeyUtils.buildMonthGrid(year, month) }

    val monthSpentInr = remember(snapshot.allCosts, monthPrefix) {
        snapshot.allCosts.filter { it.dateKey.startsWith(monthPrefix) }.sumOf { it.amountInr }
    }
    val monthTasks = remember(snapshot.allTasks, monthPrefix) {
        snapshot.allTasks.filter { it.dateKey.startsWith(monthPrefix) }
    }
    val monthDoneTasks = monthTasks.count { it.completed }

    val selectedTasks = remember(snapshot.allTasks, selectedDateKey) {
        snapshot.allTasks.filter { it.dateKey == selectedDateKey }
    }
    val selectedStagesDue = remember(snapshot.stages, selectedDateKey) {
        snapshot.stages.filter { it.dueDateKey == selectedDateKey }
    }
    val selectedCosts = remember(snapshot.allCosts, selectedDateKey) {
        snapshot.allCosts.filter { it.dateKey == selectedDateKey }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Monthly Overview Strip
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(2.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "MONTH SPEND (INR)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
                        )
                        Text(
                            text = InrFormatter.format(monthSpentInr),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PLANNED TASKS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
                        )
                        Text(
                            text = "$monthDoneTasks / ${monthTasks.size} Done",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }

        // Architectural Monthly Calendar Card (0dp / 2dp sharp borders)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(2.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onShiftMonth(-1) },
                            modifier = Modifier.testTag("planner_prev_month"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = "Previous month",
                            )
                        }
                        Text(
                            text = monthTitle.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        IconButton(
                            onClick = { onShiftMonth(1) },
                            modifier = Modifier.testTag("planner_next_month"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Next month",
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 7-column sharp grid
                    cells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            week.forEach { cell ->
                                val isSelected = cell.dateKey == selectedDateKey
                                val isToday = cell.dateKey == todayKey
                                val marker = snapshot.dayMarkers[cell.dateKey]

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .background(
                                            when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                isToday -> MaterialTheme.colorScheme.surfaceContainer
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            shape = RoundedCornerShape(0.dp),
                                        )
                                        .border(
                                            width = if (isToday && !isSelected) 1.dp else 0.5.dp,
                                            color = if (isToday || isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                            },
                                        )
                                        .clickable { onSelectDateKey(cell.dateKey) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = cell.dayNumber.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                !cell.inCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (marker?.hasTasks == true) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(width = 6.dp, height = 2.dp)
                                                        .background(
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.primary,
                                                        ),
                                                )
                                            }
                                            if (marker?.hasStageDue == true || marker?.hasCostOrActivity == true) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(width = 6.dp, height = 2.dp)
                                                        .background(MaterialTheme.colorScheme.secondary),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }

        // Selected Day Agenda
        item {
            SharpSectionHeader(
                title = "Agenda · ${DateKeyUtils.formatWeekdayDate(selectedDateKey)}",
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onAddTaskForSelectedDay(selectedDateKey) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("planner_add_task_button"),
                    shape = RoundedCornerShape(2.dp),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add To-Do")
                }
                OutlinedButton(
                    onClick = { onAddCostForSelectedDay(selectedDateKey) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("planner_add_cost_button"),
                    shape = RoundedCornerShape(2.dp),
                ) {
                    Icon(Icons.Outlined.CurrencyRupee, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Cost")
                }
            }
        }

        if (selectedStagesDue.isNotEmpty()) {
            items(items = selectedStagesDue, key = { "due_${it.id}" }) { stage ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STAGE TARGET DATE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = stage.title,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Text(
                            text = StageStatus.fromRaw(stage.status).label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }

        if (selectedTasks.isNotEmpty()) {
            items(items = selectedTasks, key = { "pt_${it.id}" }) { task ->
                DailyTaskRowCard(
                    task = task,
                    onToggle = { onToggleTask(task) },
                    onEdit = { onEditTask(task) },
                    onDelete = { onDeleteTask(task) },
                )
            }
        }

        if (selectedCosts.isNotEmpty()) {
            items(items = selectedCosts, key = { "pc_${it.id}" }) { cost ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SETUP EXPENSE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(text = cost.title, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = InrFormatter.format(cost.amountInr),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        if (selectedTasks.isEmpty() && selectedStagesDue.isEmpty() && selectedCosts.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = "Nothing scheduled on ${DateKeyUtils.formatReadable(selectedDateKey)} yet.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
