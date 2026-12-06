package com.example.duewhatsapp.util

import com.example.duewhatsapp.data.model.CustomerRow

object MessageBuilder {
    fun build(row: CustomerRow): String {
        val name = row.customerName.trim().ifBlank { "Customer" }
        val overdue = Formatters.inr(row.overdue31Plus)
        val above90 = Formatters.inr(row.dueAbove90)
        val notDue = Formatters.inr(row.notDue0To30)
        val total = Formatters.inr(row.totalOutstanding)
        val account = row.virtualAccountNo.ifBlank { "-" }
        val ifsc = row.bankIfsc.ifBlank { "-" }
        val beneficiary = row.beneficiaryName.ifBlank { "-" }
        val bank = row.bankName.ifBlank { "-" }

        return when {
            row.hasAbove90() -> buildString {
                appendLine("Dear $name,")
                appendLine()
                appendLine("URGENT PAYMENT REMINDER")
                appendLine("Your account has a long-pending overdue amount that needs immediate attention.")
                appendLine()
                appendLine("Above 90 days due: $above90")
                appendLine("Total overdue (31 days & above): $overdue")
                appendLine("Not due yet (0–30 days): $notDue")
                appendLine("Total outstanding: $total")
                appendLine()
                appendLine("Please arrange payment immediately to avoid further escalation. If already paid, kindly share payment details.")
                appendLine()
                appendLine("Payment details:")
                appendLine("Virtual A/C: $account")
                appendLine("IFSC: $ifsc")
                appendLine("Beneficiary: $beneficiary")
                append("Bank: $bank")
            }.trim()

            row.hasOverdue() -> buildString {
                appendLine("Dear $name,")
                appendLine()
                appendLine("This is a gentle reminder regarding your pending payment with us.")
                appendLine("Total overdue (31 days & above): $overdue")
                appendLine("Not due yet (0–30 days): $notDue")
                appendLine("Total outstanding: $total")
                appendLine()
                appendLine("Please arrange the payment at the earliest. If already paid, kindly ignore this message.")
                appendLine()
                appendLine("Payment details:")
                appendLine("Virtual A/C: $account")
                appendLine("IFSC: $ifsc")
                appendLine("Beneficiary: $beneficiary")
                append("Bank: $bank")
            }.trim()

            else -> buildString {
                appendLine("Dear $name,")
                appendLine()
                appendLine("This is a friendly reminder for your upcoming payment.")
                appendLine("Amount not due yet (0–30 days): $notDue")
                appendLine("Total outstanding: $total")
                appendLine()
                appendLine("Please keep this in mind for timely payment. If already paid, kindly ignore this message.")
                appendLine()
                appendLine("Payment details:")
                appendLine("Virtual A/C: $account")
                appendLine("IFSC: $ifsc")
                appendLine("Beneficiary: $beneficiary")
                append("Bank: $bank")
            }.trim()
        }
    }
}
