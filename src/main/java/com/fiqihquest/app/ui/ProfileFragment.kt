package com.fiqihquest.app.ui

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.lifecycle.lifecycleScope
import com.fiqihquest.app.R
import com.fiqihquest.app.applyTheme
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ProfileFragment : ScreenFragment() {
    override fun caption() = "Profil"

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val p = app.prefs
        val initials = p.name.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }

        val card = Kit.card(c)
        card.orientation = LinearLayout.HORIZONTAL
        card.gravity = Gravity.CENTER_VERTICAL
        card.add(Kit.text(c, initials.ifEmpty { "?" }, 26f, true, R.color.fq_button), width = Kit.dp(c, 64))
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        col.add(Kit.text(c, p.name, 16f, true))
        col.add(Kit.muted(c, "Kelas ${p.grade} · Profil lokal", 12f), 2)
        card.add(col, width = 0, weight = 1f)
        body.add(card, 12)

        body.add(Kit.h2(c, "Pengaturan"), 24)
        body.add(Kit.rowCard(c, "Data profil") { editProfile() }, 10)
        body.add(Kit.rowCard(c, "Target harian", "${p.dailyTarget} aktivitas per hari") { editTarget() }, 10)
        body.add(Kit.rowCard(c, "Tema aplikasi", themeLabel(p.theme)) { nav.push(ThemeFragment()) }, 10)
        body.add(Kit.rowCard(c, "Informasi aplikasi") { showInfo() }, 10)
        body.add(Kit.rowCard(c, "Reset data", "Hapus profil dan seluruh progres") { confirmReset() }, 10)
    }

    private fun themeLabel(t: String) = when (t) {
        "dark" -> "Dark"
        "system" -> "Ikuti sistem"
        else -> "Light"
    }

    private fun editProfile() {
        val c = requireContext()
        val wrap = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Kit.dp(c, 24), Kit.dp(c, 8), Kit.dp(c, 24), 0)
        }
        val input = Kit.input(c, "Nama siswa")
        input.setText(app.prefs.name)
        wrap.addView(input)
        val group = RadioGroup(c)
        listOf("VII", "VIII", "IX").forEach { g ->
            val rb = RadioButton(c)
            rb.id = View.generateViewId()
            rb.text = "Kelas $g"
            rb.tag = g
            rb.isChecked = g == app.prefs.grade
            group.addView(rb)
        }
        wrap.addView(group)
        MaterialAlertDialogBuilder(c)
            .setTitle("Data profil")
            .setView(wrap)
            .setPositiveButton("Simpan") { _, _ ->
                val n = input.text.toString().trim()
                if (n.isNotEmpty()) app.prefs.name = n
                val rb = group.findViewById<RadioButton>(group.checkedRadioButtonId)
                if (rb != null) app.prefs.grade = rb.tag as String
                refresh()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun editTarget() {
        val items = (1..6).map { "$it aktivitas" }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Target harian")
            .setSingleChoiceItems(items, app.prefs.dailyTarget - 1) { d, which ->
                app.prefs.dailyTarget = which + 1
                d.dismiss()
                refresh()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showInfo() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Fiqih Quest v0.1.0")
            .setMessage(
                "Aplikasi pembelajaran Fiqih untuk siswa MTs kelas VII–IX.\n\n" +
                    "Data tersimpan di perangkat dan tidak memerlukan internet.\n\n" +
                    "Konten masih berstatus draf dan perlu divalidasi guru Fiqih."
            )
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun confirmReset() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Reset data?")
            .setMessage("Profil, progres, XP, streak, dan badge akan dihapus dari perangkat ini. Tindakan ini tidak dapat dibatalkan.")
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    app.store.resetAll()
                    applyTheme(app.prefs.theme)
                    nav.setRoot(OnboardingFragment())
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
