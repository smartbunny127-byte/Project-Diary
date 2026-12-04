package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.BusinessProfile
import com.example.data.model.BusinessStage
import com.example.data.model.CostBucket
import com.example.data.model.DailyActivity
import com.example.data.model.DailyTask
import com.example.data.model.FocusState
import com.example.data.model.PaymentMode
import com.example.data.model.SetupCost
import com.example.data.model.StageStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class BusinessSetupRepository(
    private val db: FirebaseFirestore,
    private val appContext: Context,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUid) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<BusinessProfile?> {
        val path = "users/$userId"
        return userDoc(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        BusinessProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                logStreamErrorIfAuthenticated(error, OperationType.GET, path, userId)
                throw error
            }
    }

    fun observeStages(userId: String): Flow<List<BusinessStage>> {
        val path = "users/$userId/stages"
        return userDoc(userId)
            .collection("stages")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    BusinessStage::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logStreamErrorIfAuthenticated(error, OperationType.LIST, path, userId)
                throw error
            }
    }

    fun observeDailyTasks(userId: String): Flow<List<DailyTask>> {
        val path = "users/$userId/daily_tasks"
        return userDoc(userId)
            .collection("daily_tasks")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    DailyTask::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logStreamErrorIfAuthenticated(error, OperationType.LIST, path, userId)
                throw error
            }
    }

    fun observeDailyActivities(userId: String): Flow<List<DailyActivity>> {
        val path = "users/$userId/daily_activities"
        return userDoc(userId)
            .collection("daily_activities")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    DailyActivity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logStreamErrorIfAuthenticated(error, OperationType.LIST, path, userId)
                throw error
            }
    }

    fun observeSetupCosts(userId: String): Flow<List<SetupCost>> {
        val path = "users/$userId/setup_costs"
        return userDoc(userId)
            .collection("setup_costs")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SetupCost::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logStreamErrorIfAuthenticated(error, OperationType.LIST, path, userId)
                throw error
            }
    }

    suspend fun ensureProfileExists(
        userId: String,
        defaultFounderName: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val ref = userDoc(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val founder = defaultFounderName.trim().take(80).ifEmpty { "Founder" }
                val payload = mapOf(
                    "userId" to uid,
                    "businessName" to "New Business Setup",
                    "founderName" to founder,
                    "capitalBudgetInr" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        businessName: String,
        founderName: String,
        capitalBudgetInr: Double,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanBiz = businessName.trim().take(100).ifEmpty { "New Business Setup" }
            val cleanFounder = founderName.trim().take(80).ifEmpty { "Founder" }
            val cleanBudget = capitalBudgetInr.coerceIn(0.0, 10_000_000_000.0)
            val ref = userDoc(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "businessName" to cleanBiz,
                        "founderName" to cleanFounder,
                        "capitalBudgetInr" to cleanBudget,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "businessName" to cleanBiz,
                        "founderName" to cleanFounder,
                        "capitalBudgetInr" to cleanBudget,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStage(
        userId: String,
        existingId: String?,
        title: String,
        authority: String,
        status: StageStatus,
        estimatedCostInr: Double,
        dueDateKey: String,
        notes: String,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Stage title required"))
        val cleanAuthority = authority.trim().take(120)
        val cleanCost = estimatedCostInr.coerceIn(0.0, 1_000_000_000.0)
        val cleanDue = dueDateKey.trim().take(10)
        val cleanNotes = notes.trim().take(1000)

        var path = "users/$userId/stages"
        return try {
            val uid = requireUserId(userId)
            val col = userDoc(uid).collection("stages")
            if (existingId.isNullOrBlank()) {
                val docRef = col.document()
                path = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "authority" to cleanAuthority,
                        "status" to status.name,
                        "estimatedCostInr" to cleanCost,
                        "dueDateKey" to cleanDue,
                        "notes" to cleanNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                val docRef = col.document(existingId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "authority" to cleanAuthority,
                        "status" to status.name,
                        "estimatedCostInr" to cleanCost,
                        "dueDateKey" to cleanDue,
                        "notes" to cleanNotes,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStageStatus(userId: String, stageId: String, nextStatus: StageStatus): Result<Unit> {
        val path = "users/$userId/stages/$stageId"
        return try {
            val uid = requireUserId(userId)
            require(stageId.isNotBlank())
            userDoc(uid).collection("stages").document(stageId)
                .update(
                    mapOf(
                        "status" to nextStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStage(userId: String, stageId: String): Result<Unit> {
        val path = "users/$userId/stages/$stageId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).collection("stages").document(stageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDailyTask(
        userId: String,
        existingId: String?,
        title: String,
        dateKey: String,
        completed: Boolean,
        timeSlot: String,
        notes: String,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(160)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Task title required"))
        val cleanDate = dateKey.trim().take(10)
        val cleanTime = timeSlot.trim().take(40)
        val cleanNotes = notes.trim().take(500)

        var path = "users/$userId/daily_tasks"
        return try {
            val uid = requireUserId(userId)
            val col = userDoc(uid).collection("daily_tasks")
            if (existingId.isNullOrBlank()) {
                val docRef = col.document()
                path = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "dateKey" to cleanDate,
                        "completed" to completed,
                        "timeSlot" to cleanTime,
                        "notes" to cleanNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                val docRef = col.document(existingId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "dateKey" to cleanDate,
                        "completed" to completed,
                        "timeSlot" to cleanTime,
                        "notes" to cleanNotes,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleDailyTask(userId: String, taskId: String, completed: Boolean): Result<Unit> {
        val path = "users/$userId/daily_tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank())
            userDoc(uid).collection("daily_tasks").document(taskId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDailyTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/daily_tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).collection("daily_tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDailyActivity(
        userId: String,
        existingId: String?,
        title: String,
        details: String,
        dateKey: String,
        focusState: FocusState,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Activity title required"))
        val cleanDetails = details.trim().take(1500)
        val cleanDate = dateKey.trim().take(10)

        var path = "users/$userId/daily_activities"
        return try {
            val uid = requireUserId(userId)
            val col = userDoc(uid).collection("daily_activities")
            if (existingId.isNullOrBlank()) {
                val docRef = col.document()
                path = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "details" to cleanDetails,
                        "dateKey" to cleanDate,
                        "focusState" to focusState.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                val docRef = col.document(existingId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "details" to cleanDetails,
                        "dateKey" to cleanDate,
                        "focusState" to focusState.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDailyActivity(userId: String, activityId: String): Result<Unit> {
        val path = "users/$userId/daily_activities/$activityId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).collection("daily_activities").document(activityId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSetupCost(
        userId: String,
        existingId: String?,
        title: String,
        amountInr: Double,
        bucket: CostBucket,
        paymentMode: PaymentMode,
        dateKey: String,
        notes: String,
        receiptLocalPath: String?,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty() || amountInr <= 0.0) {
            return Result.failure(IllegalArgumentException("Valid title and INR amount required"))
        }
        val cleanAmount = amountInr.coerceIn(0.01, 1_000_000_000.0)
        val cleanDate = dateKey.trim().take(10)
        val cleanNotes = notes.trim().take(500)
        val cleanReceipt = receiptLocalPath?.trim()?.take(500)?.takeIf { it.isNotEmpty() }

        var path = "users/$userId/setup_costs"
        return try {
            val uid = requireUserId(userId)
            val col = userDoc(uid).collection("setup_costs")
            if (existingId.isNullOrBlank()) {
                val docRef = col.document()
                path = docRef.path
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "amountInr" to cleanAmount,
                    "bucket" to bucket.name,
                    "paymentMode" to paymentMode.name,
                    "dateKey" to cleanDate,
                    "notes" to cleanNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanReceipt != null) {
                    payload["receiptLocalPath"] = cleanReceipt
                }
                docRef.set(payload).await()
            } else {
                val docRef = col.document(existingId)
                path = docRef.path
                val updates = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "amountInr" to cleanAmount,
                    "bucket" to bucket.name,
                    "paymentMode" to paymentMode.name,
                    "dateKey" to cleanDate,
                    "notes" to cleanNotes,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanReceipt != null) {
                    updates["receiptLocalPath"] = cleanReceipt
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSetupCost(userId: String, costId: String): Result<Unit> {
        val path = "users/$userId/setup_costs/$costId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).collection("setup_costs").document(costId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun persistPickedReceipt(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val mediaDir = File(appContext.filesDir, "setup_receipts").apply { mkdirs() }
            val destFile = File(mediaDir, "receipt_${UUID.randomUUID()}.jpg")
            appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            destFile.absolutePath
        }.getOrNull()
    }

    private fun logStreamErrorIfAuthenticated(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
