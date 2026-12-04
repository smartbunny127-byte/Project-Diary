package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessStage
import com.example.data.model.StageStatus
import com.example.ui.components.EditorialCarouselBanner
import com.example.ui.components.SharpProgressBar
import com.example.ui.components.SharpSectionHeader
import com.example.ui.components.StageStatusChip
import com.example.ui.viewmodel.WorkspaceSnapshot
import com.example.util.DateKeyUtils
import com.example.util.InrFormatter

@Composable
fun StagesScreen(
    snapshot: WorkspaceSnapshot,
    onCycleStatus: (BusinessStage) -> Unit,
    onAddStageClick: () -> Unit,
    onEditStageClick: (BusinessStage) -> Unit,
    onDeleteStageClick: (BusinessStage) -> Unit,
    onEditBusinessProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalStages = snapshot.stages.size
    val stageProgress = if (totalStages > 0) snapshot.completedStagesCount.toFloat() / totalStages else 0f
    val budget = snapshot.profile.capitalBudgetInr
    val spent = snapshot.totalSpentInr
    val remaining = budget - spent

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Compact Swipeable Editorial Carousel
        item {
            EditorialCarouselBanner(heightDp = 152)
        }

        // Charcoal Black Executive Setup Ledger Card (sharp 2dp)
        item {
            Surface(
                onClick = onEditBusinessProfileClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stages_summary_card"),
                shape = RoundedCornerShape(2.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SETTING-UP CAPITAL CONTROL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD1B78A),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = InrFormatter.format(spent),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (budget > 0.0) {
                                    "OF ${InrFormatter.format(budget)}"
                                } else {
                                    "SET CAPITAL BUDGET"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                            )
                            if (budget > 0.0) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (remaining >= 0.0) {
                                        "${InrFormatter.format(remaining)} left"
                                    } else {
                                        "${InrFormatter.format(-remaining)} over"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (remaining >= 0.0) Color(0xFFD1B78A) else Color(0xFFEBA09E),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "LICENCES & SETUP STAGES",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                            )
                            Text(
                                text = "${snapshot.completedStagesCount} / $totalStages DONE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD1B78A),
                            )
                        }
                        SharpProgressBar(
                            progress = stageProgress,
                            fillColor = Color(0xFFD1B78A),
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                        )
                    }
                }
            }
        }

        // Section Header (clean, zero filter clutter)
        item {
            SharpSectionHeader(
                title = "Licences & Registrations",
                trailing = if (snapshot.totalEstimatedStageFeesInr > 0.0) {
                    "EST. ${InrFormatter.format(snapshot.totalEstimatedStageFeesInr)}"
                } else {
                    "$totalStages STAGES"
                },
            )
        }

        if (snapshot.stages.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Gavel,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "Map your setup licences & approvals",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Add registrations like GST, Udyam MSME, Trade Licence, Shop Act, FSSAI, or Bank Current Account to track status and expected fees.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onAddStageClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("empty_add_stage_button"),
                            shape = RoundedCornerShape(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add First Stage or Licence")
                        }
                    }
                }
            }
        } else {
            items(items = snapshot.stages, key = { it.id }) { stage ->
                StageLedgerCard(
                    stage = stage,
                    onCycleStatus = { onCycleStatus(stage) },
                    onEdit = { onEditStageClick(stage) },
                    onDelete = { onDeleteStageClick(stage) },
                )
            }
        }
    }
}

@Composable
private fun StageLedgerCard(
    stage: BusinessStage,
    onCycleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val status = StageStatus.fromRaw(stage.status)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stage_card_${stage.id}"),
        shape = RoundedCornerShape(2.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stage.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (stage.authority.isNotBlank()) {
                        Text(
                            text = stage.authority,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StageStatusChip(
                    status = status,
                    onClick = onCycleStatus,
                    modifier = Modifier.testTag("stage_status_${stage.id}"),
                )
            }

            if (stage.notes.isNotBlank()) {
                Text(
                    text = stage.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (stage.estimatedCostInr > 0.0) {
                        Text(
                            text = "EST. ${InrFormatter.format(stage.estimatedCostInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    if (stage.dueDateKey.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = DateKeyUtils.formatReadable(stage.dueDateKey),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("edit_stage_${stage.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit stage",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("delete_stage_${stage.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete stage",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
