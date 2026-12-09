package com.example.duewhatsapp.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SavedCustomer::class,
        ReportSnapshotEntity::class,
        ReportRowEntity::class,
        PaymentEntity::class,
        ReminderEventEntity::class,
        ImportHistoryEntity::class,
        MessageTemplateEntity::class,
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedCustomerDao(): SavedCustomerDao
    abstract fun reportDao(): ReportDao
    abstract fun paymentDao(): PaymentDao
    abstract fun reminderDao(): ReminderDao
    abstract fun importHistoryDao(): ImportHistoryDao
    abstract fun messageTemplateDao(): MessageTemplateDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `report_snapshots` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fileName` TEXT,
                        `importedAt` INTEGER NOT NULL,
                        `rowCount` INTEGER NOT NULL,
                        `totalOutstandingPaise` INTEGER NOT NULL,
                        `totalOverduePaise` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_report_snapshots_importedAt` ON `report_snapshots` (`importedAt`)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `report_rows` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `snapshotId` INTEGER NOT NULL,
                        `asmName` TEXT NOT NULL,
                        `customerNo` TEXT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `city` TEXT NOT NULL,
                        `due0To15Paise` INTEGER NOT NULL,
                        `due16To30Paise` INTEGER NOT NULL,
                        `due31To45Paise` INTEGER NOT NULL,
                        `due46To60Paise` INTEGER NOT NULL,
                        `due61To90Paise` INTEGER NOT NULL,
                        `dueAbove90Paise` INTEGER NOT NULL,
                        `totalOutstandingPaise` INTEGER NOT NULL,
                        `virtualAccountNo` TEXT NOT NULL,
                        `bankIfsc` TEXT NOT NULL,
                        `beneficiaryName` TEXT NOT NULL,
                        `bankName` TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_report_rows_snapshotId` ON `report_rows` (`snapshotId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_report_rows_customerNo` ON `report_rows` (`customerNo`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_report_rows_snapshotId_customerNo` ON `report_rows` (`snapshotId`, `customerNo`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `payments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `customerNo` TEXT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `amountPaise` INTEGER NOT NULL,
                        `paidAt` INTEGER NOT NULL,
                        `method` TEXT NOT NULL,
                        `reference` TEXT,
                        `note` TEXT,
                        `snapshotId` INTEGER,
                        `allocationPaise` INTEGER NOT NULL,
                        `unallocatedPaise` INTEGER NOT NULL,
                        `reversedAt` INTEGER,
                        `reversalReason` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_customerNo` ON `payments` (`customerNo`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_paidAt` ON `payments` (`paidAt`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `reminder_events` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `customerNo` TEXT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `phoneNumber` TEXT NOT NULL,
                        `amountPaise` INTEGER NOT NULL,
                        `bucket` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `note` TEXT
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminder_events_customerNo` ON `reminder_events` (`customerNo`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminder_events_createdAt` ON `reminder_events` (`createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminder_events_status` ON `reminder_events` (`status`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `import_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fileName` TEXT,
                        `importedAt` INTEGER NOT NULL,
                        `sheetName` TEXT,
                        `rowCount` INTEGER NOT NULL,
                        `importedCount` INTEGER NOT NULL,
                        `duplicateCount` INTEGER NOT NULL,
                        `invalidCount` INTEGER NOT NULL,
                        `warningCount` INTEGER NOT NULL,
                        `totalOutstandingPaise` INTEGER NOT NULL,
                        `summary` TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_import_history_importedAt` ON `import_history` (`importedAt`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `message_templates` (
                        `key` TEXT NOT NULL PRIMARY KEY,
                        `title` TEXT NOT NULL,
                        `body` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "due_whatsapp.db"
            ).addMigrations(MIGRATION_1_2)
             .build().also { INSTANCE = it }
        }
    }
}
