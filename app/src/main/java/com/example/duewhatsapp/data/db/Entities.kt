package com.example.duewhatsapp.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "saved_customers")
data class SavedCustomer(
    @PrimaryKey val customerNo: String,
    val customerName: String,
    val city: String,
    val asmName: String,
    val phoneNumber: String, // stored as 91XXXXXXXXXX
    val lastSentTimestamp: Long? = null,
    val followUpNote: String? = null,
)

@Entity(tableName = "report_snapshots", indices = [Index("importedAt")])
data class ReportSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String?,
    val importedAt: Long,
    val rowCount: Int,
    val totalOutstandingPaise: Long,
    val totalOverduePaise: Long,
)

@Entity(
    tableName = "report_rows",
    indices = [Index("snapshotId"), Index("customerNo"), Index(value=["snapshotId","customerNo"], unique = true)]
)
data class ReportRowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val snapshotId: Long,
    val asmName: String,
    val customerNo: String,
    val customerName: String,
    val city: String,
    val due0To15Paise: Long,
    val due16To30Paise: Long,
    val due31To45Paise: Long,
    val due46To60Paise: Long,
    val due61To90Paise: Long,
    val dueAbove90Paise: Long,
    val totalOutstandingPaise: Long,
    val virtualAccountNo: String,
    val bankIfsc: String,
    val beneficiaryName: String,
    val bankName: String,
)

@Entity(tableName = "payments", indices = [Index("customerNo"), Index("paidAt")])
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerNo: String,
    val customerName: String,
    val amountPaise: Long,
    val paidAt: Long,
    val method: String,
    val reference: String? = null,
    val note: String? = null,
    val snapshotId: Long? = null,
    val allocationPaise: Long = 0L,
    val unallocatedPaise: Long = 0L,
    val reversedAt: Long? = null,
    val reversalReason: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "payment_allocations", indices = [Index("paymentId"), Index("customerNo"), Index("snapshotId")])
data class PaymentAllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val paymentId: Long,
    val customerNo: String,
    val snapshotId: Long?,
    val allocatedPaise: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val reversedAt: Long? = null,
    val reversalReason: String? = null,
)

@Entity(tableName = "reminder_events", indices = [Index("customerNo"), Index("createdAt"), Index("status")])
data class ReminderEventEntity(
    @PrimaryKey val id: String, // unique attempt id
    val customerNo: String,
    val customerName: String,
    val phoneNumber: String,
    val amountPaise: Long,
    val bucket: String,
    val status: String, // PENDING/WHATSAPP_LAUNCHED/USER_CONFIRMED_SENT/NOT_SENT/FAILED_TO_LAUNCH
    val message: String,
    val createdAt: Long,
    val updatedAt: Long,
    val note: String? = null,
)

@Entity(tableName = "import_history", indices = [Index("importedAt")])
data class ImportHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String?,
    val importedAt: Long,
    val sheetName: String?,
    val rowCount: Int,
    val importedCount: Int,
    val duplicateCount: Int,
    val invalidCount: Int,
    val warningCount: Int,
    val totalOutstandingPaise: Long,
    val summary: String,
)

@Entity(tableName = "message_templates")
data class MessageTemplateEntity(
    @PrimaryKey val key: String,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "promises", indices = [Index("customerNo"), Index("dueDate"), Index("status")])
data class PromiseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerNo: String,
    val customerName: String,
    val promisedAmountPaise: Long,
    val dueDate: Long,
    val status: String = "OPEN", // OPEN/KEPT/BROKEN/CANCELLED
    val remark: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
