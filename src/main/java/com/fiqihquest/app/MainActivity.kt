package com.fiqihquest.app

import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.fiqihquest.app.ui.DashboardFragment
import com.fiqihquest.app.ui.OnboardingFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val frame = FrameLayout(this)
        frame.id = R.id.container
        setContentView(frame)
        if (savedInstanceState == null) {
            setRoot(if (app.prefs.onboarded) DashboardFragment() else OnboardingFragment())
        }
    }

    /** Buka layar baru di atas layar sekarang (tombol kembali akan kembali ke layar sebelumnya). */
    fun push(f: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, f)
            .addToBackStack(null)
            .commit()
    }

    /** Ganti layar paling atas (dipakai dari Kuis/Simulasi ke Hasil). */
    fun replaceTop(f: Fragment) {
        supportFragmentManager.popBackStackImmediate()
        push(f)
    }

    /** Jadikan layar ini akar baru dan buang seluruh riwayat navigasi. */
    fun setRoot(f: Fragment) {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction().replace(R.id.container, f).commit()
    }

    /** Kembali ke Dashboard (akar). */
    fun toRoot() {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
    }

    fun back() {
        onBackPressedDispatcher.onBackPressed()
    }
}
