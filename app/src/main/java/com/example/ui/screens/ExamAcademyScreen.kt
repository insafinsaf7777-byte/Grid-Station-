package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuizAttemptEntity
import com.example.data.model.LanguageMode
import com.example.data.model.McqQuestion
import com.example.data.model.McqTopic
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle
import kotlinx.coroutines.delay

private enum class ExamMode { LOBBY, RUNNING, RESULTS }

@Composable
fun ExamAcademyScreen(
    totalPoolSize: Int,
    attempts: List<QuizAttemptEntity>,
    languageMode: LanguageMode,
    buildQuestions: (McqTopic?, Int) -> List<McqQuestion>,
    onSaveAttempt: (QuizAttemptEntity) -> Unit
) {
    val accents = LocalGridAccents.current
    var mode by remember { mutableStateOf(ExamMode.LOBBY) }
    var isTimedExam by remember { mutableStateOf(false) }
    var examTitle by remember { mutableStateOf("Practice Quiz") }
    var questions by remember { mutableStateOf<List<McqQuestion>>(emptyList()) }
    var currentIdx by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var secondsLeft by remember { mutableIntStateOf(90 * 60) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(mode, isTimedExam) {
        if (mode == ExamMode.RUNNING) {
            while (mode == ExamMode.RUNNING) {
                delay(1000)
                elapsedSeconds++
                if (isTimedExam) {
                    if (secondsLeft > 0) secondsLeft--
                    else {
                        mode = ExamMode.RESULTS
                    }
                }
            }
        }
    }

    fun startQuiz(topic: McqTopic?, count: Int, timed: Boolean, title: String) {
        questions = buildQuestions(topic, count)
        currentIdx = 0
        selectedAnswers.clear()
        isTimedExam = timed
        examTitle = title
        secondsLeft = if (timed) 90 * 60 else 0
        elapsedSeconds = 0
        mode = ExamMode.RUNNING
    }

    fun finishExam() {
        val correct = questions.count { selectedAnswers[it.id] == it.correctIndex }
        val pct = if (questions.isNotEmpty()) (correct * 100.0 / questions.size) else 0.0
        val wrongByTopic = questions
            .filter { selectedAnswers[it.id] != it.correctIndex }
            .groupingBy { it.topic.labelEn }
            .eachCount()
            .entries.sortedByDescending { it.value }
            .take(3)
            .joinToString(", ") { "${it.key} (${it.value})" }
        onSaveAttempt(
            QuizAttemptEntity(
                modeTitle = examTitle,
                totalQuestions = questions.size,
                correctCount = correct,
                percentage = pct,
                weakTopicsCsv = wrongByTopic.ifBlank { "None" },
                durationSeconds = elapsedSeconds
            )
        )
        mode = ExamMode.RESULTS
    }

    when (mode) {
        ExamMode.LOBBY -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = accents.electric.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, accents.electric.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("MCQ TEST ACADEMY • $totalPoolSize+ UNIQUE ITEMS", style = MaterialTheme.typography.labelSmall, color = accents.electric)
                            Text("NTS / OTS / WAPDA / PPSC Prep", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "100 سوالات • 90 منٹ ٹائمر • اردو اور انگریزی وضاحت • کمزور موضوع کا تجزیہ",
                                style = urduTextStyle(14f, accents.fontScale),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { startQuiz(null, 100, true, "Full 100-Q Timed Exam") },
                                colors = ButtonDefaults.buttonColors(containerColor = accents.orange, contentColor = Color(0xFF06101F)),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_100q_exam_btn")
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Start 100 Questions • 90 Min Exam")
                            }
                            OutlinedButton(
                                onClick = { startQuiz(null, 20, false, "Quick 20-Q Practice") },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_20q_practice_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Quick 20-Question Practice Mode")
                            }
                        }
                    }
                }

                item { Text("Practice by Topic", style = MaterialTheme.typography.titleLarge) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        McqTopic.entries.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { t ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                                            .clickable { startQuiz(t, 20, false, "${t.labelEn} Practice") }
                                    ) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text(t.labelEn, style = MaterialTheme.typography.titleSmall, color = accents.electric)
                                            Text(t.labelUr, style = urduTextStyle(13f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (attempts.isNotEmpty()) {
                    item { Text("Past Exam History", style = MaterialTheme.typography.titleLarge) }
                    items(attempts, key = { it.id }) { a ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(a.modeTitle, style = MaterialTheme.typography.titleSmall)
                                    Text("Weak: ${a.weakTopicsCsv}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    "${a.correctCount}/${a.totalQuestions} (${String.format("%.0f%%", a.percentage)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (a.percentage >= 70) accents.green else accents.orange
                                )
                            }
                        }
                    }
                }
            }
        }

        ExamMode.RUNNING -> {
            val q = questions.getOrNull(currentIdx) ?: return
            val picked = selectedAnswers[q.id]
            val mins = secondsLeft / 60
            val secs = secondsLeft % 60
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Q ${currentIdx + 1} / ${questions.size} • ${q.topic.labelEn}", style = MaterialTheme.typography.labelLarge, color = accents.electric)
                    if (isTimedExam) {
                        Surface(color = accents.orange.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text(String.format("%02d:%02d", mins, secs), style = MaterialTheme.typography.labelLarge, color = accents.orange, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { (currentIdx + 1f) / questions.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = accents.electric
                )
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(q.examTag, style = MaterialTheme.typography.labelSmall, color = accents.orange)
                                if (languageMode != LanguageMode.URDU) Text(q.questionEn, style = MaterialTheme.typography.titleMedium)
                                if (languageMode != LanguageMode.ENGLISH) Text(q.questionUr, style = urduTextStyle(15f, accents.fontScale))
                            }
                        }
                    }
                    item {
                        q.optionsEn.forEachIndexed { i, optEn ->
                            val isSelected = picked == i
                            val showInstant = !isTimedExam && picked != null
                            val isCorrect = i == q.correctIndex
                            val borderCol = when {
                                showInstant && isCorrect -> accents.green
                                showInstant && isSelected -> accents.red
                                isSelected -> accents.electric
                                else -> accents.cardBorder
                            }
                            Surface(
                                color = borderCol.copy(alpha = if (isSelected || (showInstant && isCorrect)) 0.18f else 0.04f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .border(1.5.dp, borderCol, RoundedCornerShape(12.dp))
                                    .clickable { selectedAnswers[q.id] = i }
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("${'A' + i}.  $optEn", style = MaterialTheme.typography.bodyMedium, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                    val optUr = q.optionsUr.getOrNull(i)
                                    if (languageMode != LanguageMode.ENGLISH && optUr != null && optUr != optEn) {
                                        Text(optUr, style = urduTextStyle(13.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    if (!isTimedExam && picked != null) {
                        item {
                            Surface(
                                color = if (picked == q.correctIndex) accents.green.copy(alpha = 0.14f) else accents.amber.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(if (picked == q.correctIndex) "Correct!" else "Explanation", style = MaterialTheme.typography.labelLarge,
                                        color = if (picked == q.correctIndex) accents.green else accents.amber)
                                    Text(q.explanationEn, style = MaterialTheme.typography.bodySmall)
                                    Text(q.explanationUr, style = urduTextStyle(13.5f, accents.fontScale))
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { if (currentIdx > 0) currentIdx-- },
                        enabled = currentIdx > 0,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Prev") }
                    if (currentIdx < questions.lastIndex) {
                        Button(
                            onClick = { currentIdx++ },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Next") }
                    } else {
                        Button(
                            onClick = { finishExam() },
                            colors = ButtonDefaults.buttonColors(containerColor = accents.green, contentColor = Color(0xFF06101F)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Submit") }
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { finishExam() }, modifier = Modifier.height(48.dp)) { Text("Finish & Score (${selectedAnswers.size}/${questions.size})") }
                    OutlinedButton(onClick = { mode = ExamMode.LOBBY }, modifier = Modifier.height(48.dp)) { Text("Exit") }
                }
            }
        }

        ExamMode.RESULTS -> {
            val correct = questions.count { selectedAnswers[it.id] == it.correctIndex }
            val wrong = questions.size - correct
            val pct = if (questions.isNotEmpty()) correct * 100.0 / questions.size else 0.0
            val topicStats = McqTopic.entries.mapNotNull { t ->
                val list = questions.filter { it.topic == t }
                if (list.isEmpty()) null else Triple(t, list.count { selectedAnswers[it.id] == it.correctIndex }, list.size)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = (if (pct >= 70) accents.green else accents.orange).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().border(1.5.dp, if (pct >= 70) accents.green else accents.orange, RoundedCornerShape(18.dp))
                    ) {
                        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(examTitle, style = MaterialTheme.typography.titleMedium)
                            Text(String.format("%.1f%%", pct), style = MaterialTheme.typography.displayLarge, color = if (pct >= 70) accents.green else accents.orange)
                            Text("Correct: $correct  •  Incorrect/Skipped: $wrong  •  Time: ${elapsedSeconds / 60}m ${elapsedSeconds % 60}s", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                item {
                    Text("Weak Topic Analysis", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    topicStats.forEach { (topic, ok, tot) ->
                        val ratio = ok.toFloat() / tot.coerceAtLeast(1)
                        Column(Modifier.padding(vertical = 4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(topic.labelEn, style = MaterialTheme.typography.bodySmall)
                                Text("$ok / $tot (${(ratio * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = if (ratio >= 0.7f) accents.green else accents.orange)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (ratio >= 0.7f) accents.green else accents.orange
                            )
                        }
                    }
                }
                item {
                    Button(onClick = { mode = ExamMode.LOBBY }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Back to Exam Academy")
                    }
                }
                item { Text("Answer Review (First 25)", style = MaterialTheme.typography.titleMedium) }
                items(questions.take(25), key = { it.id }) { q ->
                    val ans = selectedAnswers[q.id]
                    val ok = ans == q.correctIndex
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, if (ok) accents.green.copy(alpha = 0.5f) else accents.red.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(q.questionEn, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("Correct: ${q.optionsEn[q.correctIndex]}", style = MaterialTheme.typography.labelMedium, color = accents.green)
                            if (!ok) Text("Your pick: ${ans?.let { q.optionsEn[it] } ?: "Skipped"}", style = MaterialTheme.typography.labelSmall, color = accents.red)
                            Text(q.explanationEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
