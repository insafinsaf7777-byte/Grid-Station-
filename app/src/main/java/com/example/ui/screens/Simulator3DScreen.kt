package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.SimulatorEquipmentInfo
import com.example.ui.components.GridStation3DCanvas
import com.example.ui.components.GridYardPreset
import com.example.ui.components.TechnicalDiagramCard
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle

@Composable
fun Simulator3DScreen(
    initialYard: GridYardPreset = GridYardPreset.KV_132,
    lightweightDefault: Boolean = false,
    onToggleLightweight: (Boolean) -> Unit = {},
    onOpenLesson: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accents = LocalGridAccents.current
    var yard by remember { mutableStateOf(initialYard) }
    var yaw by remember { mutableFloatStateOf(-34f) }
    var pitch by remember { mutableFloatStateOf(28f) }
    var zoom by remember { mutableFloatStateOf(1.12f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var showFlow by remember { mutableStateOf(true) }
    var lightweight by remember(lightweightDefault) { mutableStateOf(lightweightDefault) }
    var selectedEquipment by remember { mutableStateOf<SimulatorEquipmentInfo?>(null) }

    // Interactive Engineering Simulation State (Module 7)
    var loadPct by remember { mutableFloatStateOf(65f) }
    var cbClosed by remember { mutableStateOf(true) }
    var isoClosed by remember { mutableStateOf(true) }
    var faultActive by remember { mutableStateOf(false) }
    var relayMessage by remember { mutableStateOf<String?>(null) }

    val baseMva = when (yard) {
        GridYardPreset.KV_500 -> 500.0
        GridYardPreset.KV_220 -> 160.0
        else -> 40.0
    }
    val hvKv = when (yard) {
        GridYardPreset.KV_500 -> 500.0
        GridYardPreset.KV_220 -> 220.0
        else -> 132.0
    }
    val liveMva = if (cbClosed && isoClosed) baseMva * (loadPct / 100.0) else 0.0
    val liveHvAmps = if (liveMva > 0) (liveMva * 1000.0) / (1.73205 * hvKv) else 0.0
    val liveLvAmps = if (yard == GridYardPreset.KV_132 && liveMva > 0) (liveMva * 1000.0) / (1.73205 * 11.0) else 0.0
    val ctSec5A = liveHvAmps * (5.0 / 1200.0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Yard selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GridYardPreset.entries.forEach { preset ->
                FilterChip(
                    selected = yard == preset,
                    onClick = {
                        yard = preset
                        selectedEquipment = null
                        yaw = -34f; pitch = 28f; zoom = 1.12f; pan = Offset.Zero
                    },
                    modifier = Modifier.testTag("yard_${preset.name}"),
                    label = { Text(preset.label) }
                )
            }
        }

        // Interactive 3D Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF040D1A), Color(0xFF0B1F3A), Color(0xFF071529))
                    )
                )
                .border(1.dp, accents.electric.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
        ) {
            GridStation3DCanvas(
                yard = yard,
                yawDeg = yaw,
                pitchDeg = pitch,
                zoom = zoom,
                panOffset = pan,
                lightweightMode = lightweight,
                showFlow = showFlow && cbClosed && isoClosed && !faultActive,
                cbClosed = cbClosed,
                isoClosed = isoClosed,
                faultActive = faultActive,
                onTransformGesture = { dyaw, dpitch, zFactor, panDelta ->
                    yaw = (yaw + dyaw) % 360f
                    pitch = (pitch + dpitch).coerceIn(8f, 82f)
                    zoom = (zoom * zFactor).coerceIn(0.65f, 2.3f)
                    pan = Offset(
                        (pan.x + panDelta.x).coerceIn(-160f, 160f),
                        (pan.y + panDelta.y).coerceIn(-120f, 120f)
                    )
                },
                onSelectEquipment = { selectedEquipment = it }
            )

            // Top overlay badge
            Surface(
                color = Color(0xCC06101F),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ViewInAr, contentDescription = null, tint = accents.electric, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${yard.kVLabel} • ${if (lightweight) "Lite 3D" else "Full 3D"} • Drag/Pinch/Tap",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            // Camera control buttons bottom-right (accessible 48dp touch targets)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = { zoom = (zoom * 1.18f).coerceAtMost(2.3f) },
                    modifier = Modifier.testTag("sim3d_zoom_in")
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xCC0A192F)) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = accents.electric, modifier = Modifier.padding(6.dp).size(18.dp))
                    }
                }
                IconButton(
                    onClick = { zoom = (zoom * 0.84f).coerceAtLeast(0.65f) },
                    modifier = Modifier.testTag("sim3d_zoom_out")
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xCC0A192F)) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = accents.electric, modifier = Modifier.padding(6.dp).size(18.dp))
                    }
                }
                IconButton(
                    onClick = { yaw = (yaw + 45f) % 360f },
                    modifier = Modifier.testTag("sim3d_rotate")
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xCC0A192F)) {
                        Icon(Icons.Default.RotateRight, contentDescription = "Rotate 45 degrees", tint = accents.orange, modifier = Modifier.padding(6.dp).size(18.dp))
                    }
                }
                IconButton(
                    onClick = { yaw = -34f; pitch = 28f; zoom = 1.12f; pan = Offset.Zero },
                    modifier = Modifier.testTag("sim3d_reset")
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xCC0A192F)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset camera", tint = Color.White, modifier = Modifier.padding(6.dp).size(18.dp))
                    }
                }
            }
        }

        // Mode & Flow Toggles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = showFlow,
                onClick = { showFlow = !showFlow },
                label = { Text("R-Y-B Power Flow") },
                leadingIcon = { Icon(Icons.Default.ElectricBolt, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            FilterChip(
                selected = lightweight,
                onClick = {
                    lightweight = !lightweight
                    onToggleLightweight(lightweight)
                },
                label = { Text(if (lightweight) "Lightweight 3D ON" else "Lightweight 3D") }
            )
            FilterChip(
                selected = pitch > 70f,
                onClick = { pitch = if (pitch > 70f) 28f else 78f },
                label = { Text("Top Plan View") }
            )
        }

        // Interactive Load, Switching Interlock & Fault Simulation Panel (Module 7)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, if (faultActive) accents.red else accents.cardBorder, RoundedCornerShape(16.dp))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Live Engineering Operation • ${yard.kVLabel}",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (faultActive) accents.red else accents.electric
                )
                Text(
                    "سلائیڈر سے لوڈ بدلیں، بریکر/آئسولیٹر چلائیں اور فالٹ ٹرپنگ ڈیمو دیکھیں",
                    style = urduTextStyle(12.5f, accents.fontScale),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Load: ${loadPct.toInt()}% (${String.format("%.1f", liveMva)} MVA)  •  HV: ${String.format("%.1f", liveHvAmps)} A" +
                        (if (yard == GridYardPreset.KV_132) "  •  11kV Cable: ${String.format("%.0f", liveLvAmps)} A" else "") +
                        "  •  CT Sec (1200/5): ${String.format("%.2f", ctSec5A)} A",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Slider(
                    value = loadPct,
                    onValueChange = {
                        loadPct = it
                        if (it > 115f && cbClosed && !faultActive) {
                            relayMessage = "ALERT: ${it.toInt()}% overload! Check cooling.\nخبردار: لوڈ ${it.toInt()}% ہے، کولنگ اور ریلے مانیٹر کریں۔"
                        } else if (!faultActive) {
                            relayMessage = null
                        }
                    },
                    valueRange = 20f..130f
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = cbClosed,
                        onClick = {
                            if (!cbClosed && !isoClosed) {
                                relayMessage = "INTERLOCK: Close Isolator first.\nانٹرلاک: پہلے آئسولیٹر بند کریں۔"
                            } else {
                                cbClosed = !cbClosed
                                if (cbClosed) faultActive = false
                                relayMessage = if (cbClosed) {
                                    "CB CLOSED: Bay energized.\nبریکر بند ہو گیا: سپلائی چالو ہے۔"
                                } else {
                                    "CB OPENED: Safe to operate off-load Isolator.\nبریکر کھل گیا: اب آئسولیٹر کھولنا محفوظ ہے۔"
                                }
                            }
                        },
                        modifier = Modifier.testTag("sim3d_toggle_cb"),
                        label = { Text(if (cbClosed) "CB: CLOSED" else "CB: OPEN") }
                    )
                    FilterChip(
                        selected = isoClosed,
                        onClick = {
                            if (cbClosed) {
                                relayMessage = "INTERLOCK BLOCKED! Isolator is OFF-LOAD ONLY. Open SF6 CB first!\nانٹرلاک بندش! لوڈ پر آئسولیٹر نہیں کھل سکتا۔ پہلے بریکر کھولیں۔"
                            } else {
                                isoClosed = !isoClosed
                                relayMessage = if (isoClosed) {
                                    "Isolator CLOSED (off-load).\nآئسولیٹر بند کر دیا گیا۔"
                                } else {
                                    "Isolator OPEN — visible air gap.\nآئسولیٹر کھل گیا: واضح حفاظتی گیپ بن گیا۔"
                                }
                            }
                        },
                        modifier = Modifier.testTag("sim3d_toggle_iso"),
                        label = { Text(if (isoClosed) "ISO: CLOSED" else "ISO: OPEN") }
                    )
                    Button(
                        onClick = {
                            faultActive = true
                            cbClosed = false
                            relayMessage = "FAULT TRIP: CT sent high I_sc → Relay 50/51 & 87T tripped SF6 CB (~35 ms)!\nفالٹ ٹرپ: سی ٹی نے ریلے کو سگنل دیا اور ریلے نے بریکر کھولا۔ سی ٹی خود ٹرپ نہیں ہوتا!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accents.red, contentColor = Color.White),
                        modifier = Modifier.height(48.dp).testTag("sim3d_fault_btn")
                    ) {
                        Text("Simulate Fault")
                    }
                    if (faultActive || !cbClosed || !isoClosed) {
                        Button(
                            onClick = {
                                faultActive = false
                                isoClosed = true
                                cbClosed = true
                                relayMessage = "Bay reset & re-energized cleanly.\nبے ری سیٹ اور دوبارہ چالو کر دیا گیا۔"
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Reset")
                        }
                    }
                }
                relayMessage?.let { msg ->
                    Surface(
                        color = if (faultActive || msg.contains("BLOCKED") || msg.contains("ALERT")) accents.red.copy(alpha = 0.14f) else accents.green.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }

        // Selected equipment inspector OR quick legend hint
        selectedEquipment?.let { info ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accents.electric.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${info.shortTag} • ${info.nameEn}",
                                style = MaterialTheme.typography.titleMedium,
                                color = accents.electric
                            )
                            Text(
                                info.nameUr,
                                style = urduTextStyle(15f, accents.fontScale, bold = true),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { selectedEquipment = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close inspector")
                        }
                    }
                    Surface(
                        color = accents.orange.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "Ratings: ${info.rating}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.orange,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Text(info.descriptionEn, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        info.descriptionUr,
                        style = urduTextStyle(14f, accents.fontScale),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TechnicalDiagramCard(info.diagramType, info.shortTag)
                    info.linkedLessonId?.let { lid ->
                        Button(
                            onClick = { onOpenLesson(lid) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Open Complete Bilingual Lesson")
                        }
                    }
                }
            }
        } ?: run {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "Tap any 3D equipment block to inspect ratings, Urdu/English notes & schematic diagram.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "کسی بھی تھری ڈی آلے پر ٹیپ کریں تاکہ اس کی تفصیل، اردو وضاحت، ریٹنگ اور ڈایاگرام دیکھ سکیں۔",
                        style = urduTextStyle(13.5f, accents.fontScale),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Tip: Drag to rotate 360° • Pinch to zoom • Switchyards: 132kV / 220kV / 500kV / 3D Capacitor Bank.",
                        style = MaterialTheme.typography.labelSmall,
                        color = accents.electric
                    )
                }
            }
        }
    }
}

@Composable
fun SimulatorHubScreen(
    initialMode: Int = 0, // 0 = 3D, 1 = SLD
    lightweight3D: Boolean,
    onToggleLightweight3D: (Boolean) -> Unit,
    onOpenLesson: (String) -> Unit
) {
    var tab by remember(initialMode) { mutableStateOf(initialMode) }
    val accents = LocalGridAccents.current
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = tab == 0,
                onClick = { tab = 0 },
                modifier = Modifier.weight(1f).testTag("sim_tab_3d"),
                label = { Text("3D Grid Station", maxLines = 1) }
            )
            FilterChip(
                selected = tab == 1,
                onClick = { tab = 1 },
                modifier = Modifier.weight(1f).testTag("sim_tab_sld"),
                label = { Text("132kV/11kV SLD", maxLines = 1) }
            )
        }
        if (tab == 0) {
            Simulator3DScreen(
                lightweightDefault = lightweight3D,
                onToggleLightweight = onToggleLightweight3D,
                onOpenLesson = onOpenLesson
            )
        } else {
            SldSimulatorScreen()
        }
    }
}
