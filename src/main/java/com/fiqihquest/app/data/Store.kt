package com.fiqihquest.app.data

import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToInt

data class Item(val q: Question, val chosen: Int) {
    val ok: Boolean get() = chosen == q.answerIndex
}

data class ResultRow(val ok: Boolean, val title: String, val detail: String)

data class AttemptResult(
    val kind: String,
    val targetId: String,
    val title: String,
    val score: Int,
    val correct: Int,
    val total: Int,
    val xpGained: Int,
    val newBadges: List<Badge>,
    val rows: List<ResultRow>
)

data class Summary(
    val totalXp: Int,
    val level: LevelInfo,
    val streak: Int,
    val todayActivities: Int,
    val target: Int
)

/** Semua penyimpanan dan perhitungan progres/gamifikasi (lokal, tanpa internet). */
class Store(private val db: AppDatabase, private val prefs: Prefs) {
    private val dao = db.dao()

    /** Hari ke-N sejak epoch menurut zona waktu perangkat. */
    fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    suspend fun progressMap(): Map<String, ProgressEntity> = dao.allProgress().associateBy { it.unitId }
    suspend fun attemptCount(): Int = dao.attemptCount()
    suspend fun avgScore(): Int? = dao.avgScore()?.roundToInt()
    suspend fun unlockedBadgeIds(): Set<String> = dao.allAchievements().map { it.achievementId }.toSet()

    suspend fun summary(): Summary {
        val xp = dao.totalXp() ?: 0
        val t = dao.daily(today())
        return Summary(xp, Rules.level(xp), streak(), t?.activities ?: 0, prefs.dailyTarget)
    }

    suspend fun streak(): Int {
        val days = dao.allDaily().filter { it.activities > 0 }.map { it.epochDay }.toSet()
        var d = today()
        if (d !in days) d -= 1
        var n = 0
        while (d in days) { n++; d-- }
        return n
    }

    suspend fun openUnit(unitId: String) {
        prefs.lastUnitId = unitId
        if (dao.progress(unitId) == null) {
            dao.upsertProgress(ProgressEntity(unitId, 1, 0, 0, 0, System.currentTimeMillis()))
        }
    }

    /** Untuk unit yang belum punya soal: tandai selesai dibaca. Mengembalikan XP yang didapat. */
    suspend fun completeUnit(unitId: String): Int = db.withTransaction {
        val old = dao.progress(unitId)
        val gained = if ((old?.xpAwarded ?: 0) == 0) Rules.READ_XP else 0
        dao.upsertProgress(
            ProgressEntity(
                unitId, 2, old?.bestScore ?: 0, (old?.xpAwarded ?: 0) + gained,
                old?.attempts ?: 0, System.currentTimeMillis()
            )
        )
        if (gained > 0) addDaily(gained)
        evaluateBadges()
        gained
    }

    suspend fun recordAttempt(kind: String, targetId: String, title: String, items: List<Item>): AttemptResult =
        db.withTransaction {
            val total = items.size
            val correct = items.count { it.ok }
            val score = if (total == 0) 0 else correct * 100 / total
            val attemptId = dao.insertAttempt(
                AttemptEntity(0, targetId, kind, score, correct, total, System.currentTimeMillis())
            )
            dao.insertAnswers(items.map { AttemptAnswerEntity(0, attemptId, it.q.id, it.chosen, it.ok) })
            val key = if (kind == "chapter") "ch:$targetId" else targetId
            val xp = award(key, score, Rules.xpForScore(score))
            addDaily(xp)
            val badges = evaluateBadges()
            AttemptResult(
                kind, targetId, title, score, correct, total, xp, badges,
                items.map { ResultRow(it.ok, it.q.text, detailFor(it)) }
            )
        }

    /** order = daftar indeks langkah (menurut urutan asli) sesuai pilihan siswa. */
    suspend fun recordSimulation(sim: Simulation, order: List<Int>): AttemptResult =
        db.withTransaction {
            val total = sim.steps.size
            val correct = order.withIndex().count { (pos, step) -> pos == step }
            val score = if (total == 0) 0 else correct * 100 / total
            dao.insertAttempt(AttemptEntity(0, sim.id, "sim", score, correct, total, System.currentTimeMillis()))
            val xp = award("sim:${sim.id}", score, if (score >= Rules.PASS_SCORE) Rules.SIM_XP else 0)
            addDaily(xp)
            val badges = evaluateBadges()
            val rows = sim.steps.indices.map { pos ->
                val chosen = order.getOrNull(pos) ?: -1
                ResultRow(
                    chosen == pos,
                    "${pos + 1}. ${sim.steps[pos]}",
                    "Urutanmu: ${sim.steps.getOrNull(chosen) ?: "-"}" +
                        if (sim.explanation.isNotBlank() && pos == sim.steps.lastIndex) "\n${sim.explanation}" else ""
                )
            }
            AttemptResult("sim", sim.id, sim.title, score, correct, total, xp, badges, rows)
        }

    suspend fun resetAll() {
        withContext(Dispatchers.IO) { db.clearAllTables() }
        prefs.clear()
    }

    // ---- internal ----

    private fun detailFor(i: Item): String {
        val sb = StringBuilder()
        sb.append("Jawabanmu: ").append(i.q.options.getOrNull(i.chosen) ?: "-")
        sb.append("\nJawaban benar: ").append(i.q.options.getOrNull(i.q.answerIndex) ?: "-")
        if (i.q.explanation.isNotBlank()) sb.append("\n").append(i.q.explanation)
        return sb.toString()
    }

    /** XP hanya bertambah bila melampaui XP tertinggi yang pernah didapat dari kunci ini (tanpa XP ganda). */
    private suspend fun award(key: String, score: Int, xpTarget: Int): Int {
        val old = dao.progress(key)
        val oldXp = old?.xpAwarded ?: 0
        val newXp = max(oldXp, xpTarget)
        val best = max(old?.bestScore ?: 0, score)
        val status = if (best >= Rules.PASS_SCORE) 2 else 1
        dao.upsertProgress(ProgressEntity(key, status, best, newXp, (old?.attempts ?: 0) + 1, System.currentTimeMillis()))
        return newXp - oldXp
    }

    private suspend fun addDaily(xp: Int) {
        val d = today()
        val cur = dao.daily(d)
        dao.upsertDaily(DailyActivityEntity(d, (cur?.xp ?: 0) + xp, (cur?.activities ?: 0) + 1))
    }

    private suspend fun evaluateBadges(): List<Badge> {
        val have = dao.allAchievements().map { it.achievementId }.toSet()
        val prog = dao.allProgress()
        val unitIds = ContentRepo.allUnitIds()
        val unlocked = mutableListOf<Badge>()
        fun check(id: String, cond: Boolean) { if (cond && id !in have) unlocked += Badges.byId(id) }

        val done = prog.filter { it.unitId in unitIds && it.status == 2 }.map { it.unitId }.toSet()
        val chaptersDone = ContentRepo.allChapters().count { ch -> ch.units.isNotEmpty() && ch.units.all { it.id in done } }
        check("start", done.isNotEmpty())
        check("steady", streak() >= 3)
        check("careful", (dao.maxScore() ?: 0) >= 90)
        check("explorer", chaptersDone >= 2)
        val now = System.currentTimeMillis()
        unlocked.forEach { dao.insertAchievement(AchievementEntity(it.id, now)) }
        return unlocked
    }
}
