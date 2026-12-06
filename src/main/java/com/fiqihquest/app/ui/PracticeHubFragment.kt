package com.fiqihquest.app.ui

import android.widget.LinearLayout
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.ProgressEntity
import com.fiqihquest.app.data.Rules

/** Menu Latihan: ulangi materi yang lemah (review) dan simulasi. */
class PracticeHubFragment : ScreenFragment() {
    private var progress: Map<String, ProgressEntity> = emptyMap()

    override fun caption() = "Latihan"
    override suspend fun load() { progress = app.store.progressMap() }

    override fun build(body: LinearLayout) {
        val c = requireContext()
        body.add(Kit.h1(c, "Asah pemahaman"), 4)
        body.add(Kit.muted(c, "Ulangi materi yang perlu diperbaiki atau coba simulasi."), 4)

        body.add(Kit.h2(c, "Perlu diulang"), 20)
        val weak = progress.values
            .filter { it.attempts > 0 && it.bestScore < Rules.PASS_SCORE && ContentRepo.unit(it.unitId) != null }
            .sortedBy { it.bestScore }
        if (weak.isEmpty()) {
            body.add(Kit.muted(c, "Belum ada materi yang perlu diulang. Selesaikan latihan untuk melihat rekomendasi di sini."), 8)
        } else {
            weak.forEach { p ->
                val u = ContentRepo.unit(p.unitId) ?: return@forEach
                val ch = ContentRepo.chapter(u.chapterId)
                body.add(
                    Kit.rowCard(c, u.title, "Nilai terbaik ${p.bestScore}", eyebrow = ch?.title?.uppercase()) {
                        nav.push(QuizFragment().withArgs("kind" to "unit", "target" to u.id))
                    }, 10
                )
            }
        }

        body.add(Kit.h2(c, "Simulasi"), 24)
        ContentRepo.simulations.forEach { s ->
            body.add(
                Kit.rowCard(c, s.title, "Susun langkah praktik dengan urutan yang benar") {
                    nav.push(SimulationFragment().withArgs("sim" to s.id))
                }, 10
            )
        }
    }
}
