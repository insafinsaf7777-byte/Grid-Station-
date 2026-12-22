package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.FormulaBookmarkEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.UserSettings
import com.example.data.model.LanguageMode
import com.example.data.model.Lesson
import com.example.data.model.UiSearchResult
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    onSearch: (String) -> List<UiSearchResult>,
    onBack: () -> Unit,
    onSelectResult: (UiSearchResult) -> Unit
) {
    BackHandler(onBack = onBack)
    val accents = LocalGridAccents.current
    var query by remember { mutableStateOf("") }
    val results = remember(query) { onSearch(query) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Global Search (EN / اردو)") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Try: Buchholz, CT, SF6, 132kV, بیکولز, بیٹری") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, contentDescription = "Clear") }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("global_search_input")
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (query.isBlank()) {
                    item {
                        Text("Popular searches:", style = MaterialTheme.typography.labelLarge, color = accents.electric)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Buchholz", "CT", "SF6", "OLTC").forEach { chip ->
                                FilterChip(selected = false, onClick = { query = chip }, label = { Text(chip) })
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Battery", "BDV", "87", "بجلی").forEach { chip ->
                                FilterChip(selected = false, onClick = { query = chip }, label = { Text(chip) })
                            }
                        }
                    }
                } else if (results.isEmpty()) {
                    item {
                        Text("No matches found for \"$query\". Try another English or Urdu keyword.", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    items(results, key = { it.key }) { res ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                                .clickable { onSelectResult(res) }
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(res.badge, style = MaterialTheme.typography.labelSmall, color = accents.orange)
                                Text(res.titleEn, style = MaterialTheme.typography.titleSmall)
                                Text(res.titleUr, style = urduTextStyle(13.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksOfflineScreen(
    lessons: List<Lesson>,
    progressList: List<LessonProgressEntity>,
    formulaBookmarks: List<FormulaBookmarkEntity>,
    onOpenLesson: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accents = LocalGridAccents.current
    var tab by remember { mutableIntStateOf(0) }
    val lessonMap = remember(lessons) { lessons.associateBy { it.id } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saved, Offline & History") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Bookmarks") })
                FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Offline") })
                FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text("Formulas") })
                FilterChip(selected = tab == 3, onClick = { tab = 3 }, label = { Text("Recent") })
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tab) {
                    0 -> {
                        val saved = progressList.filter { it.bookmarked }.mapNotNull { lessonMap[it.lessonId] to it }
                        if (saved.isEmpty()) item { EmptyHint(Icons.Default.Bookmark, "No bookmarked lessons yet. Open any lesson and tap the bookmark icon.") }
                        items(saved, key = { it.first!!.id }) { (l, p) ->
                            LessonListCard(l!!, p) { onOpenLesson(l.id) }
                        }
                    }
                    1 -> {
                        val off = progressList.filter { it.offlineSaved }.mapNotNull { lessonMap[it.lessonId] to it }
                        if (off.isEmpty()) item { EmptyHint(Icons.Default.CloudDone, "All academy content is bundled offline. Pin priority lessons using the cloud icon inside any lesson.") }
                        items(off, key = { it.first!!.id }) { (l, p) ->
                            LessonListCard(l!!, p) { onOpenLesson(l.id) }
                        }
                    }
                    2 -> {
                        if (formulaBookmarks.isEmpty()) item { EmptyHint(Icons.Default.Bookmark, "No bookmarked formulas yet. Visit Tools → Formulas to pin your favorites.") }
                        items(formulaBookmarks, key = { it.formulaId }) { fb ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(fb.titleEn, style = MaterialTheme.typography.titleSmall)
                                    Text(fb.titleUr, style = urduTextStyle(13.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(fb.expression, style = MaterialTheme.typography.labelMedium, color = accents.electric)
                                    Text(fb.unitsNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    else -> {
                        val rec = progressList.sortedByDescending { it.lastOpenedAt }.take(15).mapNotNull { lessonMap[it.lessonId] to it }
                        if (rec.isEmpty()) item { EmptyHint(Icons.Default.History, "Recently opened lessons will appear here.") }
                        items(rec, key = { it.first!!.id }) { (l, p) ->
                            LessonListCard(l!!, p) { onOpenLesson(l.id) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onDarkMode: (Boolean) -> Unit,
    onLanguage: (LanguageMode) -> Unit,
    onFontScale: (Float) -> Unit,
    onLightweight3D: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accents = LocalGridAccents.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Settings & Accessibility") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SettingCard("Display Theme") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Dark Navy Engineering Mode", style = MaterialTheme.typography.titleSmall)
                            Text("Toggle high-contrast dark or crisp daylight theme", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = settings.darkMode, onCheckedChange = onDarkMode, modifier = Modifier.testTag("settings_dark_switch"))
                    }
                }
            }
            item {
                SettingCard("Language Display • زبان منتخب کریں") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LanguageMode.entries.forEach { m ->
                            val lbl = when (m) {
                                LanguageMode.ENGLISH -> "English"
                                LanguageMode.URDU -> "اردو (RTL)"
                                LanguageMode.BILINGUAL -> "EN + اردو"
                            }
                            FilterChip(
                                selected = settings.languageMode == m,
                                onClick = { onLanguage(m) },
                                modifier = Modifier.testTag("settings_lang_${m.name}"),
                                label = { Text(lbl) }
                            )
                        }
                    }
                    Text(
                        "اردو منتخب کرنے پر پوری ایپ دائیں سے بائیں (RTL) اور موٹے واضح فونٹ میں دکھائی دے گی۔",
                        style = urduTextStyle(13.5f, settings.fontScale, bold = true),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                SettingCard("Adjustable Font Size • فونٹ سائز (${(settings.fontScale * 100).toInt()}%)") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1.0f to "100%", 1.15f to "115%", 1.3f to "130%", 1.5f to "150%").forEach { (sc, lbl) ->
                            FilterChip(
                                selected = kotlin.math.abs(settings.fontScale - sc) < 0.04f,
                                onClick = { onFontScale(sc) },
                                modifier = Modifier.testTag("settings_font_$lbl"),
                                label = { Text(lbl) }
                            )
                        }
                    }
                    Slider(
                        value = settings.fontScale.coerceIn(0.9f, 1.5f),
                        onValueChange = onFontScale,
                        valueRange = 0.9f..1.5f,
                        steps = 5
                    )
                    Surface(
                        color = accents.electric.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "132kV Power Transformer • 11kV XLPE Cable",
                                style = MaterialTheme.typography.titleSmall,
                                color = accents.electric
                            )
                            Text(
                                "واضح اور موٹا اردو فونٹ: 132 کے وی پاور ٹرانسفارمر اور 11 کے وی کیبل انجینئرنگ — اب پڑھنا نہایت آسان ہے!",
                                style = urduTextStyle(15f, settings.fontScale, bold = true),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            item {
                SettingCard("3D Simulator Performance") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Lightweight 3D Wireframe Mode", style = MaterialTheme.typography.titleSmall)
                            Text("Smoother rendering on low-memory devices", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(checked = settings.lightweight3D, onCheckedChange = onLightweight3D)
                    }
                }
            }
            item {
                SettingCard("Safety & Engineering Standards Disclaimer") {
                    Text(
                        "POWER GRID MASTER PRO is an educational engineering academy built around recognized IEC/IEEE references. Equipment ratings, oil BDV/moisture/acidity limits, SF6 pressures, and battery specific gravity ranges depend on equipment class, temperature, project design, and manufacturer specifications. Never perform live substation work without approved SOPs, Permit to Work (PTW), LOTO isolation, verified zero voltage, earthing, and qualified personnel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                SettingCard("APK Build & Offline Package Info") {
                    Text("Application ID: com.aistudio.powergridpro.kxtrbm • Version 2.0 (code 2)", style = MaterialTheme.typography.labelSmall, color = accents.electric)
                    Text("All lessons, 11kV cable engineering, 252kV ratings, diagrams, calculators, 3D simulator, SLD simulator, and 5,000+ bilingual MCQs work completely offline with Room local persistence.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun SettingCard(title: String, content: @Composable () -> Unit) {
    val accents = LocalGridAccents.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(16.dp))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = accents.electric)
            content()
        }
    }
}

@Composable
private fun EmptyHint(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String) {
    val accents = LocalGridAccents.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accents.electric)
            Spacer(Modifier.width(12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
