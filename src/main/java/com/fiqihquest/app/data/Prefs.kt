package com.fiqihquest.app.data

import android.content.Context

/** Profil dan pengaturan ringan, disimpan lokal di perangkat. */
class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("fiqih_quest", Context.MODE_PRIVATE)

    var name: String
        get() = sp.getString("name", "") ?: ""
        set(v) = sp.edit().putString("name", v).apply()

    var grade: String
        get() = sp.getString("grade", "VII") ?: "VII"
        set(v) = sp.edit().putString("grade", v).apply()

    var theme: String
        get() = sp.getString("theme", "light") ?: "light"
        set(v) = sp.edit().putString("theme", v).apply()

    var dailyTarget: Int
        get() = sp.getInt("daily_target", 3)
        set(v) = sp.edit().putInt("daily_target", v).apply()

    var lastUnitId: String
        get() = sp.getString("last_unit", "") ?: ""
        set(v) = sp.edit().putString("last_unit", v).apply()

    val onboarded: Boolean get() = name.isNotBlank()

    fun clear() = sp.edit().clear().apply()
}
