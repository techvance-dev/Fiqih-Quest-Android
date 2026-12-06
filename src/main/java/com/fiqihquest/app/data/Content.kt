package com.fiqihquest.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Question(
    val id: String,
    val text: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String
)

data class LessonUnit(
    val id: String,
    val chapterId: String,
    val title: String,
    val objective: String,
    val body: String,
    val summary: String,
    val source: String,
    val reviewStatus: String,
    val questions: List<Question>
)

data class Chapter(
    val id: String,
    val gradeId: String,
    val semester: Int,
    val no: Int,
    val title: String,
    val units: List<LessonUnit>
)

data class Grade(
    val id: String,
    val title: String,
    val subtitle: String,
    val chapters: List<Chapter>
) {
    val semesters: List<Int> get() = chapters.map { it.semester }.distinct().sorted()
}

data class Simulation(
    val id: String,
    val title: String,
    val intro: String,
    val steps: List<String>,
    val explanation: String,
    val reviewStatus: String
)

/** Memuat konten pembelajaran dari assets/content.json. Konten dipisah dari logika aplikasi. */
object ContentRepo {
    var grades: List<Grade> = emptyList()
        private set
    var simulations: List<Simulation> = emptyList()
        private set
    private var chapterIndex: Map<String, Chapter> = emptyMap()
    private var unitIndex: Map<String, LessonUnit> = emptyMap()

    fun load(ctx: Context) {
        val text = ctx.assets.open("content.json").bufferedReader().use { it.readText() }
        val root = JSONObject(text)
        grades = root.getJSONArray("grades").objects().map { parseGrade(it) }
        simulations = root.optJSONArray("simulations")?.objects()?.map { parseSim(it) } ?: emptyList()
        chapterIndex = grades.flatMap { it.chapters }.associateBy { it.id }
        unitIndex = chapterIndex.values.flatMap { it.units }.associateBy { it.id }
    }

    fun grade(id: String): Grade? = grades.firstOrNull { it.id == id }
    fun chapter(id: String): Chapter? = chapterIndex[id]
    fun unit(id: String): LessonUnit? = unitIndex[id]
    fun simulation(id: String): Simulation? = simulations.firstOrNull { it.id == id }
    fun allChapters(): List<Chapter> = grades.flatMap { it.chapters }
    fun allUnitIds(): Set<String> = unitIndex.keys

    private fun parseGrade(g: JSONObject): Grade {
        val gid = g.getString("id")
        val chapters = g.getJSONArray("chapters").objects().map { c ->
            val cid = c.getString("id")
            val units = c.getJSONArray("units").objects().map { u ->
                val questions = u.optJSONArray("questions")?.objects()?.map { q ->
                    Question(
                        q.getString("id"),
                        q.getString("text"),
                        q.getJSONArray("options").strings(),
                        q.getInt("answer"),
                        q.optString("explanation")
                    )
                } ?: emptyList()
                LessonUnit(
                    u.getString("id"), cid, u.getString("title"),
                    u.optString("objective"), u.optString("body"), u.optString("summary"),
                    u.optString("source"), u.optString("review_status", "draft"), questions
                )
            }
            Chapter(cid, gid, c.getInt("semester"), c.getInt("no"), c.getString("title"), units)
        }
        return Grade(gid, g.getString("title"), g.getString("subtitle"), chapters)
    }

    private fun parseSim(s: JSONObject) = Simulation(
        s.getString("id"), s.getString("title"), s.optString("intro"),
        s.getJSONArray("steps").strings(), s.optString("explanation"),
        s.optString("review_status", "draft")
    )
}

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
private fun JSONArray.strings(): List<String> = (0 until length()).map { getString(it) }
