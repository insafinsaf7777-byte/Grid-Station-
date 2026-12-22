package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LanguageMode
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle

data class DashboardModuleTile(
    val titleEn: String,
    val titleUr: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun DashboardScreen(
    completedCount: Int,
    totalLessons: Int,
    offlineCount: Int,
    bookmarkCount: Int,
    mcqCount: Int,
    languageMode: LanguageMode = LanguageMode.BILINGUAL,
    onSelectLanguage: (LanguageMode) -> Unit = {},
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAcademyTab: (Int) -> Unit,
    onOpenSimMode: (Int) -> Unit,
    onOpenToolsTab: (Int) -> Unit,
    onOpenExams: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val accents = LocalGridAccents.current
    val progress = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f

    val modules = listOf(
        DashboardModuleTile("Grid Academy", "گرڈ اسٹیشن اکیڈمی", "16 Core Lessons", Icons.Default.GridView, accents.electric, "tile_grid") { onOpenAcademyTab(0) },
        DashboardModuleTile("Transformer", "پاور ٹرانسفارمر", "Parts & 16 Tests", Icons.Default.Bolt, accents.orange, "tile_tx") { onOpenAcademyTab(1) },
        DashboardModuleTile("Switchyard", "سوئچ یارڈ آلات", "17 Equipment + SF6", Icons.Default.ElectricMeter, accents.phaseB, "tile_yard") { onOpenAcademyTab(2) },
        DashboardModuleTile("Battery & SG", "بیٹری بینک و ایس جی", "110/220V DC & Log", Icons.Default.BatteryChargingFull, accents.green, "tile_bat") { onOpenAcademyTab(3) },
        DashboardModuleTile("3D Simulator", "تھری ڈی گرڈ اسٹیشن", "132/220/500kV 3D", Icons.Default.ViewInAr, accents.electric, "tile_3d") { onOpenSimMode(0) },
        DashboardModuleTile("SLD Power Flow", "سنگل لائن ڈایاگرام", "Live Switching Sim", Icons.Default.FlashOn, accents.orange, "tile_sld") { onOpenSimMode(1) },
        DashboardModuleTile("Calculators", "الیکٹریکل کیلکولیٹر", "Power, Tx, CT, Cap", Icons.Default.Calculate, accents.green, "tile_calc") { onOpenToolsTab(0) },
        DashboardModuleTile("Earthing Ω", "ارتھنگ ریزسٹنس", "0.1–0.5Ω Target", Icons.Default.Speed, accents.amber, "tile_earth") { onOpenToolsTab(1) },
        DashboardModuleTile("Protection", "پروٹیکشن و ریلے", "50/51, 87, 21, 86", Icons.Default.Security, accents.red, "tile_pro") { onOpenLesson("pro_01") },
        DashboardModuleTile("Testing Lab", "ٹیسٹنگ و کمیشننگ", "IR, PI, BDV, SFRA", Icons.Default.Science, accents.phaseB, "tile_test") { onOpenAcademyTab(1) },
        DashboardModuleTile("Maintenance", "دیکھ بھال چیک لسٹ", "Daily → Annual Logs", Icons.Default.Engineering, accents.orange, "tile_mnt") { onOpenToolsTab(2) },
        DashboardModuleTile("MCQ Academy", "امتحانی ایم سی کیوز", "$mcqCount+ Questions", Icons.Default.Quiz, accents.green, "tile_mcq") { onOpenExams() },
        DashboardModuleTile("11kV Cables", "11kV ایکس ایل پی ای کیبلز", "185–630 mm² & Sizing", Icons.Default.Bolt, accents.electric, "tile_cables") { onOpenAcademyTab(4) },
        DashboardModuleTile("252kV & Ratings", "بریکر، آئسولیٹر و 252kV", "CB, ISO, CT/PT, Um", Icons.Default.Security, accents.orange, "tile_ratings") { onOpenAcademyTab(4) }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Header + Quick Icons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_grid_crest_src),
                        contentDescription = "Power Grid Master Pro Logo",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, accents.electric.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "POWER GRID MASTER PRO",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "132kV • 220kV • 500kV Engineering Academy",
                            style = MaterialTheme.typography.labelSmall,
                            color = accents.electric
                        )
                    }
                }
                Row {
                    IconButton(onClick = onOpenBookmarks, modifier = Modifier.testTag("home_bookmarks_btn")) {
                        Icon(Icons.Default.Bookmark, contentDescription = "Bookmarks & Offline", tint = accents.orange)
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("home_settings_btn")) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Hero Banner Card with generated 3D substation image
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(182.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, accents.electric.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .clickable { onOpenSimMode(0) }
            ) {
                Image(
                    painter = painterResource(R.drawable.img_grid_hero),
                    contentDescription = "3D Electrical Grid Station",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE806101F), Color(0x9906101F), Color(0x3306101F))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = accents.orange,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "OFFLINE • URDU + ENGLISH",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF06101F),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        "Explore Live 3D Substation",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        "گرڈ اسٹیشن انجینئرنگ، ٹرانسفارمر ٹیسٹنگ، بیٹری اور تھری ڈی سمیولیٹر",
                        style = urduTextStyle(13.5f, accents.fontScale),
                        color = Color(0xFFD6E6FA),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Global Search Bar Trigger
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenSearch)
                    .testTag("home_search_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = accents.electric)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Search lessons, CT/PT, formulas, MCQs (EN / اردو)…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick Language Switcher (English / اردو RTL / Bilingual)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageMode.entries.forEach { mode ->
                    val lbl = when (mode) {
                        LanguageMode.ENGLISH -> "English"
                        LanguageMode.URDU -> "اردو (RTL)"
                        LanguageMode.BILINGUAL -> "EN + اردو"
                    }
                    FilterChip(
                        selected = languageMode == mode,
                        onClick = { onSelectLanguage(mode) },
                        modifier = Modifier.weight(1f).testTag("home_lang_${mode.name}"),
                        label = { Text(lbl, maxLines = 1) }
                    )
                }
            }
        }

        // Progress & Offline Status Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accents.cardBorder, RoundedCornerShape(18.dp))
                    .clickable { onOpenBookmarks() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize(),
                            color = accents.green,
                            trackColor = accents.green.copy(alpha = 0.16f),
                            strokeWidth = 6.dp
                        )
                        Text(
                            "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = accents.green
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Learning Progress", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$completedCount / $totalLessons Lessons Completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MiniStat(Icons.Default.CloudDone, "$offlineCount Offline", accents.electric)
                            MiniStat(Icons.Default.Bookmark, "$bookmarkCount Saved", accents.orange)
                        }
                    }
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accents.green.copy(alpha = 0.7f))
                }
            }
        }

        // Voltage-Level Quick Access Chips
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VoltageCard("132kV", "Primary Hub", accents.electric, Modifier.weight(1f)) { onOpenLesson("gs_04") }
                VoltageCard("220kV", "Regional Grid", accents.orange, Modifier.weight(1f)) { onOpenLesson("gs_05") }
                VoltageCard("500kV", "EHV Backbone", accents.green, Modifier.weight(1f)) { onOpenLesson("gs_06") }
            }
        }

        // Complete Modules Grid (2 columns)
        item {
            Text(
                "Engineering Modules",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                modules.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { tile ->
                            ModuleTileCard(tile, Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Safety Disclaimer Footer
        item {
            Surface(
                color = accents.red.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accents.red.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Warning, contentDescription = "Safety", tint = accents.red, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Safety & Standards Notice", style = MaterialTheme.typography.labelLarge, color = accents.red)
                        Text(
                            "Educational guidance only. Always verify ratings, test limits, and battery SG criteria against manufacturer manuals, IEEE/IEC standards, approved SOPs, LOTO isolation & earthing rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoltageCard(kv: String, sub: String, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(kv, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun ModuleTileCard(tile: DashboardModuleTile, modifier: Modifier = Modifier) {
    val accents = LocalGridAccents.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, accents.cardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = tile.onClick)
            .testTag(tile.tag)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tile.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(tile.icon, contentDescription = tile.titleEn, tint = tile.accent, modifier = Modifier.size(21.dp))
            }
            Text(tile.titleEn, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                tile.titleUr,
                style = urduTextStyle(12.5f, accents.fontScale),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(tile.subtitle, style = MaterialTheme.typography.labelSmall, color = tile.accent, maxLines = 1)
        }
    }
}

@Composable
private fun MiniStat(icon: ImageVector, label: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}
