package com.fiqihquest.app.ui

import android.view.ViewGroup
import android.widget.LinearLayout
import com.fiqihquest.app.R

class OnboardingFragment : ScreenFragment() {
    override val showBack = false
    override val reloadOnResume = false
    override fun caption() = "Mulai perjalanan belajarmu"

    private var grade = "VII"
    private var nameText = ""

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val hero = Kit.card(c, R.color.fq_hero, 20, 20, null)
        hero.add(Kit.text(c, "Assalamu'alaikum!", 22f, true, R.color.fq_on_hero))
        hero.add(Kit.text(c, "Selamat datang di Fiqih Quest", 14f, false, R.color.fq_on_hero_muted), 4)
        hero.add(Kit.text(c, "Belajar Fiqih dengan cara yang bertahap dan menyenangkan.", 13f, false, R.color.fq_on_hero_muted), 12)
        body.add(hero, 12)

        body.add(Kit.h2(c, "Buat profil lokal"), 24)
        body.add(Kit.muted(c, "Tidak perlu membuat akun atau terhubung ke internet."), 4)

        val input = Kit.input(c, "Masukkan nama")
        input.setText(nameText)
        body.add(input, 16)

        body.add(Kit.text(c, "Pilih kelas", 14f, true), 20)
        val row = LinearLayout(c)
        listOf("VII", "VIII", "IX").forEachIndexed { i, g ->
            val chip = Kit.chip(c, g, g == grade) {
                nameText = input.text.toString()
                grade = g
                refresh()
            }
            row.add(chip, start = if (i == 0) 0 else 10, width = 0, height = Kit.dp(c, 48), weight = 1f)
        }
        body.add(row, 8)
        body.add(Kit.muted(c, "Kelas dapat diganti kapan saja.", 12f), 8)

        body.add(Kit.button(c, "Mulai Belajar") {
            val n = input.text.toString().trim()
            if (n.isEmpty()) {
                input.error = "Nama wajib diisi"
            } else {
                app.prefs.name = n
                app.prefs.grade = grade
                nav.setRoot(DashboardFragment())
            }
        }, 24)
    }
}
