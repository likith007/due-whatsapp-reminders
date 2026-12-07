package com.example.duewhatsapp.util

import com.example.duewhatsapp.data.model.CustomerRow

object MessageBuilder {
    fun build(row: CustomerRow): String {
        val name = row.customerName.trim().ifBlank { "Customer" }
        val overdue = Formatters.inr(row.overdue31Plus)
        val above90 = Formatters.inr(row.dueAbove90)
        val total = Formatters.inr(row.totalOutstanding)
        val account = row.virtualAccountNo.ifBlank { "-" }
        val ifsc = row.bankIfsc.ifBlank { "-" }
        val beneficiary = row.beneficiaryName.ifBlank { "-" }
        val bank = row.bankName.ifBlank { "-" }

        return when {
            row.hasAbove90() -> buildString {
                appendLine("Dear $name,")
                appendLine()
                appendLine("Payment Reminder")
                appendLine()
                appendLine("Your outstanding overdue amount of $above90 (90+ days) is still pending.")
                appendLine()
                appendLine("Kindly arrange the payment immediately to avoid further escalation. If already paid, please share the payment details.")
                appendLine()
                appendLine("Payment Details:")
                appendLine("A/C: $account")
                appendLine("IFSC: $ifsc")
                appendLine("Beneficiary: $beneficiary")
                appendLine("Bank: $bank")
                appendLine()
                append("Thank you.")
            }.trim()

            row.hasOverdue() -> buildString {
                appendLine("Dear $name,")
                appendLine()
                appendLine("Payment Reminder")
                appendLine()
                appendLine("Your account has a total outstanding balance of $total, out of which $overdue is overdue.")
                appendLine()
                appendLine("Kindly arrange payment at the earliest. If already paid, please ignore this message.")
                appendLine()
                appendLine("Payment Details:")
                appendLine("A/C: $account")
                appendLine("IFSC: $ifsc")
                appendLine("Beneficiary: $beneficiary")
                appendLine("Bank: $bank")
                appendLine()
                append("Thank you.")
            }.trim()

            else -> buildString {
                appendLine("Dear $name,")
                appendLine()
                appendLine("Payment Reminder")
                appendLine()
                appendLine("Your total outstanding amount is $total, currently within the 0-30 days payment period.")
                appendLine()
                appendLine("Kindly ensure timely payment. If already paid, please ignore this message.")
                appendLine()
                appendLine("Payment Details:")
                appendLine("A/C: $account")
                appendLine("IFSC: $ifsc")
                appendLine("Beneficiary: $beneficiary")
                appendLine("Bank: $bank")
                appendLine()
                append("Thank you.")
            }.trim()
        }
    }
}
