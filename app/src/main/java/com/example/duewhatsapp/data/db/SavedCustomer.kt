package com.example.duewhatsapp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Permanently saved mapping of a customer I handle to their WhatsApp mobile number.
 * customerNo (Customer Code) is the unique key because names can duplicate across/same city.
 */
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
