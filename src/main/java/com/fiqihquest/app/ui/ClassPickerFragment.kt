package com.fiqihquest.app.ui

import android.widget.LinearLayout
import com.fiqihquest.app.data.ContentRepo

class ClassPickerFragment : ScreenFragment() {
    override fun caption() = "Pilih kelas"

    override fun build(body: LinearLayout) {
        val c = requireContext()
        body.add(Kit.h1(c, "Belajar Fiqih"), 4)
        body.add(Kit.muted(c, "Semua tingkat dapat diakses sejak awal."), 4)
        ContentRepo.grades.forEach { g ->
            body.add(
                Kit.rowCard(
                    c, g.subtitle,
                    g.semesters.joinToString(" · ") { "Semester $it" },
                    eyebrow = "KELAS ${g.id}"
                ) { nav.push(ChapterListFragment().withArgs("grade" to g.id)) },
                12
            )
        }
    }
}
