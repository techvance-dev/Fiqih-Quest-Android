package com.fiqihquest.app.ui

import android.widget.LinearLayout
import com.fiqihquest.app.R
import com.fiqihquest.app.data.Chapter
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.ProgressEntity

class ChapterDetailFragment : ScreenFragment() {
    private val chapter: Chapter get() = ContentRepo.chapter(requireArguments().getString("chapter")!!)!!
    private var progress: Map<String, ProgressEntity> = emptyMap()

    override fun caption() = "Bab ${chapter.no}"
    override suspend fun load() { progress = app.store.progressMap() }

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val ch = chapter
        body.add(Kit.h1(c, ch.title), 4)
        body.add(Kit.muted(c, "${ch.units.size} unit pembelajaran"), 4)

        ch.units.forEachIndexed { i, u ->
            val p = progress[u.id]
            val done = p?.status == 2
            body.add(
                Kit.rowCard(
                    c, u.title, statusText(p), eyebrow = "UNIT ${i + 1}",
                    trailing = if (done) "✓" else "›",
                    trailingColor = if (done) R.color.fq_success else R.color.fq_button
                ) { nav.push(LessonFragment().withArgs("unit" to u.id)) },
                12
            )
        }

        val hasQuestions = ch.units.any { it.questions.isNotEmpty() }
        if (hasQuestions) {
            body.add(Kit.button(c, "Evaluasi Bab") {
                nav.push(QuizFragment().withArgs("kind" to "chapter", "target" to ch.id))
            }, 24)
        } else {
            body.add(Kit.button(c, "Evaluasi Bab (soal belum tersedia)", Btn.DISABLED), 24)
        }
    }
}
