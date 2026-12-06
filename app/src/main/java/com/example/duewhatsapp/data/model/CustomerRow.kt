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
    val due31To45: Double,
    val due46To60: Double,
    val due61To90: Double,
    val virtualAccountNo: String,
    val bankIfsc: String,
    val beneficiaryName: String,
    val bankName: String,
) {
    val total31To90: Double get() = due31To45 + due46To60 + due61To90

    fun hasDue(): Boolean = total31To90 > 0.0
}
