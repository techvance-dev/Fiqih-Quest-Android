package com.fiqihquest.app.ui

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.fiqihquest.app.R
import com.fiqihquest.app.data.ContentRepo
import com.fiqihquest.app.data.ProgressEntity
import com.fiqihquest.app.data.Summary

class DashboardFragment : ScreenFragment() {
    override val showBack = false
    private var summary: Summary? = null
    private var progress: Map<String, ProgressEntity> = emptyMap()

    override fun caption() = "Assalamu'alaikum, ${app.prefs.name}!"

    override suspend fun load() {
        summary = app.store.summary()
        progress = app.store.progressMap()
    }

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val s = summary ?: return

        val hero = Kit.card(c, R.color.fq_hero, 20, 20, null)
        hero.add(Kit.text(c, "Assalamu'alaikum!", 22f, true, R.color.fq_on_hero))
        hero.add(Kit.text(c, "Siap belajar Fiqih hari ini?", 14f, false, R.color.fq_on_hero_muted), 4)
        hero.add(Kit.text(c, "Level ${s.level.level} · ${s.level.name}", 12f, true, R.color.fq_on_hero_muted), 12)
        body.add(hero, 12)

        val stats = LinearLayout(c)
        val xpCard = Kit.card(c)
        xpCard.add(Kit.text(c, "✦ ${s.totalXp} XP", 18f, true, R.color.fq_secondary))
        xpCard.add(Kit.muted(c, "Total pengalaman", 12f), 2)
        val streakCard = Kit.card(c)
        streakCard.add(Kit.text(c, "🔥 ${s.streak} hari", 18f, true, R.color.fq_amber))
        streakCard.add(Kit.muted(c, "Streak belajar", 12f), 2)
        stats.add(xpCard, width = 0, weight = 1f)
        stats.add(streakCard, start = 12, width = 0, weight = 1f)
        body.add(stats, 12)

        val target = Kit.card(c)
        val tRow = LinearLayout(c)
        tRow.add(Kit.text(c, "Target harian", 15f, true), width = 0, weight = 1f)
        tRow.add(Kit.muted(c, "${s.todayActivities} dari ${s.target} aktivitas", 12f), width = ViewGroup.LayoutParams.WRAP_CONTENT)
        target.add(tRow)
        target.add(Kit.muted(c, "Selesaikan ${s.target} aktivitas belajar", 12f), 4)
        target.add(Kit.progress(c, if (s.target == 0) 0 else s.todayActivities * 100 / s.target), 10, height = Kit.dp(c, 8))
        body.add(target, 12)

        body.add(Kit.h2(c, "Pilih aktivitas"), 24)
        val row1 = LinearLayout(c)
        row1.add(tile("Belajar", "Pilih kelas dan materi", R.color.fq_tile_teal) { nav.push(ClassPickerFragment()) }, width = 0, weight = 1f)
        row1.add(tile("Latihan", "Asah pemahaman", R.color.fq_tile_purple) { nav.push(PracticeHubFragment()) }, start = 12, width = 0, weight = 1f)
        body.add(row1, 12)
        val row2 = LinearLayout(c)
        row2.add(tile("Progres", "Lihat perkembangan", R.color.fq_tile_blue) { nav.push(ProgressFragment()) }, width = 0, weight = 1f)
        row2.add(tile("Pencapaian", "Badge dan level", R.color.fq_tile_amber) { nav.push(AchievementsFragment()) }, start = 12, width = 0, weight = 1f)
        body.add(row2, 12)

        // Lanjutkan belajar
        val last = ContentRepo.unit(app.prefs.lastUnitId)
        val chapter = last?.let { ContentRepo.chapter(it.chapterId) }
            ?: ContentRepo.grade(app.prefs.grade)?.chapters?.firstOrNull()
        if (chapter != null) {
            val done = doneUnits(chapter, progress)
            val cont = Kit.card(c)
            cont.add(Kit.text(c, "LANJUTKAN BELAJAR", 11f, true, R.color.fq_button))
            cont.add(Kit.muted(c, "Kelas ${chapter.gradeId} · Bab ${chapter.no}", 12f), 6)
            val r = LinearLayout(c)
            r.gravity = Gravity.CENTER_VERTICAL
            val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            col.add(Kit.text(c, chapter.title, 16f, true))
            col.add(Kit.muted(c, "$done dari ${chapter.units.size} unit selesai", 12f), 2)
            r.add(col, width = 0, weight = 1f)
            r.add(Kit.button(c, "Lanjutkan") { nav.push(ChapterDetailFragment().withArgs("chapter" to chapter.id)) }, start = 8, width = ViewGroup.LayoutParams.WRAP_CONTENT)
            cont.add(r, 4)
            body.add(cont, 16)
        }

        body.add(Kit.rowCard(c, "Profil dan pengaturan", "Data profil, target, tema") { nav.push(ProfileFragment()) }, 12)
    }

    private fun tile(title: String, sub: String, fill: Int, onClick: () -> Unit): LinearLayout {
        val c = requireContext()
        val t = Kit.card(c, fill, 16, 16, null, onClick)
        t.add(Kit.text(c, title, 16f, true))
        t.add(Kit.muted(c, sub, 12f), 4)
        t.minimumHeight = Kit.dp(c, 84)
        return t
    }
}
