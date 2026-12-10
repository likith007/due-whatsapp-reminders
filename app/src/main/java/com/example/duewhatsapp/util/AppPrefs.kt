package com.example.duewhatsapp.util

import android.content.Context
import org.json.JSONArray

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("due_reminders_prefs", Context.MODE_PRIVATE)

    var reminderFilter: String
        get() = prefs.getString("reminder_filter", "total") ?: "total"
        set(value) { prefs.edit().putString("reminder_filter", value).apply() }

    var reminderSort: String
        get() = prefs.getString("reminder_sort", "name") ?: "name" // name|amount|overdue|last_sent
        set(value) { prefs.edit().putString("reminder_sort", value).apply() }

    var reminderCooldownDays: Int
        get() = prefs.getInt("reminder_cooldown_days", 0)
        set(value) { prefs.edit().putInt("reminder_cooldown_days", value).apply() }

    var reminderHideCooldown: Boolean
        get() = prefs.getBoolean("reminder_hide_cooldown", false)
        set(value) { prefs.edit().putBoolean("reminder_hide_cooldown", value).apply() }

    var sentFilter: String
        get() = prefs.getString("sent_filter", "all") ?: "all" // all|sent|not_sent
        set(value) { prefs.edit().putString("sent_filter", value).apply() }

    var themeMode: String
        get() = prefs.getString("theme_mode", "auto") ?: "auto" // auto|green|blue|dark|contrast
        set(value) { prefs.edit().putString("theme_mode", value).apply() }

    var numbersSavedSinceBackup: Int
        get() = prefs.getInt("numbers_saved_since_backup", 0)
        set(value) { prefs.edit().putInt("numbers_saved_since_backup", value).apply() }

    var lastBackupAt: Long
        get() = prefs.getLong("last_backup_at", 0L)
        set(value) { prefs.edit().putLong("last_backup_at", value).apply() }

    var backupReminderSnoozedUntil: Long
        get() = prefs.getLong("backup_reminder_snoozed_until", 0L)
        set(value) { prefs.edit().putLong("backup_reminder_snoozed_until", value).apply() }

    fun getHiddenForReport(reportKey: String): Set<String> {
        val raw = prefs.getString("hidden_$reportKey", null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet { for (i in 0 until arr.length()) add(arr.optString(i)) }.filter { it.isNotBlank() }.toSet()
        }.getOrDefault(emptySet())
    }

    fun setHiddenForReport(reportKey: String, values: Set<String>) {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        prefs.edit().putString("hidden_$reportKey", arr.toString()).apply()
    }

    var filterPresetsJson: String
        get() = prefs.getString("filter_presets_json", "[]") ?: "[]"
        set(value) { prefs.edit().putString("filter_presets_json", value).apply() }
}
