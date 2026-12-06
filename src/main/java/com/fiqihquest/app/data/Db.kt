package com.fiqihquest.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

/** Status/penguasaan per unit. Kunci khusus: "ch:<idBab>" untuk evaluasi bab, "sim:<id>" untuk simulasi. */
@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val unitId: String,
    val status: Int,        // 1 = sedang dipelajari, 2 = selesai
    val bestScore: Int,     // nilai terbaik (mastery)
    val xpAwarded: Int,     // XP yang sudah diberikan (mencegah XP ganda)
    val attempts: Int,
    val updatedAt: Long
)

@Entity(tableName = "attempt")
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetId: String,
    val kind: String,       // unit | chapter | sim
    val score: Int,
    val correct: Int,
    val total: Int,
    val createdAt: Long
)

@Entity(
    tableName = "attempt_answer",
    foreignKeys = [ForeignKey(
        entity = AttemptEntity::class,
        parentColumns = ["id"],
        childColumns = ["attemptId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("attemptId")]
)
data class AttemptAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val attemptId: Long,
    val questionId: String,
    val chosenIndex: Int,
    val isCorrect: Boolean
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val epochDay: Long,
    val xp: Int,
    val activities: Int
)

@Entity(tableName = "student_achievement")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAt: Long
)

@Dao
interface AppDao {
    @Query("SELECT * FROM progress")
    suspend fun allProgress(): List<ProgressEntity>

    @Query("SELECT * FROM progress WHERE unitId = :id")
    suspend fun progress(id: String): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(p: ProgressEntity)

    @Insert
    suspend fun insertAttempt(a: AttemptEntity): Long

    @Insert
    suspend fun insertAnswers(list: List<AttemptAnswerEntity>)

    @Query("SELECT COUNT(*) FROM attempt")
    suspend fun attemptCount(): Int

    @Query("SELECT AVG(score) FROM attempt WHERE kind != 'sim'")
    suspend fun avgScore(): Double?

    @Query("SELECT MAX(score) FROM attempt WHERE kind != 'sim'")
    suspend fun maxScore(): Int?

    @Query("SELECT * FROM daily_activity")
    suspend fun allDaily(): List<DailyActivityEntity>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :d")
    suspend fun daily(d: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDaily(d: DailyActivityEntity)

    @Query("SELECT SUM(xp) FROM daily_activity")
    suspend fun totalXp(): Int?

    @Query("SELECT * FROM student_achievement")
    suspend fun allAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(a: AchievementEntity)
}

@Database(
    entities = [
        ProgressEntity::class, AttemptEntity::class, AttemptAnswerEntity::class,
        DailyActivityEntity::class, AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(ctx: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                ctx.applicationContext, AppDatabase::class.java, "fiqih_quest.db"
            ).build().also { instance = it }
        }
    }
}
