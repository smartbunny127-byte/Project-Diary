package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessStage
import com.example.data.model.CostBucket
import com.example.data.model.DailyActivity
import com.example.data.model.DailyTask
import com.example.data.model.FocusState
import com.example.data.model.PaymentMode
import com.example.data.model.SetupCost
import com.example.data.model.StageStatus
import com.example.util.DateKeyUtils
import java.io.File

@Composable
private fun SharpChoiceButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(2.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StageEditorSheet(
    existing: BusinessStage?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        authority: String,
        status: StageStatus,
        estimatedCostInr: Double,
        dueDateKey: String,
        notes: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var authority by remember(existing) { mutableStateOf(existing?.authority.orEmpty()) }
    var status by remember(existing) {
        mutableStateOf(existing?.let { StageStatus.fromRaw(it.status) } ?: StageStatus.PENDING)
    }
    var costText by remember(existing) {
        mutableStateOf(existing?.estimatedCostInr?.takeIf { it > 0.0 }?.toLong()?.toString().orEmpty())
    }
    var dueDateKey by remember(existing) { mutableStateOf(existing?.dueDateKey.orEmpty()) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(2.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (existing == null) "Add Licence / Setup Stage" else "Edit Stage",
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stage_title_input"),
                label = { Text("Stage or Licence Name *") },
                placeholder = { Text("e.g., GST Registration, Trade Licence, Udyam MSME") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )

            OutlinedTextField(
                value = authority,
                onValueChange = { authority = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Authority / Portal / Office") },
                placeholder = { Text("e.g., MCA Portal, Municipal Office, CA Desk") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "STATUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StageStatus.entries.forEach { option ->
                        SharpChoiceButton(
                            label = option.label,
                            selected = status == option,
                            onClick = { status = option },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = costText,
                onValueChange = { raw -> costText = raw.filter { it.isDigit() || it == '.' } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Estimated Fee (INR ₹)") },
                leadingIcon = { Icon(Icons.Outlined.CurrencyRupee, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            Surface(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(2.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (dueDateKey.isBlank()) "Target Date (Optional)" else "Target: ${DateKeyUtils.formatReadable(dueDateKey)}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (dueDateKey.isNotBlank()) {
                        TextButton(onClick = { dueDateKey = "" }) { Text("Clear") }
                    } else {
                        Text("Pick", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Required Documents / Reference No.") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            Button(
                onClick = {
                    onSave(title, authority, status, costText.toDoubleOrNull() ?: 0.0, dueDateKey, notes)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_stage_button"),
                shape = RoundedCornerShape(2.dp),
            ) {
                Text(if (existing == null) "Save Stage" else "Update Stage")
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (dueDateKey.isNotBlank()) DateKeyUtils.toMillis(dueDateKey) else System.currentTimeMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(2.dp),
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dueDateKey = DateKeyUtils.fromMillis(it) }
                        showDatePicker = false
                    },
                ) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) { DatePicker(state = pickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    existing: DailyTask?,
    defaultDateKey: String,
    onDismiss: () -> Unit,
    onSave: (title: String, dateKey: String, completed: Boolean, timeSlot: String, notes: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var dateKey by remember(existing, defaultDateKey) { mutableStateOf(existing?.dateKey ?: defaultDateKey) }
    var timeSlot by remember(existing) { mutableStateOf(existing?.timeSlot.orEmpty()) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(2.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (existing == null) "Schedule To-Do" else "Edit To-Do",
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input"),
                label = { Text("Task *") },
                placeholder = { Text("e.g., Submit lease agreement for GST verification") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            // Quick Date Switcher: Today / Tomorrow / Pick Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val today = DateKeyUtils.todayKey()
                val tomorrow = DateKeyUtils.tomorrowKey()
                SharpChoiceButton("Today", dateKey == today) { dateKey = today }
                SharpChoiceButton("Tomorrow", dateKey == tomorrow) { dateKey = tomorrow }
                SharpChoiceButton(
                    label = if (dateKey != today && dateKey != tomorrow) DateKeyUtils.formatReadable(dateKey) else "Pick Date",
                    selected = dateKey != today && dateKey != tomorrow,
                ) { showDatePicker = true }
            }

            OutlinedTextField(
                value = timeSlot,
                onValueChange = { timeSlot = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Time Slot (Optional)") },
                placeholder = { Text("e.g., 10:30 AM") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes / Checklist (Optional)") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            Button(
                onClick = { onSave(title, dateKey, existing?.completed ?: false, timeSlot, notes) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_task_button"),
                shape = RoundedCornerShape(2.dp),
            ) {
                Text(if (existing == null) "Save Task" else "Update Task")
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = DateKeyUtils.toMillis(dateKey))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(2.dp),
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateKey = DateKeyUtils.fromMillis(it) }
                        showDatePicker = false
                    },
                ) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) { DatePicker(state = pickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActivityEditorSheet(
    existing: DailyActivity?,
    defaultDateKey: String,
    onDismiss: () -> Unit,
    onSave: (title: String, details: String, dateKey: String, focusState: FocusState) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var details by remember(existing) { mutableStateOf(existing?.details.orEmpty()) }
    var dateKey by remember(existing, defaultDateKey) { mutableStateOf(existing?.dateKey ?: defaultDateKey) }
    var focus by remember(existing) {
        mutableStateOf(existing?.let { FocusState.fromRaw(it.focusState) } ?: FocusState.FOCUSED)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(2.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (existing == null) "Log Daily Activity" else "Edit Daily Activity",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = DateKeyUtils.formatWeekdayDate(dateKey),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_title_input"),
                label = { Text("Activity Headline *") },
                placeholder = { Text("e.g., Met CA for LLP incorporation filing") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SELF-AWARENESS STATE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FocusState.entries.forEach { state ->
                        SharpChoiceButton(
                            label = state.label,
                            selected = focus == state,
                            onClick = { focus = state },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes & Takeaways") },
                placeholder = { Text("Progress made, blockers encountered, next follow-ups…") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            Button(
                onClick = { onSave(title, details, dateKey, focus) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_activity_button"),
                shape = RoundedCornerShape(2.dp),
            ) {
                Text(if (existing == null) "Save Log" else "Update Log")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CostEditorSheet(
    existing: SetupCost?,
    defaultDateKey: String,
    onDismiss: () -> Unit,
    onPickReceiptUri: (Uri, (String?) -> Unit) -> Unit,
    onSave: (
        title: String,
        amountInr: Double,
        bucket: CostBucket,
        paymentMode: PaymentMode,
        dateKey: String,
        notes: String,
        receiptPath: String?,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var amountText by remember(existing) {
        mutableStateOf(existing?.amountInr?.takeIf { it > 0.0 }?.toString().orEmpty())
    }
    var bucket by remember(existing) {
        mutableStateOf(existing?.let { CostBucket.fromRaw(it.bucket) } ?: CostBucket.LICENCES)
    }
    var mode by remember(existing) {
        mutableStateOf(existing?.let { PaymentMode.fromRaw(it.paymentMode) } ?: PaymentMode.UPI)
    }
    var dateKey by remember(existing, defaultDateKey) { mutableStateOf(existing?.dateKey ?: defaultDateKey) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var receiptPath by remember(existing) { mutableStateOf(existing?.receiptLocalPath) }
    var showDatePicker by remember { mutableStateOf(false) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickReceiptUri(uri) { saved -> if (saved != null) receiptPath = saved }
        }
    }

    val amount = amountText.toDoubleOrNull()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(2.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (existing == null) "Log Setting-Up Cost" else "Edit Setting-Up Cost",
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw -> amountText = raw.filter { it.isDigit() || it == '.' } },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cost_amount_input"),
                label = { Text("Amount in INR (₹) *") },
                leadingIcon = { Icon(Icons.Outlined.CurrencyRupee, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cost_title_input"),
                label = { Text("Expense Description *") },
                placeholder = { Text("e.g., Digital Signature & MCA Challan") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "COST BUCKET",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CostBucket.entries.forEach { option ->
                        SharpChoiceButton(option.label, bucket == option) { bucket = option }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "PAYMENT MODE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PaymentMode.entries.forEach { option ->
                        SharpChoiceButton(option.label, mode == option) { mode = option }
                    }
                }
            }

            Surface(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(2.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Date: ${DateKeyUtils.formatReadable(dateKey)}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Change", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Bill / Challan Notes (Optional)") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            if (receiptPath != null) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = File(receiptPath!!),
                        contentDescription = "Attached receipt",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentScale = ContentScale.Crop,
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        shape = RoundedCornerShape(2.dp),
                        color = Color(0xFF161616).copy(alpha = 0.8f),
                        contentColor = Color(0xFFF7F4EC),
                    ) {
                        IconButton(onClick = { receiptPath = null }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove receipt")
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("attach_cost_receipt_button"),
                    shape = RoundedCornerShape(2.dp),
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Attach Bill / Challan Photo")
                }
            }

            Button(
                onClick = {
                    onSave(title, amount ?: 0.0, bucket, mode, dateKey, notes, receiptPath)
                },
                enabled = title.isNotBlank() && amount != null && amount > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_cost_button"),
                shape = RoundedCornerShape(2.dp),
            ) {
                Text(if (existing == null) "Record INR Expense" else "Update Expense")
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = DateKeyUtils.toMillis(dateKey))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(2.dp),
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateKey = DateKeyUtils.fromMillis(it) }
                        showDatePicker = false
                    },
                ) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) { DatePicker(state = pickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessProfileSheet(
    profile: BusinessProfile,
    userEmail: String,
    onDismiss: () -> Unit,
    onSave: (businessName: String, founderName: String, capitalBudgetInr: Double) -> Unit,
    onSignOut: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var businessName by remember(profile) { mutableStateOf(profile.businessName) }
    var founderName by remember(profile) { mutableStateOf(profile.founderName) }
    var budgetText by remember(profile) {
        mutableStateOf(profile.capitalBudgetInr.takeIf { it > 0.0 }?.toLong()?.toString().orEmpty())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(2.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Business Setup & Account",
                style = MaterialTheme.typography.headlineSmall,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(2.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (userEmail.equals("smartbunny127@gmail.com", ignoreCase = true)) {
                            "WORKSPACE ADMIN · GOOGLE ACCOUNT"
                        } else {
                            "SIGNED IN WITH GOOGLE"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = userEmail.ifBlank { "Signed-in founder" },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            OutlinedTextField(
                value = businessName,
                onValueChange = { businessName = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_business_name_input"),
                label = { Text("Business / Venture Name") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )

            OutlinedTextField(
                value = founderName,
                onValueChange = { founderName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Founder Name") },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )

            OutlinedTextField(
                value = budgetText,
                onValueChange = { raw -> budgetText = raw.filter { it.isDigit() || it == '.' } },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_budget_input"),
                label = { Text("Target Setting-Up Capital Budget (INR ₹)") },
                leadingIcon = { Icon(Icons.Outlined.CurrencyRupee, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(2.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            Button(
                onClick = {
                    onSave(businessName, founderName, budgetText.toDoubleOrNull() ?: 0.0)
                },
                enabled = businessName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_business_profile_button"),
                shape = RoundedCornerShape(2.dp),
            ) {
                Text("Save Business Settings")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(2.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out))
            }
        }
    }
}
