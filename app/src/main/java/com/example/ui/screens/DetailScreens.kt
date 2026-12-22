package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LessonProgressEntity
import com.example.data.model.EquipmentChapter
import com.example.data.model.LanguageMode
import com.example.data.model.Lesson
import com.example.data.model.TransformerTestItem
import com.example.ui.components.TechnicalDiagramCard
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: Lesson,
    progress: LessonProgressEntity?,
    languageMode: LanguageMode,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleOffline: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accents = LocalGridAccents.current
    var pickedQuiz by remember { mutableIntStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${lesson.code} • L${lesson.level}", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleOffline, modifier = Modifier.testTag("lesson_offline_btn")) {
                        Icon(
                            if (progress?.offlineSaved == true) Icons.Default.CloudDone else Icons.Default.CloudDownload,
                            contentDescription = "Save offline",
                            tint = if (progress?.offlineSaved == true) accents.electric else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("lesson_bookmark_btn")) {
                        Icon(
                            if (progress?.bookmarked == true) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark lesson",
                            tint = if (progress?.bookmarked == true) accents.orange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(lesson.category.titleEn.uppercase(), style = MaterialTheme.typography.labelSmall, color = accents.orange)
                if (languageMode != LanguageMode.URDU) {
                    Text(lesson.titleEn, style = MaterialTheme.typography.headlineLarge)
                    Text(lesson.subtitleEn, style = MaterialTheme.typography.bodyMedium, color = accents.electric)
                }
                if (languageMode != LanguageMode.ENGLISH) {
                    Text(lesson.titleUr, style = urduTextStyle(20f, accents.fontScale, bold = true), color = MaterialTheme.colorScheme.onBackground)
                }
            }

            item { TechnicalDiagramCard(lesson.diagramType, lesson.code) }

            if (lesson.keySpecs.isNotEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("KEY TECHNICAL SPECIFICATIONS", style = MaterialTheme.typography.labelSmall, color = accents.electric)
                            lesson.keySpecs.forEach { (k, v) ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(v, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            item { BilingualSection("Technical Definition", lesson.definitionEn, lesson.definitionUr, languageMode) }
            item { BilingualSection("Working Principle", lesson.workingPrincipleEn, lesson.workingPrincipleUr, languageMode) }

            lesson.formula?.let { fm ->
                item {
                    Surface(
                        color = accents.electric.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, accents.electric.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("FORMULA", style = MaterialTheme.typography.labelSmall, color = accents.electric)
                            Text(fm, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            if (lesson.exampleEn != null || lesson.exampleUr != null) {
                item { BilingualSection("Practical Example", lesson.exampleEn ?: "", lesson.exampleUr ?: "", languageMode) }
            }
            item { BilingualSection("Real-Life Application", lesson.realLifeAppEn, lesson.realLifeAppUr, languageMode) }
            item { BilingualSection("Practical Notes & Maintenance", lesson.practicalNotesEn, lesson.practicalNotesUr, languageMode) }

            item {
                Surface(
                    color = accents.red.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, accents.red.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = accents.red, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SAFETY & STANDARDS WARNING", style = MaterialTheme.typography.labelLarge, color = accents.red)
                        }
                        if (languageMode != LanguageMode.URDU) Text(lesson.safetyNoteEn, style = MaterialTheme.typography.bodySmall)
                        if (languageMode != LanguageMode.ENGLISH) Text(lesson.safetyNoteUr, style = urduTextStyle(13.5f, accents.fontScale))
                    }
                }
            }

            lesson.quickQuiz?.let { qq ->
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, accents.orange.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("QUICK CONCEPT CHECK", style = MaterialTheme.typography.labelSmall, color = accents.orange)
                            if (languageMode != LanguageMode.URDU) Text(qq.questionEn, style = MaterialTheme.typography.titleSmall)
                            if (languageMode != LanguageMode.ENGLISH) Text(qq.questionUr, style = urduTextStyle(14f, accents.fontScale))
                            qq.options.forEachIndexed { idx, opt ->
                                val answered = pickedQuiz != -1
                                val isRight = idx == qq.correctIndex
                                val bg = when {
                                    answered && isRight -> accents.green.copy(alpha = 0.22f)
                                    answered && idx == pickedQuiz -> accents.red.copy(alpha = 0.22f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                Surface(
                                    color = bg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().clickable { pickedQuiz = idx }
                                ) {
                                    Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (pickedQuiz != -1) {
                                Text(
                                    if (pickedQuiz == qq.correctIndex) "Correct! ${qq.explanationEn}" else "Review: ${qq.explanationEn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (pickedQuiz == qq.correctIndex) accents.green else accents.orange
                                )
                            }
                        }
                    }
                }
            }

            item {
                val done = progress?.completed == true
                Button(
                    onClick = onToggleComplete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (done) accents.green else accents.electric,
                        contentColor = Color(0xFF06101F)
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("lesson_complete_btn")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (done) "Lesson Completed (Tap to Undo)" else "Mark Lesson Complete")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDetailScreen(
    equipment: EquipmentChapter,
    languageMode: LanguageMode,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accents = LocalGridAccents.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${equipment.tag} • ${equipment.category}", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(equipment.nameEn, style = MaterialTheme.typography.headlineLarge)
                Text(equipment.nameUr, style = urduTextStyle(20f, accents.fontScale, bold = true), color = accents.electric)
            }
            item { TechnicalDiagramCard(equipment.diagramType, equipment.tag) }
            item { BilingualSection("Definition", equipment.definitionEn, equipment.definitionUr, languageMode) }
            item { BilingualSection("Purpose", equipment.purposeEn, equipment.purposeUr, languageMode) }
            item { BilingualSection("Construction", equipment.constructionEn, equipment.constructionUr, languageMode) }
            item { BilingualSection("Working Principle", equipment.workingEn, equipment.workingUr, languageMode) }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("TYPES & TECHNICAL RATINGS", style = MaterialTheme.typography.labelSmall, color = accents.orange)
                        Text("Types: ${equipment.typesEn}", style = MaterialTheme.typography.bodySmall)
                        equipment.ratings.forEach { (k, v) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(v, style = MaterialTheme.typography.labelMedium, color = accents.electric)
                            }
                        }
                    }
                }
            }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("MAINTENANCE & COMMON FAULTS", style = MaterialTheme.typography.labelSmall, color = accents.green)
                        Text("Maintenance: ${equipment.maintenanceEn}", style = MaterialTheme.typography.bodySmall)
                        Text("Common Faults: ${equipment.faultsEn}", style = MaterialTheme.typography.bodySmall, color = accents.amber)
                    }
                }
            }
            item {
                Surface(
                    color = accents.red.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, accents.red, RoundedCornerShape(14.dp))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("CRITICAL SAFETY PRECAUTIONS", style = MaterialTheme.typography.labelLarge, color = accents.red, fontWeight = FontWeight.Bold)
                        Text(equipment.safetyEn, style = MaterialTheme.typography.bodySmall)
                        Text(equipment.safetyUr, style = urduTextStyle(14f, accents.fontScale))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransformerTestDetailScreen(
    test: TransformerTestItem,
    languageMode: LanguageMode,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accents = LocalGridAccents.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TEST • ${test.code}", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(test.standardRef, style = MaterialTheme.typography.labelSmall, color = accents.orange)
                Text(test.nameEn, style = MaterialTheme.typography.headlineLarge)
                Text(test.nameUr, style = urduTextStyle(19f, accents.fontScale, bold = true), color = accents.electric)
            }
            item { TechnicalDiagramCard(test.diagramType, test.code) }
            item { BilingualSection("Test Purpose", test.purposeEn, test.purposeUr, languageMode) }
            item {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("REQUIRED INSTRUMENTS", style = MaterialTheme.typography.labelSmall, color = accents.electric)
                        Text(test.instruments, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item { BilingualSection("Test Procedure", test.procedureEn, test.procedureUr, languageMode) }
            item {
                Surface(color = accents.electric.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, accents.electric, RoundedCornerShape(14.dp))) {
                    Column(Modifier.padding(14.dp)) {
                        Text("FORMULA / RELATIONSHIP", style = MaterialTheme.typography.labelSmall, color = accents.electric)
                        Text(test.formula, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            item { BilingualSection("Result Interpretation", test.interpretationEn, test.interpretationUr, languageMode) }
            item {
                Surface(color = accents.green.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, accents.green, RoundedCornerShape(14.dp))) {
                    Column(Modifier.padding(14.dp)) {
                        Text("PASS / FAIL CRITERIA & STANDARDS", style = MaterialTheme.typography.labelSmall, color = accents.green)
                        Text(test.passFailCriteriaEn, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun BilingualSection(title: String, en: String, ur: String, mode: LanguageMode) {
    val accents = LocalGridAccents.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = accents.electric)
            if (mode != LanguageMode.URDU && en.isNotBlank()) {
                Text(en, style = MaterialTheme.typography.bodyMedium)
            }
            if (mode != LanguageMode.ENGLISH && ur.isNotBlank()) {
                Text(ur, style = urduTextStyle(14.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
