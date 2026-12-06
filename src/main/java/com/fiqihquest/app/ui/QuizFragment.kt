package com.fiqihquest.app.ui

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import com.fiqihquest.app.R
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.Item
import com.fiqihquest.app.data.Question
import kotlinx.coroutines.launch

/** Latihan unit (kind = "unit") atau evaluasi bab (kind = "chapter"). */
class QuizFragment : ScreenFragment() {
    override val reloadOnResume = false

    private val kind: String get() = requireArguments().getString("kind")!!
    private val target: String get() = requireArguments().getString("target")!!

    private var prepared = false
    private var questions: List<Question> = emptyList()
    private var title = ""
    private var idx = 0
    private var selected = -1
    private var checked = false
    private var finishing = false
    private val items = mutableListOf<Item>()
    private var box: LinearLayout? = null

    override fun caption() = "Latihan · $title"

    override suspend fun load() {
        if (prepared) return
        prepared = true
        if (kind == "chapter") {
            val ch = ContentRepo.chapter(target)
            title = "Evaluasi ${ch?.title ?: ""}"
            questions = ch?.units?.flatMap { it.questions }?.shuffled()?.take(10) ?: emptyList()
        } else {
            val u = ContentRepo.unit(target)
            title = ContentRepo.chapter(u?.chapterId ?: "")?.title ?: ""
            questions = u?.questions ?: emptyList()
        }
        if (kind == "unit") app.store.openUnit(target)
    }

    override fun build(body: LinearLayout) {
        box = body
        render()
    }

    private fun render() {
        val b = box ?: return
        val c = requireContext()
        b.removeAllViews()
        b.add(Kit.muted(c, caption()), 4)

        if (questions.isEmpty()) {
            b.add(Kit.h1(c, "Soal belum tersedia"), 8)
            b.add(Kit.muted(c, "Soal untuk bagian ini belum diisi. Tambahkan melalui assets/content.json dan validasi bersama guru."), 8)
            b.add(Kit.button(c, "Kembali") { nav.back() }, 24)
            return
        }

        val q = questions[idx]
        b.add(Kit.text(c, "Soal ${idx + 1} dari ${questions.size}", 13f, true, R.color.fq_button), 8)
        b.add(Kit.progress(c, idx * 100 / questions.size), 8, height = Kit.dp(c, 6))
        b.add(Kit.text(c, q.text, 20f, true), 20)
        b.add(Kit.muted(c, "Pilih satu jawaban yang paling tepat."), 6)

        q.options.forEachIndexed { i, opt ->
            val fill: Int
            val stroke: Int
            if (checked && i == q.answerIndex) {
                fill = R.color.fq_success_bg; stroke = R.color.fq_success
            } else if (checked && i == selected) {
                fill = R.color.fq_error_bg; stroke = R.color.fq_error
            } else if (!checked && i == selected) {
                fill = R.color.fq_tile_teal; stroke = R.color.fq_button
            } else {
                fill = R.color.fq_surface; stroke = R.color.fq_border
            }
            val card = Kit.card(c, fill, 14, 14, stroke, if (checked) null else ({ selected = i; render() }))
            card.orientation = LinearLayout.HORIZONTAL
            card.gravity = Gravity.CENTER_VERTICAL
            card.add(Kit.text(c, ('A' + i).toString(), 14f, true, R.color.fq_button), width = Kit.dp(c, 28))
            card.add(Kit.text(c, opt, 15f), width = 0, weight = 1f)
            b.add(card, 10)
        }

        if (checked) {
            val ok = selected == q.answerIndex
            val fb = Kit.card(c, if (ok) R.color.fq_success_bg else R.color.fq_error_bg, 14, 14, null)
            fb.add(Kit.text(c, if (ok) "Jawaban benar ✓" else "Jawaban kurang tepat", 14f, true, if (ok) R.color.fq_success else R.color.fq_error))
            if (q.explanation.isNotBlank()) fb.add(Kit.text(c, q.explanation, 13f), 6)
            b.add(fb, 14)
            val last = idx == questions.lastIndex
            b.add(Kit.button(c, if (last) "Lihat hasil" else "Soal berikutnya") {
                if (last) finish() else { idx++; selected = -1; checked = false; render() }
            }, 16)
        } else {
            if (selected >= 0) {
                b.add(Kit.button(c, "Periksa jawaban") {
                    items.add(Item(q, selected))
                    checked = true
                    render()
                }, 20)
            } else {
                b.add(Kit.button(c, "Periksa jawaban", Btn.DISABLED), 20)
            }
            b.add(Kit.muted(c, "Feedback muncul setelah jawaban diperiksa.", 12f), 8)
        }
    }

    private fun finish() {
        if (finishing) return
        finishing = true
        viewLifecycleOwner.lifecycleScope.launch {
            val r = app.store.recordAttempt(kind, target, title, items.toList())
            Session.result = r
            nav.replaceTop(ResultFragment())
        }
    }
}
