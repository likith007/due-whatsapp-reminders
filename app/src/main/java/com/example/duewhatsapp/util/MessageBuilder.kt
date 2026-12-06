package com.example.duewhatsapp.util

import com.example.duewhatsapp.data.model.CustomerRow

object MessageBuilder {
    fun build(row: CustomerRow): String {
        val name = row.customerName.trim().ifBlank { "Customer" }
        val amount = Formatters.inr(row.total31To90)
        val account = row.virtualAccountNo.ifBlank { "-" }
        val ifsc = row.bankIfsc.ifBlank { "-" }
        val beneficiary = row.beneficiaryName.ifBlank { "-" }
        val bank = row.bankName.ifBlank { "-" }

        return buildString {
            appendLine("Dear $name,")
            appendLine()
            appendLine("This is a gentle reminder regarding your pending payment with us.")
            appendLine("Total overdue amount (31–90 days): $amount")
            appendLine()
            appendLine("Please arrange the payment at the earliest. If already paid, kindly ignore this message.")
            appendLine()
            appendLine("Payment details:")
            appendLine("Virtual A/C: $account")
            appendLine("IFSC: $ifsc")
            appendLine("Beneficiary: $beneficiary")
            append("Bank: $bank")
        }.trim()
    }
}
