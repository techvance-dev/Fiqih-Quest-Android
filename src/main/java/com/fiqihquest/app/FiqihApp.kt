package com.fiqihquest.app

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.fiqihquest.app.data.AppDatabase
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.Prefs
import com.fiqihquest.app.data.Store

class FiqihApp : Application() {
    lateinit var prefs: Prefs
    lateinit var db: AppDatabase
    lateinit var store: Store

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        db = AppDatabase.get(this)
        store = Store(db, prefs)
        ContentRepo.load(this)
        applyTheme(prefs.theme)
    }
}

val Context.app: FiqihApp get() = applicationContext as FiqihApp

/** theme: "light" (default), "dark", atau "system". */
fun applyTheme(theme: String) {
    AppCompatDelegate.setDefaultNightMode(
        when (theme) {
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            "system" -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            else -> AppCompatDelegate.MODE_NIGHT_NO
        }
    )
}
