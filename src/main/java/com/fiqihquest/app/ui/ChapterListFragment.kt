package com.fiqihquest.app.ui

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.fiqihquest.app.R
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.ProgressEntity

class ChapterListFragment : ScreenFragment() {
    private val gradeId: String get() = requireArguments().getString("grade")!!
    private var semester = 1
    private var progress: Map<String, ProgressEntity> = emptyMap()

    override fun caption() = "Kelas $gradeId"
    override suspend fun load() { progress = app.store.progressMap() }

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val g = ContentRepo.grade(gradeId) ?: return
        body.add(Kit.h1(c, "Pilih semester"), 4)

        val tabs = LinearLayout(c)
        g.semesters.forEachIndexed { i, s ->
            val tab = Kit.chip(c, "Semester $s", s == semester) { semester = s; refresh() }
            tabs.add(tab, start = if (i == 0) 0 else 10, width = 0, height = Kit.dp(c, 44), weight = 1f)
        }
        body.add(tabs, 16)

        val chapters = g.chapters.filter { it.semester == semester }
        body.add(Kit.muted(c, "Semester $semester · ${chapters.size} Bab"), 16)

        chapters.forEach { ch ->
            val done = doneUnits(ch, progress)
            val started = ch.units.any { progress[it.id] != null }
            val sub = if (started) "$done dari ${ch.units.size} unit selesai" else "Belum dimulai"
            val card = Kit.card(c) { nav.push(ChapterDetailFragment().withArgs("chapter" to ch.id)) }
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL
            card.add(Kit.text(c, "%02d".format(ch.no), 13f, true, R.color.fq_muted), width = Kit.dp(c, 32))
            val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            col.add(Kit.text(c, ch.title, 15f, true))
            col.add(Kit.muted(c, sub, 12f), 2)
            card.add(col, width = 0, weight = 1f)
            card.add(Kit.text(c, "›", 20f, true, R.color.fq_button), start = 8, width = ViewGroup.LayoutParams.WRAP_CONTENT)
            body.add(card, 12)
        }
    }
}
