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

    fun hasOverdue(): Boolean = overdue31PlusPaise > 0
    fun hasAbove90(): Boolean = dueAbove90Paise > 0
    fun hasAnyOutstanding(): Boolean = totalOutstandingPaise > 0
}
