package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LessonProgressEntity
import com.example.data.local.SpecificGravityLogEntity
import com.example.data.model.BreakerRatingRow
import com.example.data.model.CableSpec
import com.example.data.model.EquipmentChapter
import com.example.data.model.Lesson
import com.example.data.model.SpecificGravityRow
import com.example.data.model.TransformerTestItem
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle

@Composable
fun AcademyScreen(
    initialTab: Int = 0, // 0=Curriculum L1-10, 1=Tx & 16 Tests, 2=Switchyard & SF6, 3=Battery SG, 4=Cables & 252kV
    lessons: List<Lesson>,
    progressMap: Map<String, LessonProgressEntity>,
    transformerTests: List<TransformerTestItem>,
    switchyardEquipment: List<EquipmentChapter>,
    sf6Tests: List<Pair<String, String>>,
    sgTable: List<SpecificGravityRow>,
    sgLogs: List<SpecificGravityLogEntity>,
    cableSpecs: List<CableSpec> = emptyList(),
    breakerTable: List<BreakerRatingRow> = emptyList(),
    onOpenLesson: (String) -> Unit,
    onOpenEquipment: (String) -> Unit,
    onOpenTest: (String) -> Unit,
    onAddSgLog: (SpecificGravityLogEntity) -> Unit,
    onDeleteSgLog: (Long) -> Unit
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Levels 1–10", "Tx & 16 Tests", "Switchyard & SF6", "Battery SG", "Cables & 252kV").forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    modifier = Modifier.testTag("academy_tab_$idx"),
                    label = { Text(lbl) }
                )
            }
        }

        when (tab) {
            0 -> CurriculumTab(lessons, progressMap, onOpenLesson)
            1 -> TransformerAndTestsTab(lessons.filter { it.code.startsWith("TX-") }, transformerTests, progressMap, onOpenLesson, onOpenTest)
            2 -> SwitchyardAndSf6Tab(switchyardEquipment, sf6Tests, onOpenEquipment, onOpenLesson)
            3 -> BatterySgTab(sgTable, sgLogs, onAddSgLog, onDeleteSgLog, onOpenLesson)
            else -> CablesAndRatingsTab(lessons, progressMap, cableSpecs, breakerTable, onOpenLesson)
        }
    }
}

@Composable
private fun CurriculumTab(
    lessons: List<Lesson>,
    progressMap: Map<String, LessonProgressEntity>,
    onOpenLesson: (String) -> Unit
) {
    var levelFilter by remember { mutableIntStateOf(0) } // 0 = All
    val filtered = if (levelFilter == 0) lessons else lessons.filter { it.level == levelFilter }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = levelFilter == 0, onClick = { levelFilter = 0 }, label = { Text("All (${lessons.size})") })
                (1..10).forEach { lvl ->
                    FilterChip(selected = levelFilter == lvl, onClick = { levelFilter = lvl }, label = { Text("Level $lvl") })
                }
            }
        }
        items(filtered, key = { it.id }) { lesson ->
            LessonListCard(lesson, progressMap[lesson.id]) { onOpenLesson(lesson.id) }
        }
    }
}

@Composable
private fun TransformerAndTestsTab(
    txLessons: List<Lesson>,
    tests: List<TransformerTestItem>,
    progressMap: Map<String, LessonProgressEntity>,
    onOpenLesson: (String) -> Unit,
    onOpenTest: (String) -> Unit
) {
    val accents = LocalGridAccents.current
    var showTests by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            BannerCard(
                imageRes = R.drawable.img_transformer_banner,
                badge = "POWER TRANSFORMER ACADEMY",
                title = "Core, Windings, OLTC & 16 Tests",
                subtitleUr = "ٹرانسفارمر کے تمام حصے اور 16 کمیشننگ ٹیسٹ"
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showTests, onClick = { showTests = false }, label = { Text("Components (${txLessons.size})") })
                FilterChip(selected = showTests, onClick = { showTests = true }, label = { Text("16 Tests (${tests.size})") })
            }
        }
        if (!showTests) {
            items(txLessons, key = { it.id }) { l ->
                LessonListCard(l, progressMap[l.id]) { onOpenLesson(l.id) }
            }
        } else {
            items(tests, key = { it.id }) { t ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                        .clickable { onOpenTest(t.id) }
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TEST • ${t.code} • ${t.standardRef}", style = MaterialTheme.typography.labelSmall, color = accents.orange)
                        Text(t.nameEn, style = MaterialTheme.typography.titleMedium)
                        Text(t.nameUr, style = urduTextStyle(14f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(t.purposeEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchyardAndSf6Tab(
    equipment: List<EquipmentChapter>,
    sf6Tests: List<Pair<String, String>>,
    onOpenEquipment: (String) -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val accents = LocalGridAccents.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            BannerCard(
                imageRes = R.drawable.img_switchyard_banner,
                badge = "SWITCHYARD & SF6 COURSE",
                title = "17 Equipment Chapters + CT/PT Safety",
                subtitleUr = "سوئچ یارڈ آلات، سی ٹی ریشو اور ایس ایف 6 بریکر ٹیسٹس"
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onOpenLesson("sf6_01") },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Open Complete SF6 Breaker Engineering Course") }
        }
        items(equipment, key = { it.id }) { eq ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (eq.tag == "CT") accents.red.copy(alpha = 0.5f) else accents.cardBorder, RoundedCornerShape(14.dp))
                    .clickable { onOpenEquipment(eq.id) }
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accents.electric.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(eq.tag, style = MaterialTheme.typography.labelMedium, color = accents.electric, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(eq.nameEn, style = MaterialTheme.typography.titleMedium)
                        Text(eq.nameUr, style = urduTextStyle(13.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(eq.category, style = MaterialTheme.typography.labelSmall, color = accents.orange)
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("8 SF6 Circuit Breaker Tests", style = MaterialTheme.typography.titleLarge, color = accents.electric)
        }
        items(sf6Tests) { (title, desc) ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(12.dp))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = accents.green)
                    Spacer(Modifier.height(3.dp))
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun BatterySgTab(
    sgTable: List<SpecificGravityRow>,
    sgLogs: List<SpecificGravityLogEntity>,
    onAddLog: (SpecificGravityLogEntity) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val accents = LocalGridAccents.current
    var cellNo by remember { mutableStateOf("1") }
    var measSg by remember { mutableStateOf("1.225") }
    var tempC by remember { mutableStateOf("28") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            BannerCard(
                imageRes = R.drawable.img_battery_banner,
                badge = "110V / 220V DC BATTERY BANK",
                title = "Lead-Acid Specific Gravity Table",
                subtitleUr = "بیٹری بینک، ہائیڈرو میٹر اور اسپیسیفک گریویٹی ریکارڈ"
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = accents.orange.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.orange.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = accents.orange, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "ILLUSTRATIVE VALUES ONLY: Values 1.100–1.260 are learning references, NOT universal limits. Battery type, electrolyte design, temperature, and manufacturer specifications determine actual limits.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { onOpenLesson("dc_01") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Open Full Battery Bank & Rectifier Lesson")
            }
        }

        items(sgTable, key = { it.sg }) { row ->
            val col = when (row.tone) {
                "good" -> accents.green
                "warn" -> accents.amber
                else -> accents.red
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, col.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("SG ${row.sg}", style = MaterialTheme.typography.titleLarge, color = col, fontWeight = FontWeight.Bold)
                        Surface(color = col.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                            Text(row.approxSoc, style = MaterialTheme.typography.labelSmall, color = col, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                    Text(row.stateEn, style = MaterialTheme.typography.titleSmall)
                    Text(row.stateUr, style = urduTextStyle(13.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(row.cellVoltageNote, style = MaterialTheme.typography.labelSmall, color = accents.electric)
                    Text(row.actionEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(row.actionUr, style = urduTextStyle(13f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Local Room Specific Gravity Record Logger
        item {
            Spacer(Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.electric.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Log Cell SG Reading (Temp Corrected @ 25°C)", style = MaterialTheme.typography.titleMedium, color = accents.electric)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(cellNo, { cellNo = it }, label = { Text("Cell #") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(measSg, { measSg = it }, label = { Text("SG") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(tempC, { tempC = it }, label = { Text("°C") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            val c = cellNo.toIntOrNull() ?: return@Button
                            val sg = measSg.toDoubleOrNull() ?: return@Button
                            val t = tempC.toDoubleOrNull() ?: 25.0
                            val corr = sg + 0.0007 * (t - 25.0)
                            onAddLog(
                                SpecificGravityLogEntity(
                                    cellNumber = c,
                                    measuredSg = sg,
                                    tempCelsius = t,
                                    correctedSg = corr,
                                    note = "SG@25°C ref calc (check OEM limit)"
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Save Cell SG Record Offline") }
                }
            }
        }

        items(sgLogs, key = { it.id }) { log ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(12.dp))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Cell #${log.cellNumber} • Raw: ${String.format("%.3f", log.measuredSg)} @ ${log.tempCelsius}°C", style = MaterialTheme.typography.titleSmall)
                        Text("Temp-Corrected SG @ 25°C: ${String.format("%.4f", log.correctedSg)}", style = MaterialTheme.typography.labelMedium, color = accents.green)
                    }
                    IconButton(onClick = { onDeleteLog(log.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete SG log", tint = accents.red)
                    }
                }
            }
        }
    }
}

@Composable
fun LessonListCard(lesson: Lesson, progress: LessonProgressEntity?, onClick: () -> Unit) {
    val accents = LocalGridAccents.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (progress?.completed == true) accents.green.copy(alpha = 0.6f) else accents.cardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("L${lesson.level} • ${lesson.code} • ${lesson.category.shortCode}", style = MaterialTheme.typography.labelSmall, color = accents.electric)
                Text(lesson.titleEn, style = MaterialTheme.typography.titleMedium)
                Text(lesson.titleUr, style = urduTextStyle(13.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (progress?.completed == true) Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = accents.green, modifier = Modifier.size(18.dp))
                if (progress?.bookmarked == true) Icon(Icons.Default.Bookmark, contentDescription = "Bookmarked", tint = accents.orange, modifier = Modifier.size(16.dp))
                if (progress?.offlineSaved == true) Icon(Icons.Default.CloudDone, contentDescription = "Offline saved", tint = accents.electric, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun BannerCard(imageRes: Int, badge: String, title: String, subtitleUr: String) {
    val accents = LocalGridAccents.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, accents.cardBorder, RoundedCornerShape(18.dp))
    ) {
        Image(painterResource(imageRes), contentDescription = title, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x5506101F), Color(0xEB06101F)))))
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text(badge, style = MaterialTheme.typography.labelSmall, color = accents.orange)
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(subtitleUr, style = urduTextStyle(13f, accents.fontScale), color = Color(0xFFD6E6FA))
        }
    }
}

@Composable
private fun CablesAndRatingsTab(
    lessons: List<Lesson>,
    progressMap: Map<String, LessonProgressEntity>,
    cableSpecs: List<CableSpec>,
    breakerTable: List<BreakerRatingRow>,
    onOpenLesson: (String) -> Unit
) {
    val accents = LocalGridAccents.current
    val cableLessons = remember(lessons) { lessons.filter { it.id.startsWith("cbl_") } }
    val ratingLessons = remember(lessons) { lessons.filter { it.id.startsWith("rtg_") } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            BannerCard(
                imageRes = R.drawable.img_switchyard_banner,
                badge = "ADVANCED ENGINEERING • V2.0",
                title = "11kV Cables, CB, ISO, CT/PT & 252kV",
                subtitleUr = "11kV ایکس ایل پی ای کیبلز، بریکر ریٹنگز، 2000A آئسولیٹر اور 252kV کلاس"
            )
        }
        item {
            Text("Module 1: 11kV Feeder Cable Academy", style = MaterialTheme.typography.titleLarge, color = accents.electric)
        }
        items(cableLessons, key = { it.id }) { l ->
            LessonListCard(l, progressMap[l.id]) { onOpenLesson(l.id) }
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.electric.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("11kV XLPE Ampacity & Impedance Table (185–630 mm²)", style = MaterialTheme.typography.titleSmall, color = accents.electric)
                    Text(
                        "Illustrative IEC 60287 / OEM reference. Actual rating depends on soil resistivity, burial depth, grouping & ambient temp.",
                        style = MaterialTheme.typography.bodySmall,
                        color = accents.orange
                    )
                    cableSpecs.forEach { s ->
                        Surface(
                            color = accents.electric.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    "${s.sizeMm2} mm²  (≈ ${s.approxKcmil} kcmil / MCM)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Cu: ${s.ampacityCuBuried}A Buried / ${s.ampacityCuTray}A Tray  •  Al: ${s.ampacityAlBuried}A Buried / ${s.ampacityAlTray}A Tray",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "R_Cu=${s.rCuOhmPerKm}  R_Al=${s.rAlOhmPerKm}  X=${s.xOhmPerKm} Ω/km (90°C AC)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text("Modules 2–6: Equipment Ratings & 252kV Class", style = MaterialTheme.typography.titleLarge, color = accents.orange)
        }
        items(ratingLessons, key = { it.id }) { l ->
            LessonListCard(l, progressMap[l.id]) { onOpenLesson(l.id) }
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text("Circuit Breaker Ratings Comparison (11–220kV / 252kV Um)", style = MaterialTheme.typography.titleMedium, color = accents.green)
        }
        items(breakerTable, key = { it.voltageClass }) { row ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.green.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${row.voltageClass} (Um: ${row.maxUm})", style = MaterialTheme.typography.titleSmall, color = accents.green, fontWeight = FontWeight.Bold)
                        Text(row.medium, style = MaterialTheme.typography.labelSmall, color = accents.electric)
                    }
                    Text("Continuous Ir: ${row.normalCurrentA}  |  Breaking Isc: ${row.breakingIscKa}", style = MaterialTheme.typography.bodySmall)
                    Text("Making Peak: ${row.makingPeakKa}  |  Icw: ${row.withstandIcw}", style = MaterialTheme.typography.bodySmall)
                    Text("Sequence: ${row.sequence}  •  ${row.timingMs}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Trip / Close Coils: ${row.tripCloseCoil}", style = MaterialTheme.typography.labelSmall, color = accents.orange)
                }
            }
        }
        item {
            Surface(
                color = accents.red.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.red.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("CRITICAL ENGINEERING BOUNDARIES", style = MaterialTheme.typography.labelLarge, color = accents.red)
                    Text(
                        "• Isolators (e.g. 2000A) are NOT overcurrent tripping devices and MUST NOT interrupt load current unless specifically load-break rated.\n• CTs do NOT independently trip at a primary current; protection relays evaluate CT signals and command the CB trip coil.\n• PTs and CVTs measure voltage only and do NOT operate as overcurrent protection devices.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "سادہ اردو میں اہم باتیں:\n• آئسولیٹر (مثلاً 2000A) اوور کرنٹ پر ٹرپ نہیں ہوتا اور لوڈ کے دوران نہیں کھولا جا سکتا۔\n• سی ٹی (CT) خود ٹرپ نہیں ہوتا؛ یہ صرف ریلے کو سگنل دیتا ہے اور ریلے بریکر کو بند کرتی ہے۔\n• پی ٹی اور سی وی ٹی صرف وولٹیج ناپتے ہیں، یہ اوور کرنٹ پروٹیکشن کا آلہ نہیں ہیں۔",
                        style = urduTextStyle(13.5f, accents.fontScale),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
