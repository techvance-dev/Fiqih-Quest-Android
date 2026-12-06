package com.fiqihquest.app.ui

import android.view.Gravity
import android.widget.LinearLayout
import com.fiqihquest.app.R
import com.fiqihquest.app.applyTheme

class ThemeFragment : ScreenFragment() {
    override fun caption() = "Pengaturan tampilan"
    override val reloadOnResume = false

    private var selected: String? = null

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val sel = selected ?: app.prefs.theme.also { selected = it }

        body.add(Kit.h1(c, "Tema aplikasi"), 4)
        body.add(Kit.muted(c, "Pilih tampilan yang nyaman untuk belajar."), 4)

        val options = listOf(
            Triple("light", "Light", "Tampilan terang dan bersih"),
            Triple("dark", "Dark", "Tampilan gelap untuk kondisi minim cahaya"),
            Triple("system", "Sistem", "Mengikuti pengaturan perangkat")
        )
        options.forEach { (key, title, desc) ->
            val on = key == sel
            val card = Kit.card(
                c, if (on) R.color.fq_tile_teal else R.color.fq_surface, 16, 16,
                if (on) R.color.fq_button else R.color.fq_border
            ) { selected = key; refresh() }
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL
            val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            col.add(Kit.text(c, title, 15f, true))
            col.add(Kit.muted(c, desc, 12f), 2)
            card.add(col, width = 0, weight = 1f)
            card.add(
                Kit.text(c, if (on) "✓" else "○", 20f, true, if (on) R.color.fq_button else R.color.fq_muted),
                start = 8, width = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            )
            body.add(card, 12)
        }

        val note = Kit.card(c, R.color.fq_tile_purple, 14, 14, null)
        note.add(Kit.text(c, "Preferensi tema disimpan di perangkat.", 13f))
        body.add(note, 16)

        body.add(Kit.button(c, "Simpan Pengaturan") {
            app.prefs.theme = selected ?: "light"
            applyTheme(app.prefs.theme)
            nav.back()
        }, 20)
    }
}
