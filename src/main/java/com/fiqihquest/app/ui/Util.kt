package com.fiqihquest.app.ui

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.fiqihquest.app.data.AttemptResult
import com.fiqihquest.app.data.Chapter
import com.fiqihquest.app.data.ProgressEntity

/** Hasil terakhir (kuis/simulasi) untuk ditampilkan di layar Hasil. */
object Session {
    var result: AttemptResult? = null
}

fun statusText(p: ProgressEntity?): String = when (p?.status) {
    2 -> "Selesai"
    1 -> "Sedang dipelajari"
    else -> "Belum dipelajari"
}

fun doneUnits(ch: Chapter, p: Map<String, ProgressEntity>): Int =
    ch.units.count { p[it.id]?.status == 2 }

fun <T : Fragment> T.withArgs(vararg p: Pair<String, Any?>): T = apply { arguments = bundleOf(*p) }
