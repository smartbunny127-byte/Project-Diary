package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOutUser
import com.example.data.model.BusinessStage
import com.example.data.model.DailyActivity
import com.example.data.model.DailyTask
import com.example.data.model.SetupCost
import com.example.data.repository.BusinessSetupRepository
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.screens.ActivityEditorSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BusinessProfileSheet
import com.example.ui.screens.CostEditorSheet
import com.example.ui.screens.CostsScreen
import com.example.ui.screens.DailyScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.StageEditorSheet
import com.example.ui.screens.StagesScreen
import com.example.ui.screens.TaskEditorSheet
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.BusinessSetupViewModel
import com.example.ui.viewmodel.UiState
import com.example.ui.viewmodel.WorkspaceSnapshot
import com.example.util.ShareHelpers
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ProjectDiaryApp() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener updates currentUser reactively */ })
    } else {
        key(user.uid) {
            AuthenticatedWorkspace(user = user)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedWorkspace(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BusinessSetupViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val repo = BusinessSetupRepository(db = db, appContext = app)
                BusinessSetupViewModel(
                    repository = repo,
                    currentUserId = user.uid,
                    defaultFounderName = user.displayName ?: user.email?.substringBefore("@") ?: "Founder",
                )
            }
        },
    )

    val uiState by viewModel.workspaceState.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val plannerYearMonth by viewModel.plannerYearMonth.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    // Modal state
    var showProfileSheet by remember { mutableStateOf(false) }
    var showStageSheet by remember { mutableStateOf(false) }
    var editingStage by remember { mutableStateOf<BusinessStage?>(null) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DailyTask?>(null) }
    var taskDefaultDate by remember { mutableStateOf(selectedDateKey) }
    var showActivitySheet by remember { mutableStateOf(false) }
    var editingActivity by remember { mutableStateOf<DailyActivity?>(null) }
    var activityDefaultDate by remember { mutableStateOf(selectedDateKey) }
    var showCostSheet by remember { mutableStateOf(false) }
    var editingCost by remember { mutableStateOf<SetupCost?>(null) }
    var costDefaultDate by remember { mutableStateOf(selectedDateKey) }

    var pendingDeleteStage by remember { mutableStateOf<BusinessStage?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<DailyTask?>(null) }
    var pendingDeleteActivity by remember { mutableStateOf<DailyActivity?>(null) }
    var pendingDeleteCost by remember { mutableStateOf<SetupCost?>(null) }
    var receiptPreview by remember { mutableStateOf<Pair<String, String>?>(null) }

    val snapshot = (uiState as? UiState.Success)?.data

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                        ),
                        title = {
                            Column {
                                Text(
                                    text = snapshot?.profile?.businessName ?: stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = when (activeTab) {
                                        AppTab.STAGES -> "BUSINESS SETUP & LICENCES"
                                        AppTab.DAILY -> "DAILY ACTIVITIES & TO-DO"
                                        AppTab.PLANNER -> "MONTHLY PLANNER"
                                        AppTab.COSTS -> "SETTING-UP COST LEDGER"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        },
                        actions = {
                            Surface(
                                onClick = { showProfileSheet = true },
                                modifier = Modifier
                                    .padding(end = 14.dp)
                                    .size(38.dp)
                                    .testTag("open_profile_button"),
                                shape = RoundedCornerShape(2.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "Business profile and account",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    icon = {
                                        Icon(
                                            imageVector = tabSlimIcon(tab),
                                            contentDescription = tabTitle(tab),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabTitle(tab),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                if (snapshot != null) {
                    when (activeTab) {
                        AppTab.STAGES -> SharpFab(
                            label = stringResource(R.string.add_stage),
                            icon = Icons.Outlined.Add,
                            tag = "fab_add_stage",
                            onClick = {
                                editingStage = null
                                showStageSheet = true
                            },
                        )

                        AppTab.DAILY -> SharpFab(
                            label = stringResource(R.string.log_activity),
                            icon = Icons.Outlined.EditNote,
                            tag = "fab_log_activity",
                            onClick = {
                                editingActivity = null
                                activityDefaultDate = selectedDateKey
                                showActivitySheet = true
                            },
                        )

                        AppTab.PLANNER -> SharpFab(
                            label = stringResource(R.string.add_task),
                            icon = Icons.Outlined.Add,
                            tag = "fab_planner_add_task",
                            onClick = {
                                editingTask = null
                                taskDefaultDate = selectedDateKey
                                showTaskSheet = true
                            },
                        )

                        AppTab.COSTS -> SharpFab(
                            label = stringResource(R.string.log_setup_cost),
                            icon = Icons.Outlined.CurrencyRupee,
                            tag = "fab_log_cost",
                            onClick = {
                                editingCost = null
                                costDefaultDate = selectedDateKey
                                showCostSheet = true
                            },
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabSlimIcon(tab),
                                        contentDescription = tabTitle(tab),
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                label = { Text(tabTitle(tab)) },
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val state = uiState) {
                        is UiState.Loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(2.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "Sync interrupted",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            val data: WorkspaceSnapshot = state.data
                            when (activeTab) {
                                AppTab.STAGES -> StagesScreen(
                                    snapshot = data,
                                    onCycleStatus = viewModel::cycleStageStatus,
                                    onAddStageClick = {
                                        editingStage = null
                                        showStageSheet = true
                                    },
                                    onEditStageClick = { stage ->
                                        editingStage = stage
                                        showStageSheet = true
                                    },
                                    onDeleteStageClick = { stage -> pendingDeleteStage = stage },
                                    onEditBusinessProfileClick = { showProfileSheet = true },
                                )

                                AppTab.DAILY -> DailyScreen(
                                    snapshot = data,
                                    selectedDateKey = selectedDateKey,
                                    onSelectDateKey = viewModel::selectDateKey,
                                    onAddTaskClick = { dateKey ->
                                        editingTask = null
                                        taskDefaultDate = dateKey
                                        showTaskSheet = true
                                    },
                                    onToggleTask = viewModel::toggleDailyTask,
                                    onEditTaskClick = { task ->
                                        editingTask = task
                                        taskDefaultDate = task.dateKey
                                        showTaskSheet = true
                                    },
                                    onDeleteTaskClick = { task -> pendingDeleteTask = task },
                                    onAddActivityClick = { dateKey ->
                                        editingActivity = null
                                        activityDefaultDate = dateKey
                                        showActivitySheet = true
                                    },
                                    onEditActivityClick = { activity ->
                                        editingActivity = activity
                                        activityDefaultDate = activity.dateKey
                                        showActivitySheet = true
                                    },
                                    onDeleteActivityClick = { activity -> pendingDeleteActivity = activity },
                                )

                                AppTab.PLANNER -> PlannerScreen(
                                    snapshot = data,
                                    yearMonth = plannerYearMonth,
                                    selectedDateKey = selectedDateKey,
                                    onShiftMonth = viewModel::shiftPlannerMonth,
                                    onSelectDateKey = viewModel::selectDateKey,
                                    onToggleTask = viewModel::toggleDailyTask,
                                    onEditTask = { task ->
                                        editingTask = task
                                        taskDefaultDate = task.dateKey
                                        showTaskSheet = true
                                    },
                                    onDeleteTask = { task -> pendingDeleteTask = task },
                                    onAddTaskForSelectedDay = { dateKey ->
                                        editingTask = null
                                        taskDefaultDate = dateKey
                                        showTaskSheet = true
                                    },
                                    onAddCostForSelectedDay = { dateKey ->
                                        editingCost = null
                                        costDefaultDate = dateKey
                                        showCostSheet = true
                                    },
                                )

                                AppTab.COSTS -> CostsScreen(
                                    snapshot = data,
                                    onAddCostClick = {
                                        editingCost = null
                                        costDefaultDate = selectedDateKey
                                        showCostSheet = true
                                    },
                                    onEditCostClick = { cost ->
                                        editingCost = cost
                                        costDefaultDate = cost.dateKey
                                        showCostSheet = true
                                    },
                                    onDeleteCostClick = { cost -> pendingDeleteCost = cost },
                                    onEditBudgetClick = { showProfileSheet = true },
                                    onExportLedgerClick = {
                                        ShareHelpers.shareText(
                                            context = context,
                                            subject = "${data.profile.businessName} — Setup Cost Ledger",
                                            body = viewModel.buildLedgerSummaryText(data),
                                        )
                                    },
                                    onReceiptClick = { path, caption -> receiptPreview = path to caption },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Sheets & Dialogs
    if (showProfileSheet && snapshot != null) {
        BusinessProfileSheet(
            profile = snapshot.profile,
            userEmail = user.email.orEmpty(),
            onDismiss = { showProfileSheet = false },
            onSave = { bizName, founder, budget ->
                viewModel.updateProfile(bizName, founder, budget)
                showProfileSheet = false
            },
            onSignOut = {
                showProfileSheet = false
                signOutUser(credentialManager = credentialManager, scope = scope)
            },
        )
    }

    if (showStageSheet) {
        StageEditorSheet(
            existing = editingStage,
            onDismiss = {
                showStageSheet = false
                editingStage = null
            },
            onSave = { title, authority, status, estCost, dueDate, notes ->
                viewModel.saveStage(
                    existingId = editingStage?.id,
                    title = title,
                    authority = authority,
                    status = status,
                    estimatedCostInr = estCost,
                    dueDateKey = dueDate,
                    notes = notes,
                )
                showStageSheet = false
                editingStage = null
            },
        )
    }

    if (showTaskSheet) {
        TaskEditorSheet(
            existing = editingTask,
            defaultDateKey = taskDefaultDate,
            onDismiss = {
                showTaskSheet = false
                editingTask = null
            },
            onSave = { title, dateKey, completed, timeSlot, notes ->
                viewModel.saveDailyTask(
                    existingId = editingTask?.id,
                    title = title,
                    dateKey = dateKey,
                    completed = completed,
                    timeSlot = timeSlot,
                    notes = notes,
                )
                showTaskSheet = false
                editingTask = null
            },
        )
    }

    if (showActivitySheet) {
        ActivityEditorSheet(
            existing = editingActivity,
            defaultDateKey = activityDefaultDate,
            onDismiss = {
                showActivitySheet = false
                editingActivity = null
            },
            onSave = { title, details, dateKey, focus ->
                viewModel.saveDailyActivity(
                    existingId = editingActivity?.id,
                    title = title,
                    details = details,
                    dateKey = dateKey,
                    focusState = focus,
                )
                showActivitySheet = false
                editingActivity = null
            },
        )
    }

    if (showCostSheet) {
        CostEditorSheet(
            existing = editingCost,
            defaultDateKey = costDefaultDate,
            onDismiss = {
                showCostSheet = false
                editingCost = null
            },
            onPickReceiptUri = { uri, cb -> viewModel.persistReceipt(uri, cb) },
            onSave = { title, amount, bucket, mode, dateKey, notes, receiptPath ->
                viewModel.saveSetupCost(
                    existingId = editingCost?.id,
                    title = title,
                    amountInr = amount,
                    bucket = bucket,
                    paymentMode = mode,
                    dateKey = dateKey,
                    notes = notes,
                    receiptLocalPath = receiptPath,
                )
                showCostSheet = false
                editingCost = null
            },
        )
    }

    pendingDeleteStage?.let { stage ->
        ConfirmDeleteDialog(
            title = "Remove Stage?",
            message = "Delete \"${stage.title}\" from your business setup checklist?",
            onConfirm = {
                viewModel.deleteStage(stage)
                pendingDeleteStage = null
            },
            onDismiss = { pendingDeleteStage = null },
        )
    }

    pendingDeleteTask?.let { task ->
        ConfirmDeleteDialog(
            title = "Delete Task?",
            message = "Remove \"${task.title}\" from your to-do list?",
            onConfirm = {
                viewModel.deleteDailyTask(task)
                pendingDeleteTask = null
            },
            onDismiss = { pendingDeleteTask = null },
        )
    }

    pendingDeleteActivity?.let { activity ->
        ConfirmDeleteDialog(
            title = "Delete Activity Log?",
            message = "Remove \"${activity.title}\" from your daily log?",
            onConfirm = {
                viewModel.deleteDailyActivity(activity)
                pendingDeleteActivity = null
            },
            onDismiss = { pendingDeleteActivity = null },
        )
    }

    pendingDeleteCost?.let { cost ->
        ConfirmDeleteDialog(
            title = "Delete Expense?",
            message = "Remove \"${cost.title}\" from your setting-up cost ledger?",
            onConfirm = {
                viewModel.deleteSetupCost(cost)
                pendingDeleteCost = null
            },
            onDismiss = { pendingDeleteCost = null },
        )
    }

    receiptPreview?.let { (path, caption) ->
        FullScreenPhotoDialog(
            photoPath = path,
            caption = caption,
            onDismiss = { receiptPreview = null },
        )
    }
}

@Composable
private fun SharpFab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit,
) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        shape = RoundedCornerShape(2.dp),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        icon = { Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
        text = { Text(label, style = MaterialTheme.typography.labelLarge) },
    )
}

private fun tabSlimIcon(tab: AppTab) = when (tab) {
    AppTab.STAGES -> Icons.Outlined.Gavel
    AppTab.DAILY -> Icons.Outlined.CheckBox
    AppTab.PLANNER -> Icons.Outlined.CalendarMonth
    AppTab.COSTS -> Icons.Outlined.AccountBalanceWallet
}

@Composable
private fun tabTitle(tab: AppTab): String = when (tab) {
    AppTab.STAGES -> stringResource(R.string.tab_stages)
    AppTab.DAILY -> stringResource(R.string.tab_daily)
    AppTab.PLANNER -> stringResource(R.string.tab_planner)
    AppTab.COSTS -> stringResource(R.string.tab_costs)
}
