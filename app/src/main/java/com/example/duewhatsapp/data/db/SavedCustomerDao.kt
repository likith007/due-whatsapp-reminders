package com.example.duewhatsapp.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCustomerDao {
    @Query("SELECT * FROM saved_customers ORDER BY customerName COLLATE NOCASE, customerNo")
    fun observeAll(): Flow<List<SavedCustomer>>

    @Query("SELECT * FROM saved_customers")
    suspend fun getAll(): List<SavedCustomer>

    @Query("SELECT * FROM saved_customers WHERE customerNo = :customerNo LIMIT 1")
    suspend fun getById(customerNo: String): SavedCustomer?

    @Upsert
    suspend fun upsert(customer: SavedCustomer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<SavedCustomer>)

    @Delete
    suspend fun delete(customer: SavedCustomer)

    @Query("DELETE FROM saved_customers WHERE customerNo = :customerNo")
    suspend fun deleteById(customerNo: String)

    @Query("UPDATE saved_customers SET lastSentTimestamp = :ts WHERE customerNo = :customerNo")
    suspend fun markSent(customerNo: String, ts: Long)

    @Query("UPDATE saved_customers SET followUpNote = :note WHERE customerNo = :customerNo")
    suspend fun updateNote(customerNo: String, note: String?)
}
