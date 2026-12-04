package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CostBucket
import com.example.data.model.PaymentMode
import com.example.data.model.SetupCost
import com.example.ui.components.SharpProgressBar
import com.example.ui.components.SharpSectionHeader
import com.example.ui.viewmodel.WorkspaceSnapshot
import com.example.util.DateKeyUtils
import com.example.util.InrFormatter
import java.io.File

@Composable
fun CostsScreen(
    snapshot: WorkspaceSnapshot,
    onAddCostClick: () -> Unit,
    onEditCostClick: (SetupCost) -> Unit,
    onDeleteCostClick: (SetupCost) -> Unit,
    onEditBudgetClick: () -> Unit,
    onExportLedgerClick: () -> Unit,
    onReceiptClick: (path: String, caption: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spent = snapshot.totalSpentInr
    val budget = snapshot.profile.capitalBudgetInr
    val ratio = if (budget > 0.0) (spent / budget).toFloat() else 0f
    val remaining = budget - spent

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Charcoal Black Capital Control Header
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(2.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TOTAL SETTING-UP COST (INR)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD1B78A),
                        )
                        Text(
                            text = "${snapshot.allCosts.size} ENTRIES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f),
                        )
                    }

                    Text(
                        text = InrFormatter.format(spent),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )

                    if (budget > 0.0) {
                        SharpProgressBar(
                            progress = ratio,
                            fillColor = if (remaining < 0.0) Color(0xFFEBA09E) else Color(0xFFD1B78A),
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Budget ${InrFormatter.format(budget)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                            )
                            Text(
                                text = if (remaining >= 0.0) {
                                    "${InrFormatter.format(remaining)} available"
                                } else {
                                    "${InrFormatter.format(-remaining)} over budget"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (remaining >= 0.0) Color(0xFFD1B78A) else Color(0xFFEBA09E),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onEditBudgetClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("edit_capital_budget_button"),
                            shape = RoundedCornerShape(2.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = if (budget > 0.0) "Edit Budget" else "Set Budget",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        OutlinedButton(
                            onClick = onExportLedgerClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("export_ledger_button"),
                            shape = RoundedCornerShape(2.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.35f)),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.export_ledger),
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        // Clean Setup Allocation Breakdown (no filter chip clutter)
        if (snapshot.bucketTotals.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(2.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "COST ALLOCATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        snapshot.bucketTotals.forEach { item ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = item.bucket.label,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = InrFormatter.format(item.totalInr),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                SharpProgressBar(
                                    progress = item.share,
                                    fillColor = Color(item.bucket.accentHex),
                                    trackColor = MaterialTheme.colorScheme.surfaceContainer,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SharpSectionHeader(
                title = "Expense Ledger",
                trailing = "${snapshot.allCosts.size} RECORDS",
            )
        }

        if (snapshot.allCosts.isEmpty()) {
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
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "Start your setting-up cost ledger",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Record licence challans, CA retainers, deposits, and equipment costs in INR to stay in full financial control.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onAddCostClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("empty_add_cost_button"),
                            shape = RoundedCornerShape(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log First INR Expense")
                        }
                    }
                }
            }
        } else {
            items(items = snapshot.allCosts, key = { it.id }) { cost ->
                SetupCostCard(
                    cost = cost,
                    onEdit = { onEditCostClick(cost) },
                    onDelete = { onDeleteCostClick(cost) },
                    onReceiptClick = { path ->
                        onReceiptClick(path, "${cost.title} · ${InrFormatter.format(cost.amountInr)}")
                    },
                )
            }
        }
    }
}

@Composable
private fun SetupCostCard(
    cost: SetupCost,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReceiptClick: (String) -> Unit,
) {
    val bucket = CostBucket.fromRaw(cost.bucket)
    val mode = PaymentMode.fromRaw(cost.paymentMode)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cost_card_${cost.id}"),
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
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cost.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${bucket.label} · ${mode.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = InrFormatter.format(cost.amountInr),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = DateKeyUtils.formatReadable(cost.dateKey),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (cost.notes.isNotBlank()) {
                Text(
                    text = cost.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (!cost.receiptLocalPath.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .clickable { onReceiptClick(cost.receiptLocalPath) }
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AsyncImage(
                        model = File(cost.receiptLocalPath),
                        contentDescription = "Receipt thumbnail for ${cost.title}",
                        modifier = Modifier.size(44.dp),
                        contentScale = ContentScale.Crop,
                    )
                    Text(
                        text = "View attached receipt",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit expense",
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
                        contentDescription = "Delete expense",
                        modifier = Modifier.size(17.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
