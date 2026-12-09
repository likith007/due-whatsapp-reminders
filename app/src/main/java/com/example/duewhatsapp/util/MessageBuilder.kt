package com.example.duewhatsapp.util

import com.example.duewhatsapp.data.model.CustomerRow

object MessageBuilder {
    fun build(row: CustomerRow): String = build(row, null)

    fun build(row: CustomerRow, template: String?): String {
        val name = row.customerName.trim().ifBlank { "Customer" }
        val map = mapOf(
            "name" to name,
            "customer_name" to name,
            "customer_no" to row.customerNo,
            "code" to row.customerNo,
            "city" to row.city.ifBlank { "-" },
            "asm" to row.asmName.ifBlank { "-" },
            "total" to Formatters.inrPaise(row.totalOutstandingPaise),
            "overdue" to Formatters.inrPaise(row.overdue31PlusPaise),
            "above90" to Formatters.inrPaise(row.dueAbove90Paise),
            "not_due" to Formatters.inrPaise(row.notDue0To30Paise),
            "account" to row.virtualAccountNo.ifBlank { "-" },
            "ifsc" to row.bankIfsc.ifBlank { "-" },
            "beneficiary" to row.beneficiaryName.ifBlank { "-" },
            "bank" to row.bankName.ifBlank { "-" },
        )
        val base = template?.takeIf { it.isNotBlank() } ?: defaultTemplate(row)
        return base.replace(Regex("""\{\{\s*([a-zA-Z0-9_]+)\s*\}\}""")) { m ->
            map[m.groupValues[1].lowercase()] ?: m.value
        }.trim()
    }

    private fun defaultTemplate(row: CustomerRow): String = when {
        row.hasAbove90() -> """
Dear {{name}},

Payment Reminder

Your outstanding overdue amount of {{above90}} (90+ days) is still pending.

Kindly arrange the payment immediately to avoid further escalation. If already paid, please share the payment details.

Payment Details:
A/C: {{account}}
IFSC: {{ifsc}}
Beneficiary: {{beneficiary}}
Bank: {{bank}}

Thank you.
""".trim()
        row.hasOverdue() -> """
Dear {{name}},

Payment Reminder

Your account has a total outstanding balance of {{total}}, out of which {{overdue}} is overdue.

Kindly arrange payment at the earliest. If already paid, please ignore this message.

Payment Details:
A/C: {{account}}
IFSC: {{ifsc}}
Beneficiary: {{beneficiary}}
Bank: {{bank}}

Thank you.
""".trim()
        else -> """
Dear {{name}},

Payment Reminder

Your total outstanding amount is {{total}}, currently within the 0-30 days payment period.

Kindly ensure timely payment. If already paid, please ignore this message.

Payment Details:
A/C: {{account}}
IFSC: {{ifsc}}
Beneficiary: {{beneficiary}}
Bank: {{bank}}

Thank you.
""".trim()
    }
}
