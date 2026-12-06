package com.fiqihquest.app.ui

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import com.fiqihquest.app.R
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.Simulation
import kotlinx.coroutines.launch

/** Simulasi interaktif: menyusun langkah praktik sesuai urutan yang benar. */
class SimulationFragment : ScreenFragment() {
    override val reloadOnResume = false
    override fun caption() = "Latihan · Simulasi"

    private val sim: Simulation get() = ContentRepo.simulation(requireArguments().getString("sim")!!)!!
    private var started = false
    private var shuffled: List<Int> = emptyList()
    private val order = mutableListOf<Int>()
    private var finishing = false
    private var box: LinearLayout? = null

    override fun build(body: LinearLayout) {
        box = body
        render()
    }

    private fun render() {
        val b = box ?: return
        val c = requireContext()
        val s = sim
        b.removeAllViews()
        b.add(Kit.muted(c, caption()), 4)
        if (!started) intro(b, s) else play(b, s)
    }

    private fun intro(b: LinearLayout, s: Simulation) {
        val c = requireContext()
        b.add(Kit.h1(c, s.title), 4)
        b.add(Kit.muted(c, "Belajar melalui langkah dan umpan balik."), 4)

        val tile = Kit.card(c, R.color.fq_tile_teal, 16, 16, null)
        tile.add(Kit.text(c, "SIMULASI INTERAKTIF", 11f, true, R.color.fq_button))
        tile.add(Kit.text(c, "Pahami urutan praktik", 16f, true), 6)
        tile.add(Kit.muted(c, s.intro, 13f), 4)
        b.add(tile, 16)

        b.add(Kit.h2(c, "Tahapan simulasi"), 20)
        listOf("Baca petunjuk", "Amati langkah-langkahnya", "Pilih urutan yang tepat", "Periksa hasil dan pembahasan")
            .forEachIndexed { i, t ->
                val row = Kit.card(c, R.color.fq_surface, 14, 12)
                row.orientation = LinearLayout.HORIZONTAL
                row.gravity = Gravity.CENTER_VERTICAL
                row.add(Kit.circle(c, "${i + 1}", R.color.fq_button, R.color.fq_on_button), width = Kit.dp(c, 28), height = Kit.dp(c, 28))
                row.add(Kit.text(c, t, 14f, true), start = 12, width = 0, weight = 1f)
                b.add(row, 10)
            }

        if (s.reviewStatus != "approved") {
            val note = Kit.card(c, R.color.fq_tile_amber, 14, 12, null)
            note.add(Kit.text(c, "Status konten: draf, belum divalidasi guru.", 12f, true))
            b.add(note, 16)
        }
        b.add(Kit.button(c, "Mulai Simulasi") {
            started = true
            order.clear()
            do {
                shuffled = s.steps.indices.shuffled()
            } while (s.steps.size > 1 && shuffled == s.steps.indices.toList())
            render()
        }, 20)
    }

    private fun play(b: LinearLayout, s: Simulation) {
        val c = requireContext()
        b.add(Kit.h1(c, "Susun urutan yang benar"), 4)
        b.add(Kit.muted(c, "Ketuk langkah satu per satu sesuai urutan. Ketuk langkah terakhir yang dipilih untuk membatalkannya."), 6)

        shuffled.forEach { step ->
            val pos = order.indexOf(step)
            val chosen = pos >= 0
            val card = Kit.card(
                c, if (chosen) R.color.fq_tile_teal else R.color.fq_surface, 14, 14,
                if (chosen) R.color.fq_button else R.color.fq_border
            ) {
                if (pos == -1) order.add(step)
                else if (pos == order.lastIndex) order.removeAt(pos)
                render()
            }
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL
            card.add(
                Kit.circle(c, if (chosen) "${pos + 1}" else "·",
                    if (chosen) R.color.fq_button else R.color.fq_track,
                    if (chosen) R.color.fq_on_button else R.color.fq_muted),
                width = Kit.dp(c, 28), height = Kit.dp(c, 28)
            )
            card.add(Kit.text(c, s.steps[step], 15f), start = 12, width = 0, weight = 1f)
            b.add(card, 10)
        }

        if (order.size == s.steps.size) {
            b.add(Kit.button(c, "Periksa urutan") { finish(s) }, 20)
        } else {
            b.add(Kit.button(c, "Periksa urutan", Btn.DISABLED), 20)
        }
    }

    private fun finish(s: Simulation) {
        if (finishing) return
        finishing = true
        viewLifecycleOwner.lifecycleScope.launch {
            Session.result = app.store.recordSimulation(s, order.toList())
            nav.replaceTop(ResultFragment())
        }
    }
}
