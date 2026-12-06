package com.fiqihquest.app.ui

import android.view.Gravity
import android.widget.LinearLayout
import com.fiqihquest.app.R
import com.fiqihquest.app.data.Badges
import com.fiqihquest.app.data.Summary

class AchievementsFragment : ScreenFragment() {
    private var summary: Summary? = null
    private var unlocked: Set<String> = emptySet()

    override fun caption() = "Koleksi pencapaian"

    override suspend fun load() {
        summary = app.store.summary()
        unlocked = app.store.unlockedBadgeIds()
    }

    override fun build(body: LinearLayout) {
        val c = requireContext()
        val s = summary ?: return
        val lv = s.level

        val hero = Kit.card(c, R.color.fq_hero, 20, 20, null)
        hero.add(Kit.text(c, "LEVEL ${lv.level}", 11f, true, R.color.fq_on_hero_muted))
        hero.add(Kit.text(c, lv.name, 22f, true, R.color.fq_on_hero), 4)
        val next = lv.nextXp
        if (next != null) {
            hero.add(Kit.text(c, "${lv.xp} / $next XP menuju level berikutnya", 13f, false, R.color.fq_on_hero_muted), 6)
            hero.add(Kit.progress(c, lv.xp * 100 / next), 12, height = Kit.dp(c, 8))
        } else {
            hero.add(Kit.text(c, "${lv.xp} XP · level tertinggi", 13f, false, R.color.fq_on_hero_muted), 6)
        }
        body.add(hero, 12)

        body.add(Kit.h2(c, "Badge kamu"), 24)
        Badges.all.chunked(2).forEach { pair ->
            val row = LinearLayout(c)
            pair.forEachIndexed { i, b ->
                val has = b.id in unlocked
                val card = Kit.card(c)
                card.gravity = Gravity.START
                card.alpha = if (has) 1f else 0.55f
                card.add(Kit.text(c, "✦", 26f, true, if (has) b.color else R.color.fq_muted))
                card.add(Kit.text(c, b.title, 15f, true), 8)
                card.add(Kit.muted(c, b.desc, 12f), 2)
                card.add(Kit.text(c, if (has) "Didapatkan ✓" else "Terkunci", 11f, true, if (has) R.color.fq_success else R.color.fq_muted), 8)
                row.add(card, start = if (i == 0) 0 else 12, width = 0, weight = 1f)
            }
            body.add(row, 12)
        }
    }
}
