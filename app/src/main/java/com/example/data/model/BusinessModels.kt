package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StageStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    fun next(): StageStatus = when (this) {
        PENDING -> IN_PROGRESS
        IN_PROGRESS -> COMPLETED
        COMPLETED -> PENDING
    }

    companion object {
        fun fromRaw(raw: String): StageStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class FocusState(val label: String) {
    FOCUSED("Focused"),
    STEADY("Steady"),
    BLOCKED("Blocked"),
    MILESTONE("Milestone");

    companion object {
        fun fromRaw(raw: String): FocusState =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: STEADY
    }
}

enum class CostBucket(val label: String, val accentHex: Long) {
    LICENCES("Licences & Govt Fees", 0xFF161616),
    LEGAL_CA("Legal & CA", 0xFF8C7045),
    OFFICE_SETUP("Office & Equipment", 0xFF4A4741),
    BRANDING("Branding & Digital", 0xFF6B655E),
    TRAVEL_OPS("Travel & Ops", 0xFF9E9484),
    OTHER("Other Setup", 0xFF2F2E2B);

    companion object {
        fun fromRaw(raw: String): CostBucket =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OTHER
    }
}

enum class PaymentMode(val label: String) {
    UPI("UPI"),
    BANK_TRANSFER("Bank Transfer"),
    CARD("Card"),
    CASH("Cash");

    companion object {
        fun fromRaw(raw: String): PaymentMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPI
    }
}

@Keep
@IgnoreExtraProperties
data class BusinessProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessName: String = "My Business Setup",
    val founderName: String = "Founder",
    val capitalBudgetInr: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BusinessStage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val authority: String = "",
    val status: String = StageStatus.PENDING.name,
    val estimatedCostInr: Double = 0.0,
    val dueDateKey: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DailyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateKey: String = "",
    val completed: Boolean = false,
    val timeSlot: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DailyActivity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val details: String = "",
    val dateKey: String = "",
    val focusState: String = FocusState.STEADY.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SetupCost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val amountInr: Double = 0.0,
    val bucket: String = CostBucket.LICENCES.name,
    val paymentMode: String = PaymentMode.UPI.name,
    val dateKey: String = "",
    val notes: String = "",
    val receiptLocalPath: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
