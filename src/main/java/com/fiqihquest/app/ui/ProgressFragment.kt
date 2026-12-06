package com.fiqihquest.app.ui

import android.view.ViewGroup
import android.widget.LinearLayout
import com.fiqihquest.app.R
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.ProgressEntity
import com.fiqihquest.app.data.Rules
import kotlin.math.roundToInt

class ProgressFragment : ScreenFragment() {
    private var prog: Map<String, ProgressEntity> = emptyMap()
    private var attempts = 0
    private var avg: Int? = null

    override fun caption() = "Perkembangan belajar"

    override suspend fun load() {
        prog = app.store.progressMap()
        attempts = app.store.attemptCount()
        avg = app.store.avgScore()
    }

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val chapters = ContentRepo.allChapters()
        val chaptersDone = chapters.count { ch -> ch.units.isNotEmpty() && ch.units.all { prog[it.id]?.status == 2 } }
        val unitIds = ContentRepo.allUnitIds()
        val practiced = prog.values.filter { it.attempts > 0 && it.unitId in unitIds }
        val mastery = if (practiced.isEmpty()) null else practiced.map { it.bestScore }.average().roundToInt()

        body.add(Kit.h1(c, "Ringkasan progres"), 4)

        val stats = LinearLayout(c)
        stats.add(stat("Bab selesai", "$chaptersDone"), width = 0, weight = 1f)
        stats.add(stat("Latihan selesai", "$attempts"), start = 10, width = 0, weight = 1f)
        stats.add(stat("Rata-rata nilai", avg?.toString() ?: "–"), start = 10, width = 0, weight = 1f)
        body.add(stats, 16)

        val m = Kit.card(c)
        m.add(Kit.text(c, "Penguasaan materi", 15f, true))
        m.add(Kit.text(c, if (mastery == null) "–" else "$mastery%", 28f, true, R.color.fq_button), 6)
        m.add(Kit.muted(c, if (mastery == null) "Selesaikan latihan untuk melihat penguasaan." else "Rata-rata nilai terbaik pada unit yang sudah dilatih.", 12f), 2)
        m.add(Kit.progress(c, mastery ?: 0), 10, height = Kit.dp(c, 8))
        body.add(m, 12)

        body.add(Kit.h2(c, "Riwayat belajar"), 24)
        val history = chapters.mapNotNull { ch ->
            val rows = ch.units.mapNotNull { prog[it.id] }
            if (rows.isEmpty()) null else Triple(ch, rows, rows.maxOf { it.updatedAt })
        }.sortedByDescending { it.third }.take(6)

        if (history.isEmpty()) {
            body.add(Kit.muted(c, "Belum ada riwayat. Mulai dari menu Belajar."), 8)
        }
        history.forEach { (ch, rows, _) ->
            val allDone = ch.units.all { prog[it.id]?.status == 2 }
            val weak = rows.any { it.attempts > 0 && it.bestScore < Rules.PASS_SCORE }
            val status = when {
                allDone -> "Selesai"
                weak -> "Perlu pengulangan"
                else -> "Sedang dipelajari"
            }
            body.add(
                Kit.rowCard(c, ch.title, status) {
                    nav.push(ChapterDetailFragment().withArgs("chapter" to ch.id))
                }, 10
            )
        }
    }

    private fun stat(label: String, value: String): LinearLayout {
        val c = requireContext()
        val card = Kit.card(c, pad = 12)
        card.add(Kit.muted(c, label, 11f))
        card.add(Kit.text(c, value, 24f, true, R.color.fq_button), 6)
        return card
    }
}
