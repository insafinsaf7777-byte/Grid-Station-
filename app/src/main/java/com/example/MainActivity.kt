package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UiSearchResult
import com.example.ui.BrandedSplashOverlay
import com.example.ui.GridViewModel
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.BookmarksOfflineScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EquipmentDetailScreen
import com.example.ui.screens.ExamAcademyScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SimulatorHubScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.TransformerTestDetailScreen
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.PowerGridTheme
import kotlinx.coroutines.delay

private sealed interface AppOverlay {
    data object None : AppOverlay
    data class LessonView(val lessonId: String) : AppOverlay
    data class EquipmentView(val equipmentId: String) : AppOverlay
    data class TestView(val testId: String) : AppOverlay
    data object Search : AppOverlay
    data object Bookmarks : AppOverlay
    data object Settings : AppOverlay
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    private val vm: GridViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by vm.userSettings.collectAsStateWithLifecycle()
            PowerGridTheme(
                darkTheme = settings.darkMode,
                fontScale = settings.fontScale,
                languageMode = settings.languageMode
            ) {
                PowerGridApp(vm)
            }
        }
    }
}

@Composable
private fun PowerGridApp(vm: GridViewModel) {
    val settings by vm.userSettings.collectAsStateWithLifecycle()
    val progressList by vm.lessonProgress.collectAsStateWithLifecycle()
    val formulaBookmarks by vm.formulaBookmarks.collectAsStateWithLifecycle()
    val quizAttempts by vm.quizAttempts.collectAsStateWithLifecycle()
    val maintenanceRecords by vm.maintenanceRecords.collectAsStateWithLifecycle()
    val sgLogs by vm.specificGravityLogs.collectAsStateWithLifecycle()

    val progressMap = remember(progressList) { progressList.associateBy { it.lessonId } }
    val bookmarkedFormulaIds = remember(formulaBookmarks) { formulaBookmarks.map { it.formulaId }.toSet() }

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(950)
        showSplash = false
    }

    var currentTab by remember { mutableIntStateOf(0) }
    var academyTab by remember { mutableIntStateOf(0) }
    var simMode by remember { mutableIntStateOf(0) }
    var toolsTab by remember { mutableIntStateOf(0) }
    var overlay by remember { mutableStateOf<AppOverlay>(AppOverlay.None) }

    val tabs = remember {
        listOf(
            NavTab("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTab("Academy", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_academy"),
            NavTab("3D & SLD", Icons.Filled.ViewInAr, Icons.Outlined.ViewInAr, "nav_sim"),
            NavTab("Tools", Icons.Filled.Build, Icons.Outlined.Build, "nav_tools"),
            NavTab("Exams", Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_exams")
        )
    }

    fun openLesson(id: String) {
        vm.markLessonOpened(id)
        overlay = AppOverlay.LessonView(id)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val currentOverlay = overlay
        when (currentOverlay) {
            is AppOverlay.LessonView -> {
                val lesson = vm.repo.lessonById(currentOverlay.lessonId)
                if (lesson != null) {
                    LessonDetailScreen(
                        lesson = lesson,
                        progress = progressMap[lesson.id],
                        languageMode = settings.languageMode,
                        onBack = { overlay = AppOverlay.None },
                        onToggleComplete = { vm.toggleLessonCompleted(lesson.id) },
                        onToggleBookmark = { vm.toggleLessonBookmark(lesson.id) },
                        onToggleOffline = { vm.toggleLessonOffline(lesson.id) }
                    )
                } else overlay = AppOverlay.None
            }
            is AppOverlay.EquipmentView -> {
                val eq = vm.repo.equipmentById(currentOverlay.equipmentId)
                if (eq != null) {
                    EquipmentDetailScreen(
                        equipment = eq,
                        languageMode = settings.languageMode,
                        onBack = { overlay = AppOverlay.None }
                    )
                } else overlay = AppOverlay.None
            }
            is AppOverlay.TestView -> {
                val t = vm.repo.testById(currentOverlay.testId)
                if (t != null) {
                    TransformerTestDetailScreen(
                        test = t,
                        languageMode = settings.languageMode,
                        onBack = { overlay = AppOverlay.None }
                    )
                } else overlay = AppOverlay.None
            }
            AppOverlay.Search -> {
                GlobalSearchScreen(
                    onSearch = vm::search,
                    onBack = { overlay = AppOverlay.None },
                    onSelectResult = { res ->
                        overlay = when (res) {
                            is UiSearchResult.LessonMatch -> {
                                vm.markLessonOpened(res.lesson.id)
                                AppOverlay.LessonView(res.lesson.id)
                            }
                            is UiSearchResult.EquipmentMatch -> AppOverlay.EquipmentView(res.item.id)
                            is UiSearchResult.TestMatch -> AppOverlay.TestView(res.test.id)
                            is UiSearchResult.FormulaMatch -> {
                                toolsTab = 3; currentTab = 3
                                AppOverlay.None
                            }
                        }
                    }
                )
            }
            AppOverlay.Bookmarks -> {
                BookmarksOfflineScreen(
                    lessons = vm.repo.allLessons,
                    progressList = progressList,
                    formulaBookmarks = formulaBookmarks,
                    onOpenLesson = ::openLesson,
                    onBack = { overlay = AppOverlay.None }
                )
            }
            AppOverlay.Settings -> {
                SettingsScreen(
                    settings = settings,
                    onDarkMode = vm::setDarkMode,
                    onLanguage = vm::setLanguageMode,
                    onFontScale = vm::setFontScale,
                    onLightweight3D = vm::setLightweight3D,
                    onBack = { overlay = AppOverlay.None }
                )
            }
            AppOverlay.None -> {
                val accents = LocalGridAccents.current
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    val contentBody: @Composable (Modifier) -> Unit = { mod ->
                        Box(modifier = mod) {
                            when (currentTab) {
                                0 -> DashboardScreen(
                                    completedCount = progressList.count { it.completed },
                                    totalLessons = vm.repo.allLessons.size,
                                    offlineCount = progressList.count { it.offlineSaved },
                                    bookmarkCount = progressList.count { it.bookmarked } + formulaBookmarks.size,
                                    mcqCount = vm.repo.allMcqs.size,
                                    languageMode = settings.languageMode,
                                    onSelectLanguage = vm::setLanguageMode,
                                    onOpenSearch = { overlay = AppOverlay.Search },
                                    onOpenBookmarks = { overlay = AppOverlay.Bookmarks },
                                    onOpenSettings = { overlay = AppOverlay.Settings },
                                    onOpenAcademyTab = { tab -> academyTab = tab; currentTab = 1 },
                                    onOpenSimMode = { mode -> simMode = mode; currentTab = 2 },
                                    onOpenToolsTab = { tab -> toolsTab = tab; currentTab = 3 },
                                    onOpenExams = { currentTab = 4 },
                                    onOpenLesson = ::openLesson
                                )
                                1 -> AcademyScreen(
                                    initialTab = academyTab,
                                    lessons = vm.repo.allLessons,
                                    progressMap = progressMap,
                                    transformerTests = vm.repo.transformerTests,
                                    switchyardEquipment = vm.repo.switchyardEquipment,
                                    sf6Tests = vm.repo.sf6Tests,
                                    sgTable = vm.repo.sgReferenceTable,
                                    sgLogs = sgLogs,
                                    cableSpecs = vm.repo.cable11kVSpecs,
                                    breakerTable = vm.repo.breakerRatingsTable,
                                    onOpenLesson = ::openLesson,
                                    onOpenEquipment = { id -> overlay = AppOverlay.EquipmentView(id) },
                                    onOpenTest = { id -> overlay = AppOverlay.TestView(id) },
                                    onAddSgLog = vm::saveSpecificGravityLog,
                                    onDeleteSgLog = vm::deleteSpecificGravityLog
                                )
                                2 -> SimulatorHubScreen(
                                    initialMode = simMode,
                                    lightweight3D = settings.lightweight3D,
                                    onToggleLightweight3D = vm::setLightweight3D,
                                    onOpenLesson = ::openLesson
                                )
                                3 -> ToolsHubScreen(
                                    initialTab = toolsTab,
                                    formulas = vm.repo.formulaLibrary,
                                    bookmarkedFormulaIds = bookmarkedFormulaIds,
                                    onToggleFormulaBookmark = vm::toggleFormulaBookmark,
                                    checklists = vm.repo.maintenanceChecklists,
                                    maintenanceRecords = maintenanceRecords,
                                    cableSpecs = vm.repo.cable11kVSpecs,
                                    onSaveMaintenanceRecord = vm::saveMaintenanceRecord,
                                    onDeleteMaintenanceRecord = vm::deleteMaintenanceRecord
                                )
                                else -> ExamAcademyScreen(
                                    totalPoolSize = vm.repo.allMcqs.size,
                                    attempts = quizAttempts,
                                    languageMode = settings.languageMode,
                                    buildQuestions = vm::buildQuiz,
                                    onSaveAttempt = vm::saveQuizAttempt
                                )
                            }
                        }
                    }

                    if (useRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                tabs.forEachIndexed { idx, tab ->
                                    NavigationRailItem(
                                        selected = currentTab == idx,
                                        onClick = { currentTab = idx },
                                        icon = {
                                            Icon(
                                                if (currentTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                            contentBody(Modifier.weight(1f).fillMaxHeight())
                        }
                    } else {
                        Scaffold(
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    tabs.forEachIndexed { idx, tab ->
                                        NavigationBarItem(
                                            selected = currentTab == idx,
                                            onClick = { currentTab = idx },
                                            icon = {
                                                Icon(
                                                    if (currentTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = accents.electric,
                                                selectedTextColor = accents.electric,
                                                indicatorColor = accents.electric.copy(alpha = 0.16f)
                                            ),
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            contentBody(Modifier.fillMaxSize().padding(innerPadding))
                        }
                    }
                }
            }
        }

        BrandedSplashOverlay(visible = showSplash, onDismiss = { showSplash = false })
    }
}
