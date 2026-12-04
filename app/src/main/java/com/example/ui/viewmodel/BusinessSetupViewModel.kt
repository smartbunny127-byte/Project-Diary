package com.example.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessStage
import com.example.data.model.CostBucket
import com.example.data.model.DailyActivity
import com.example.data.model.DailyTask
import com.example.data.model.FocusState
import com.example.data.model.PaymentMode
import com.example.data.model.SetupCost
import com.example.data.model.StageStatus
import com.example.data.repository.BusinessSetupRepository
import com.example.util.DateKeyUtils
import com.example.util.InrFormatter
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    STAGES,
    DAILY,
    PLANNER,
    COSTS,
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class BucketTotal(
    val bucket: CostBucket,
    val totalInr: Double,
    val share: Float,
)

data class DayMarkers(
    val hasTasks: Boolean = false,
    val hasPendingTasks: Boolean = false,
    val hasStageDue: Boolean = false,
    val hasCostOrActivity: Boolean = false,
)

data class WorkspaceSnapshot(
    val profile: BusinessProfile = BusinessProfile(),
    val stages: List<BusinessStage> = emptyList(),
    val allTasks: List<DailyTask> = emptyList(),
    val allActivities: List<DailyActivity> = emptyList(),
    val allCosts: List<SetupCost> = emptyList(),
    val totalSpentInr: Double = 0.0,
    val totalEstimatedStageFeesInr: Double = 0.0,
    val completedStagesCount: Int = 0,
    val bucketTotals: List<BucketTotal> = emptyList(),
    val dayMarkers: Map<String, DayMarkers> = emptyMap(),
)

class BusinessSetupViewModel(
    private val repository: BusinessSetupRepository,
    private val currentUserId: String,
    private val defaultFounderName: String,
) : ViewModel() {

    private val _activeTab = MutableStateFlow(AppTab.STAGES)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedDateKey = MutableStateFlow(DateKeyUtils.todayKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _plannerYearMonth = MutableStateFlow(DateKeyUtils.currentYearMonth())
    val plannerYearMonth: StateFlow<Pair<Int, Int>> = _plannerYearMonth.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, defaultFounderName)
        }
    }

    val workspaceState: StateFlow<UiState<WorkspaceSnapshot>> = combine(
        repository.observeProfile(currentUserId),
        repository.observeStages(currentUserId),
        repository.observeDailyTasks(currentUserId),
        repository.observeDailyActivities(currentUserId),
        repository.observeSetupCosts(currentUserId),
    ) { profile, rawStages, rawTasks, rawActivities, rawCosts ->
        val sortedStages = rawStages.sortedWith(
            compareBy<BusinessStage> {
                when (StageStatus.fromRaw(it.status)) {
                    StageStatus.IN_PROGRESS -> 0
                    StageStatus.PENDING -> 1
                    StageStatus.COMPLETED -> 2
                }
            }.thenByDescending { it.createdAt ?: Timestamp(0, 0) },
        )
        val sortedTasks = rawTasks.sortedWith(
            compareBy<DailyTask> { it.completed }
                .thenBy { it.dateKey }
                .thenBy { it.timeSlot }
                .thenBy { it.createdAt ?: Timestamp(0, 0) },
        )
        val sortedActivities = rawActivities.sortedWith(
            compareByDescending<DailyActivity> { it.dateKey }
                .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
        )
        val sortedCosts = rawCosts.sortedWith(
            compareByDescending<SetupCost> { it.dateKey }
                .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
        )

        val totalSpent = sortedCosts.sumOf { it.amountInr }
        val estimatedFees = sortedStages.sumOf { it.estimatedCostInr }
        val completedStages = sortedStages.count { StageStatus.fromRaw(it.status) == StageStatus.COMPLETED }

        val bucketTotals = sortedCosts
            .groupBy { CostBucket.fromRaw(it.bucket) }
            .map { (bucket, entries) ->
                val sum = entries.sumOf { it.amountInr }
                BucketTotal(
                    bucket = bucket,
                    totalInr = sum,
                    share = if (totalSpent > 0.0) (sum / totalSpent).toFloat() else 0f,
                )
            }
            .sortedByDescending { it.totalInr }

        val markers = mutableMapOf<String, DayMarkers>()
        sortedTasks.forEach { t ->
            val current = markers[t.dateKey] ?: DayMarkers()
            markers[t.dateKey] = current.copy(
                hasTasks = true,
                hasPendingTasks = current.hasPendingTasks || !t.completed,
            )
        }
        sortedStages.forEach { s ->
            if (s.dueDateKey.length == 10) {
                val current = markers[s.dueDateKey] ?: DayMarkers()
                markers[s.dueDateKey] = current.copy(hasStageDue = true)
            }
        }
        sortedActivities.forEach { a ->
            val current = markers[a.dateKey] ?: DayMarkers()
            markers[a.dateKey] = current.copy(hasCostOrActivity = true)
        }
        sortedCosts.forEach { c ->
            val current = markers[c.dateKey] ?: DayMarkers()
            markers[c.dateKey] = current.copy(hasCostOrActivity = true)
        }

        WorkspaceSnapshot(
            profile = profile ?: BusinessProfile(
                userId = currentUserId,
                businessName = "New Business Setup",
                founderName = defaultFounderName.ifBlank { "Founder" },
                capitalBudgetInr = 0.0,
            ),
            stages = sortedStages,
            allTasks = sortedTasks,
            allActivities = sortedActivities,
            allCosts = sortedCosts,
            totalSpentInr = totalSpent,
            totalEstimatedStageFeesInr = estimatedFees,
            completedStagesCount = completedStages,
            bucketTotals = bucketTotals,
            dayMarkers = markers,
        )
    }
        .map<WorkspaceSnapshot, UiState<WorkspaceSnapshot>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing workspace", root)
            emit(UiState.Error(root.message ?: "Unable to sync your business ledger."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Loading,
        )

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectDateKey(dateKey: String) {
        _selectedDateKey.value = dateKey
        // Keep monthly planner aligned if user picks a date in another month
        val parts = dateKey.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            if (y != null && m != null && m in 1..12) {
                _plannerYearMonth.value = y to (m - 1)
            }
        }
    }

    fun shiftPlannerMonth(delta: Int) {
        val (y, m) = _plannerYearMonth.value
        _plannerYearMonth.value = DateKeyUtils.shiftYearMonth(y, m, delta)
    }

    fun updateProfile(businessName: String, founderName: String, capitalBudgetInr: Double) {
        viewModelScope.launch {
            repository.updateProfile(currentUserId, businessName, founderName, capitalBudgetInr)
                .onSuccess { _events.tryEmit("Business profile updated") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update profile") }
        }
    }

    fun saveStage(
        existingId: String?,
        title: String,
        authority: String,
        status: StageStatus,
        estimatedCostInr: Double,
        dueDateKey: String,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.saveStage(
                userId = currentUserId,
                existingId = existingId,
                title = title,
                authority = authority,
                status = status,
                estimatedCostInr = estimatedCostInr,
                dueDateKey = dueDateKey,
                notes = notes,
            ).onSuccess {
                _events.tryEmit(if (existingId == null) "Stage added" else "Stage updated")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not save stage")
            }
        }
    }

    fun cycleStageStatus(stage: BusinessStage) {
        val next = StageStatus.fromRaw(stage.status).next()
        viewModelScope.launch {
            repository.updateStageStatus(currentUserId, stage.id, next)
                .onSuccess { _events.tryEmit("${stage.title}: ${next.label}") }
                .onFailure { _events.tryEmit("Could not update status") }
        }
    }

    fun deleteStage(stage: BusinessStage) {
        viewModelScope.launch {
            repository.deleteStage(currentUserId, stage.id)
                .onSuccess { _events.tryEmit("Stage removed") }
                .onFailure { _events.tryEmit("Could not delete stage") }
        }
    }

    fun saveDailyTask(
        existingId: String?,
        title: String,
        dateKey: String,
        completed: Boolean,
        timeSlot: String,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.saveDailyTask(
                userId = currentUserId,
                existingId = existingId,
                title = title,
                dateKey = dateKey,
                completed = completed,
                timeSlot = timeSlot,
                notes = notes,
            ).onSuccess {
                _events.tryEmit(if (existingId == null) "Task scheduled for ${DateKeyUtils.formatReadable(dateKey)}" else "Task updated")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not save task")
            }
        }
    }

    fun toggleDailyTask(task: DailyTask) {
        viewModelScope.launch {
            repository.toggleDailyTask(currentUserId, task.id, !task.completed)
                .onFailure { _events.tryEmit("Could not update task") }
        }
    }

    fun deleteDailyTask(task: DailyTask) {
        viewModelScope.launch {
            repository.deleteDailyTask(currentUserId, task.id)
                .onSuccess { _events.tryEmit("Task deleted") }
                .onFailure { _events.tryEmit("Could not delete task") }
        }
    }

    fun saveDailyActivity(
        existingId: String?,
        title: String,
        details: String,
        dateKey: String,
        focusState: FocusState,
    ) {
        viewModelScope.launch {
            repository.saveDailyActivity(
                userId = currentUserId,
                existingId = existingId,
                title = title,
                details = details,
                dateKey = dateKey,
                focusState = focusState,
            ).onSuccess {
                _events.tryEmit(if (existingId == null) "Activity logged" else "Activity updated")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not save activity")
            }
        }
    }

    fun deleteDailyActivity(activity: DailyActivity) {
        viewModelScope.launch {
            repository.deleteDailyActivity(currentUserId, activity.id)
                .onSuccess { _events.tryEmit("Activity removed") }
                .onFailure { _events.tryEmit("Could not delete activity") }
        }
    }

    fun saveSetupCost(
        existingId: String?,
        title: String,
        amountInr: Double,
        bucket: CostBucket,
        paymentMode: PaymentMode,
        dateKey: String,
        notes: String,
        receiptLocalPath: String?,
    ) {
        viewModelScope.launch {
            repository.saveSetupCost(
                userId = currentUserId,
                existingId = existingId,
                title = title,
                amountInr = amountInr,
                bucket = bucket,
                paymentMode = paymentMode,
                dateKey = dateKey,
                notes = notes,
                receiptLocalPath = receiptLocalPath,
            ).onSuccess {
                _events.tryEmit(
                    if (existingId == null) "Logged ${InrFormatter.format(amountInr)}" else "Cost updated",
                )
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not save cost")
            }
        }
    }

    fun deleteSetupCost(cost: SetupCost) {
        viewModelScope.launch {
            repository.deleteSetupCost(currentUserId, cost.id)
                .onSuccess { _events.tryEmit("Expense deleted") }
                .onFailure { _events.tryEmit("Could not delete expense") }
        }
    }

    fun persistReceipt(uri: Uri, onSaved: (String?) -> Unit) {
        viewModelScope.launch {
            val saved = repository.persistPickedReceipt(uri)
            if (saved == null) _events.tryEmit("Could not attach receipt image")
            onSaved(saved)
        }
    }

    fun buildLedgerSummaryText(snapshot: WorkspaceSnapshot): String {
        return buildString {
            appendLine("${snapshot.profile.businessName.uppercase()} — SETUP & FINANCE SUMMARY")
            appendLine("Founder: ${snapshot.profile.founderName}")
            appendLine()
            appendLine("SETUP CAPITAL (INR)")
            appendLine("Total Spent: ${InrFormatter.format(snapshot.totalSpentInr)}")
            if (snapshot.profile.capitalBudgetInr > 0.0) {
                val delta = snapshot.profile.capitalBudgetInr - snapshot.totalSpentInr
                appendLine("Target Capital: ${InrFormatter.format(snapshot.profile.capitalBudgetInr)}")
                appendLine(
                    if (delta >= 0.0) "Remaining: ${InrFormatter.format(delta)}"
                    else "Over Budget: ${InrFormatter.format(-delta)}",
                )
            }
            if (snapshot.bucketTotals.isNotEmpty()) {
                appendLine()
                appendLine("ALLOCATION")
                snapshot.bucketTotals.forEach { b ->
                    appendLine(" - ${b.bucket.label}: ${InrFormatter.format(b.totalInr)}")
                }
            }
            if (snapshot.stages.isNotEmpty()) {
                appendLine()
                appendLine("LICENCES & STAGES (${snapshot.completedStagesCount}/${snapshot.stages.size} DONE)")
                snapshot.stages.forEach { s ->
                    appendLine(" - [${StageStatus.fromRaw(s.status).label}] ${s.title}${if (s.authority.isNotBlank()) " (${s.authority})" else ""}")
                }
            }
        }
    }

    private companion object {
        const val TAG = "BusinessSetupVM"
    }
}
