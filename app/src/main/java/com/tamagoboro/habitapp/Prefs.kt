package com.tamagoboro.habitapp

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var reminderEnabled: Boolean
        get() = sp.getBoolean("reminder_enabled", false)
        set(v) = sp.edit().putBoolean("reminder_enabled", v).apply()

    var reminderHour: Int
        get() = sp.getInt("reminder_hour", 21)
        set(v) = sp.edit().putInt("reminder_hour", v).apply()

    /** 「実績解除！」をもう見せたバッジ */
    var seenBadges: Set<String>
        get() = sp.getStringSet("seen_badges", emptySet()) ?: emptySet()
        set(v) = sp.edit().putStringSet("seen_badges", v.toSet()).apply()

    var reminderMinute: Int
        get() = sp.getInt("reminder_minute", 0)
        set(v) = sp.edit().putInt("reminder_minute", v).apply()
}
