package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    val offlineSaved: Boolean = false,
    val lastOpenedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "formula_bookmarks")
data class FormulaBookmarkEntity(
    @PrimaryKey val formulaId: String,
    val titleEn: String,
    val titleUr: String,
    val expression: String,
    val unitsNote: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeTitle: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val percentage: Double,
    val weakTopicsCsv: String,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "maintenance_records")
data class MaintenanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: String,
    val systemName: String,
    val frequency: String,
    val status: String, // OK, ACTION_REQUIRED, PENDING
    val note: String,
    val inspectorName: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "specific_gravity_logs")
data class SpecificGravityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cellNumber: Int,
    val measuredSg: Double,
    val tempCelsius: Double,
    val correctedSg: Double,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface GridDao {
    @Query("SELECT * FROM lesson_progress ORDER BY lastOpenedAt DESC")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Query("SELECT * FROM formula_bookmarks ORDER BY savedAt DESC")
    fun observeFormulaBookmarks(): Flow<List<FormulaBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFormulaBookmark(entity: FormulaBookmarkEntity)

    @Query("DELETE FROM formula_bookmarks WHERE formulaId = :formulaId")
    suspend fun deleteFormulaBookmark(formulaId: String)

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert
    suspend fun insertQuizAttempt(entity: QuizAttemptEntity)

    @Query("SELECT * FROM maintenance_records ORDER BY timestamp DESC")
    fun observeMaintenanceRecords(): Flow<List<MaintenanceRecordEntity>>

    @Insert
    suspend fun insertMaintenanceRecord(entity: MaintenanceRecordEntity)

    @Query("DELETE FROM maintenance_records WHERE id = :id")
    suspend fun deleteMaintenanceRecord(id: Long)

    @Query("SELECT * FROM specific_gravity_logs ORDER BY cellNumber ASC, timestamp DESC")
    fun observeSpecificGravityLogs(): Flow<List<SpecificGravityLogEntity>>

    @Insert
    suspend fun insertSpecificGravityLog(entity: SpecificGravityLogEntity)

    @Query("DELETE FROM specific_gravity_logs WHERE id = :id")
    suspend fun deleteSpecificGravityLog(id: Long)
}

@Database(
    entities = [
        LessonProgressEntity::class,
        FormulaBookmarkEntity::class,
        QuizAttemptEntity::class,
        MaintenanceRecordEntity::class,
        SpecificGravityLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gridDao(): GridDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "power_grid_master_pro.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
