package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.local.FormulaBookmarkEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SpecificGravityLogEntity
import com.example.data.local.UserSettings
import com.example.data.model.FormulaRef
import com.example.data.model.LanguageMode
import com.example.data.model.McqQuestion
import com.example.data.model.McqTopic
import com.example.data.model.UiSearchResult
import com.example.data.repository.GridRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GridViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val prefs = AppPreferences(application)
    val repo = GridRepository(db.gridDao(), prefs)

    val userSettings: StateFlow<UserSettings> = repo.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val lessonProgress: StateFlow<List<LessonProgressEntity>> = repo.lessonProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val formulaBookmarks: StateFlow<List<FormulaBookmarkEntity>> = repo.formulaBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = repo.quizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val maintenanceRecords: StateFlow<List<MaintenanceRecordEntity>> = repo.maintenanceRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val specificGravityLogs: StateFlow<List<SpecificGravityLogEntity>> = repo.specificGravityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun search(query: String): List<UiSearchResult> = repo.searchAll(query)
    fun buildQuiz(topic: McqTopic?, count: Int): List<McqQuestion> = repo.buildQuiz(topic, count)

    fun markLessonOpened(id: String) = viewModelScope.launch { repo.markLessonOpened(id) }
    fun toggleLessonCompleted(id: String) = viewModelScope.launch { repo.toggleLessonCompleted(id) }
    fun toggleLessonBookmark(id: String) = viewModelScope.launch { repo.toggleLessonBookmark(id) }
    fun toggleLessonOffline(id: String) = viewModelScope.launch { repo.toggleLessonOffline(id) }

    fun toggleFormulaBookmark(formula: FormulaRef, saved: Boolean) = viewModelScope.launch {
        repo.toggleFormulaBookmark(formula, saved)
    }

    fun saveQuizAttempt(attempt: QuizAttemptEntity) = viewModelScope.launch { repo.saveQuizAttempt(attempt) }
    fun saveMaintenanceRecord(rec: MaintenanceRecordEntity) = viewModelScope.launch { repo.saveMaintenanceRecord(rec) }
    fun deleteMaintenanceRecord(id: Long) = viewModelScope.launch { repo.deleteMaintenanceRecord(id) }
    fun saveSpecificGravityLog(log: SpecificGravityLogEntity) = viewModelScope.launch { repo.saveSpecificGravityLog(log) }
    fun deleteSpecificGravityLog(id: Long) = viewModelScope.launch { repo.deleteSpecificGravityLog(id) }

    fun setDarkMode(v: Boolean) = viewModelScope.launch { repo.setDarkMode(v) }
    fun setLanguageMode(m: LanguageMode) = viewModelScope.launch { repo.setLanguageMode(m) }
    fun setFontScale(s: Float) = viewModelScope.launch { repo.setFontScale(s) }
    fun setLightweight3D(v: Boolean) = viewModelScope.launch { repo.setLightweight3D(v) }
}
