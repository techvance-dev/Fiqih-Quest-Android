package com.fiqihquest.app.ui

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.fiqihquest.app.R

class ResultFragment : ScreenFragment() {
    override val reloadOnResume = false
    private var showDetail = false

    override fun caption(): String = if (Session.result?.kind == "sim") "Hasil simulasi" else "Hasil latihan"

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val r = Session.result
        if (r == null) {
            body.add(Kit.h1(c, "Belum ada hasil"), 8)
            body.add(Kit.button(c, "Kembali") { nav.back() }, 16)
            return
        }

        val hero = Kit.card(c, R.color.fq_surface, 20, 20)
        hero.add(Kit.text(c, r.title.uppercase(), 11f, true, R.color.fq_button))
        hero.add(Kit.text(c, "${r.score}", 56f, true, R.color.fq_button, Gravity.CENTER), 8, width = ViewGroup.LayoutParams.MATCH_PARENT)
        hero.add(Kit.muted(c, "Nilai", 13f).also { it.gravity = Gravity.CENTER })
        hero.add(Kit.text(c, "${r.correct} benar · ${r.total - r.correct} salah", 14f, false, R.color.fq_text, Gravity.CENTER), 8)
        if (r.xpGained > 0) hero.add(Kit.text(c, "+${r.xpGained} XP", 14f, true, R.color.fq_secondary, Gravity.CENTER), 6)
        if (r.newBadges.isNotEmpty()) {
            hero.add(Kit.text(c, "Badge baru: " + r.newBadges.joinToString { it.title }, 13f, true, R.color.fq_amber, Gravity.CENTER), 6)
        }
        body.add(hero, 12)

        body.add(Kit.h2(c, "Tinjau jawaban"), 24)
        r.rows.forEach { row ->
            val card = Kit.card(c, R.color.fq_surface, 14, 14)
            val top = LinearLayout(c)
            top.gravity = Gravity.CENTER_VERTICAL
            top.add(
                Kit.text(c, if (row.ok) "✓" else "!", 16f, true, if (row.ok) R.color.fq_success else R.color.fq_error),
                width = Kit.dp(c, 24)
            )
            val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            col.add(Kit.text(c, row.title, 14f, true))
            col.add(
                Kit.text(c, if (row.ok) "Jawaban benar" else "Jawaban perlu diperbaiki", 12f, false,
                    if (row.ok) R.color.fq_success else R.color.fq_error), 2
            )
            top.add(col, width = 0, weight = 1f)
            card.add(top)
            if (showDetail) card.add(Kit.text(c, row.detail, 13f, false, R.color.fq_muted), 8)
            body.add(card, 10)
        }

        body.add(Kit.button(c, if (showDetail) "Sembunyikan pembahasan" else "Lihat pembahasan", Btn.DARK) {
            showDetail = !showDetail
            refresh()
        }, 20)
        body.add(Kit.button(c, "Ulangi latihan") {
            nav.replaceTop(
                if (r.kind == "sim") SimulationFragment().withArgs("sim" to r.targetId)
                else QuizFragment().withArgs("kind" to r.kind, "target" to r.targetId)
            )
        }, 12)
        body.add(Kit.button(c, "Ke Dashboard", Btn.OUTLINE) { nav.toRoot() }, 12)
    }
}
