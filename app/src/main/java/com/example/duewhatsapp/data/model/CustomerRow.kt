package com.example.duewhatsapp.data.model

/**
 * A row parsed from the daily Excel report (Sheet 0).
 * customerNo is the unique business key.
 */
data class CustomerRow(
    val asmName: String,
    val customerNo: String,
    val customerName: String,
    val city: String,
    val due0To15: Double,
    val due16To30: Double,
    val due31To45: Double,
    val due46To60: Double,
    val due61To90: Double,
    val dueAbove90: Double,
    val virtualAccountNo: String,
    val bankIfsc: String,
    val beneficiaryName: String,
    val bankName: String,
) {
    val notDue0To30: Double get() = due0To15 + due16To30
    val overdue31To90: Double get() = due31To45 + due46To60 + due61To90
    val overdue31Plus: Double get() = due31To45 + due46To60 + due61To90 + dueAbove90
    val totalOutstanding: Double get() = due0To15 + due16To30 + due31To45 + due46To60 + due61To90 + dueAbove90

    fun hasOverdue(): Boolean = overdue31Plus > 0.0
    fun hasAbove90(): Boolean = dueAbove90 > 0.0
    fun hasAnyOutstanding(): Boolean = totalOutstanding > 0.0
}
