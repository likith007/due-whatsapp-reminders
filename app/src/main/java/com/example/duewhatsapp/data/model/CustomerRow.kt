package com.example.duewhatsapp.data.model

import com.example.duewhatsapp.data.money.Paise

/**
 * A row parsed from an Excel report (Sheet). customerNo is the business key.
 * Monetary values are integer paise for financial accuracy.
 */
data class CustomerRow(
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
    val virtualAccountNo: String,
    val bankIfsc: String,
    val beneficiaryName: String,
    val bankName: String,
) {
    val notDue0To30Paise: Long get() = Paise(due0To15Paise).plus(Paise(due16To30Paise)).value
    val overdue31PlusPaise: Long get() = Paise(due31To45Paise).plus(Paise(due46To60Paise)).plus(Paise(due61To90Paise)).plus(Paise(dueAbove90Paise)).value
    val totalOutstandingPaise: Long get() = Paise(notDue0To30Paise).plus(Paise(overdue31PlusPaise)).value

    // legacy double-style accessors for existing UI code during migration
    val due0To15: Double get() = due0To15Paise / 100.0
    val due16To30: Double get() = due16To30Paise / 100.0
    val due31To45: Double get() = due31To45Paise / 100.0
    val due46To60: Double get() = due46To60Paise / 100.0
    val due61To90: Double get() = due61To90Paise / 100.0
    val dueAbove90: Double get() = dueAbove90Paise / 100.0
    val notDue0To30: Double get() = notDue0To30Paise / 100.0
    val overdue31To90: Double get() = (due31To45Paise + due46To60Paise + due61To90Paise) / 100.0
    val overdue31Plus: Double get() = overdue31PlusPaise / 100.0
    val totalOutstanding: Double get() = totalOutstandingPaise / 100.0

    fun hasOverdue(): Boolean = overdue31PlusPaise > 0
    fun hasAbove90(): Boolean = dueAbove90Paise > 0
    fun hasAnyOutstanding(): Boolean = totalOutstandingPaise > 0
}
