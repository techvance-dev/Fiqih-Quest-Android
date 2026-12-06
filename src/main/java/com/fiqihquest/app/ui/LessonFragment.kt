package com.fiqihquest.app.ui

import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Toast
import com.fiqihquest.app.R
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.LessonUnit
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LessonFragment : ScreenFragment() {
    private val lesson: LessonUnit get() = ContentRepo.unit(requireArguments().getString("unit")!!)!!
    private var done = false

    override fun caption(): String {
        val ch = ContentRepo.chapter(lesson.chapterId)!!
        return "Bab ${ch.no} · Unit ${ch.units.indexOfFirst { it.id == lesson.id } + 1}"
    }

    override suspend fun load() {
        app.store.openUnit(lesson.id)
        done = app.store.progressMap()[lesson.id]?.status == 2
    }

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val l = lesson
        body.add(Kit.h1(c, l.title), 4)

        val illus = Kit.card(c, R.color.fq_tile_teal, 16, 16, null)
        illus.gravity = Gravity.CENTER_VERTICAL
        illus.minimumHeight = Kit.dp(c, 120)
        illus.add(Kit.text(c, "ILUSTRASI MATERI", 11f, true, R.color.fq_button))
        illus.add(Kit.muted(c, "Area visual pendukung pembelajaran", 12f), 4)
        body.add(illus, 16)

        body.add(Kit.h2(c, "Tujuan pembelajaran"), 20)
        body.add(Kit.text(c, l.objective, 14f, false, R.color.fq_muted), 6)

        body.add(Kit.h2(c, "Materi utama"), 20)
        val mat = Kit.card(c)
        mat.add(Kit.text(c, l.body, 15f))
        body.add(mat, 8)

        if (l.summary.isNotBlank()) {
            body.add(Kit.h2(c, "Rangkuman"), 20)
            body.add(Kit.text(c, l.summary, 14f), 6)
        }

        if (l.reviewStatus != "approved") {
            val note = Kit.card(c, R.color.fq_tile_amber, 14, 12, null)
            note.add(Kit.text(c, "Status konten: draf, belum divalidasi guru.", 12f, true))
            body.add(note, 16)
        }
        if (l.source.isNotBlank()) body.add(Kit.muted(c, "Sumber: ${l.source}", 12f), 10)

        if (l.questions.isNotEmpty()) {
            body.add(Kit.button(c, "Mulai latihan") {
                nav.push(QuizFragment().withArgs("kind" to "unit", "target" to l.id))
            }, 24)
        } else if (!done) {
            body.add(Kit.button(c, "Tandai selesai") {
                viewLifecycleOwner.lifecycleScope.launch {
                    val xp = app.store.completeUnit(l.id)
                    Toast.makeText(requireContext(), if (xp > 0) "+$xp XP" else "Unit selesai", Toast.LENGTH_SHORT).show()
                    refresh()
                }
            }, 24)
        } else {
            body.add(Kit.button(c, "Unit sudah selesai ✓", Btn.DISABLED), 24)
        }
    }
}
