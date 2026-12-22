package com.example.data.repository

import com.example.data.content.CableAndRatingsCatalog
import com.example.data.content.GridLessonsCatalog
import com.example.data.content.MaintenanceAndFormulasCatalog
import com.example.data.content.McqBankCatalog
import com.example.data.content.SwitchyardAndEquipmentCatalog
import com.example.data.content.SystemsAndSpecialtyCatalog
import com.example.data.content.TransformerAndTestingCatalog
import com.example.data.local.AppPreferences
import com.example.data.local.FormulaBookmarkEntity
import com.example.data.local.GridDao
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SpecificGravityLogEntity
import com.example.data.local.UserSettings
import com.example.data.model.AcademyCategory
import com.example.data.model.EquipmentChapter
import com.example.data.model.FormulaRef
import com.example.data.model.LanguageMode
import com.example.data.model.Lesson
import com.example.data.model.MaintenanceChecklistItem
import com.example.data.model.McqQuestion
import com.example.data.model.McqTopic
import com.example.data.model.SpecificGravityRow
import com.example.data.model.TransformerTestItem
import com.example.data.model.UiSearchResult
import kotlinx.coroutines.flow.Flow

class GridRepository(
    private val dao: GridDao,
    private val preferences: AppPreferences
) {
    // Bundled offline content
    val allLessons: List<Lesson> by lazy {
        (GridLessonsCatalog.gridLessons +
            TransformerAndTestingCatalog.transformerLessons +
            SystemsAndSpecialtyCatalog.specialtyLessons +
            CableAndRatingsCatalog.advancedLessons)
            .sortedWith(compareBy({ it.level }, { it.code }))
    }

    val cable11kVSpecs = CableAndRatingsCatalog.cable11kVSpecs
    val breakerRatingsTable = CableAndRatingsCatalog.breakerRatingsTable
    val transformerTests: List<TransformerTestItem> = TransformerAndTestingCatalog.transformerTests
    val switchyardEquipment: List<EquipmentChapter> = SwitchyardAndEquipmentCatalog.switchyardEquipment
    val sf6Tests: List<Pair<String, String>> = SwitchyardAndEquipmentCatalog.sf6Tests
    val sgReferenceTable: List<SpecificGravityRow> = SystemsAndSpecialtyCatalog.specificGravityReferenceTable
    val formulaLibrary: List<FormulaRef> = MaintenanceAndFormulasCatalog.formulaLibrary
    val maintenanceChecklists: List<MaintenanceChecklistItem> = MaintenanceAndFormulasCatalog.maintenanceChecklists
    val allMcqs: List<McqQuestion> get() = McqBankCatalog.allQuestions

    // Reactive Room Flows
    val lessonProgress: Flow<List<LessonProgressEntity>> = dao.observeLessonProgress()
    val formulaBookmarks: Flow<List<FormulaBookmarkEntity>> = dao.observeFormulaBookmarks()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val maintenanceRecords: Flow<List<MaintenanceRecordEntity>> = dao.observeMaintenanceRecords()
    val specificGravityLogs: Flow<List<SpecificGravityLogEntity>> = dao.observeSpecificGravityLogs()
    val userSettings: Flow<UserSettings> = preferences.settingsFlow

    fun lessonsByCategory(category: AcademyCategory): List<Lesson> =
        allLessons.filter { it.category == category }

    fun lessonById(id: String): Lesson? = allLessons.find { it.id == id }
    fun equipmentById(id: String): EquipmentChapter? = switchyardEquipment.find { it.id == id }
    fun testById(id: String): TransformerTestItem? = transformerTests.find { it.id == id }

    fun buildQuiz(topic: McqTopic?, count: Int): List<McqQuestion> =
        McqBankCatalog.buildExamQuestions(topic, count)

    fun searchAll(query: String): List<UiSearchResult> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val results = mutableListOf<UiSearchResult>()
        allLessons.forEach { l ->
            if (l.titleEn.lowercase().contains(q) || l.titleUr.contains(q) ||
                l.subtitleEn.lowercase().contains(q) || l.definitionEn.lowercase().contains(q) ||
                l.category.titleEn.lowercase().contains(q) || l.code.lowercase().contains(q)
            ) results += UiSearchResult.LessonMatch(l)
        }
        switchyardEquipment.forEach { e ->
            if (e.nameEn.lowercase().contains(q) || e.nameUr.contains(q) ||
                e.tag.lowercase().contains(q) || e.definitionEn.lowercase().contains(q)
            ) results += UiSearchResult.EquipmentMatch(e)
        }
        transformerTests.forEach { t ->
            if (t.nameEn.lowercase().contains(q) || t.nameUr.contains(q) ||
                t.code.lowercase().contains(q) || t.purposeEn.lowercase().contains(q)
            ) results += UiSearchResult.TestMatch(t)
        }
        formulaLibrary.forEach { f ->
            if (f.titleEn.lowercase().contains(q) || f.titleUr.contains(q) ||
                f.expression.lowercase().contains(q) || f.category.lowercase().contains(q)
            ) results += UiSearchResult.FormulaMatch(f)
        }
        return results
    }

    // Mutations
    suspend fun markLessonOpened(lessonId: String) {
        val existing = dao.getLessonProgress(lessonId)
        dao.upsertLessonProgress(
            (existing ?: LessonProgressEntity(lessonId = lessonId)).copy(
                lastOpenedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleLessonCompleted(lessonId: String) {
        val existing = dao.getLessonProgress(lessonId)
        val current = existing ?: LessonProgressEntity(lessonId = lessonId)
        dao.upsertLessonProgress(current.copy(completed = !current.completed, lastOpenedAt = System.currentTimeMillis()))
    }

    suspend fun toggleLessonBookmark(lessonId: String) {
        val existing = dao.getLessonProgress(lessonId)
        val current = existing ?: LessonProgressEntity(lessonId = lessonId)
        dao.upsertLessonProgress(current.copy(bookmarked = !current.bookmarked, lastOpenedAt = System.currentTimeMillis()))
    }

    suspend fun toggleLessonOffline(lessonId: String) {
        val existing = dao.getLessonProgress(lessonId)
        val current = existing ?: LessonProgressEntity(lessonId = lessonId)
        dao.upsertLessonProgress(current.copy(offlineSaved = !current.offlineSaved, lastOpenedAt = System.currentTimeMillis()))
    }

    suspend fun toggleFormulaBookmark(formula: FormulaRef, isBookmarked: Boolean) {
        if (isBookmarked) {
            dao.deleteFormulaBookmark(formula.id)
        } else {
            dao.upsertFormulaBookmark(
                FormulaBookmarkEntity(
                    formulaId = formula.id,
                    titleEn = formula.titleEn,
                    titleUr = formula.titleUr,
                    expression = formula.expression,
                    unitsNote = formula.unitsNote
                )
            )
        }
    }

    suspend fun saveQuizAttempt(attempt: QuizAttemptEntity) = dao.insertQuizAttempt(attempt)
    suspend fun saveMaintenanceRecord(record: MaintenanceRecordEntity) = dao.insertMaintenanceRecord(record)
    suspend fun deleteMaintenanceRecord(id: Long) = dao.deleteMaintenanceRecord(id)
    suspend fun saveSpecificGravityLog(log: SpecificGravityLogEntity) = dao.insertSpecificGravityLog(log)
    suspend fun deleteSpecificGravityLog(id: Long) = dao.deleteSpecificGravityLog(id)

    suspend fun setDarkMode(enabled: Boolean) = preferences.setDarkMode(enabled)
    suspend fun setLanguageMode(mode: LanguageMode) = preferences.setLanguageMode(mode)
    suspend fun setFontScale(scale: Float) = preferences.setFontScale(scale)
    suspend fun setLightweight3D(enabled: Boolean) = preferences.setLightweight3D(enabled)
}
