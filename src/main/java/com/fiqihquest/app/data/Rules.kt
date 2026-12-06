package com.fiqihquest.app.data

import androidx.annotation.ColorRes
import com.fiqihquest.app.R

/** Aturan gamifikasi. XP = aktivitas; mastery (nilai terbaik) dipisahkan dari XP. */
object Rules {
    const val PASS_SCORE = 70      // nilai minimal agar unit dianggap selesai
    const val READ_XP = 10         // XP untuk unit tanpa soal yang ditandai selesai
    const val SIM_XP = 15          // XP simulasi (sekali, bila nilai >= PASS_SCORE)

    private val thresholds = listOf(0, 100, 200, 400, 700, 1100, 1600, 2200)
    private val names = listOf(
        "Pemula", "Pelajar", "Penjelajah Ilmu", "Penuntut Ilmu",
        "Pengamal Ilmu", "Ahli Fiqih Muda", "Penjaga Ilmu", "Teladan Ilmu"
    )

    /** XP latihan: 10 untuk menyelesaikan + sampai 20 tambahan sesuai nilai. */
    fun xpForScore(score: Int): Int = 10 + score * 20 / 100

    fun level(xp: Int): LevelInfo {
        var lv = 0
        for (i in thresholds.indices) if (xp >= thresholds[i]) lv = i
        val next = thresholds.getOrNull(lv + 1)
        return LevelInfo(lv + 1, names[lv], xp, next)
    }
}

data class LevelInfo(val level: Int, val name: String, val xp: Int, val nextXp: Int?)

data class Badge(
    val id: String,
    val title: String,
    val desc: String,
    @ColorRes val color: Int
)

object Badges {
    val all = listOf(
        Badge("start", "Mulai Belajar", "Menyelesaikan pelajaran pertama", R.color.fq_primary),
        Badge("steady", "Konsisten", "Belajar 3 hari berturut-turut", R.color.fq_secondary),
        Badge("careful", "Teliti", "Mendapat nilai 90 atau lebih", R.color.fq_amber),
        Badge("explorer", "Penjelajah", "Menyelesaikan 2 bab", R.color.fq_blue)
    )

    fun byId(id: String): Badge = all.first { it.id == id }
}
