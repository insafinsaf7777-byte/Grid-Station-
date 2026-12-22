package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle
import kotlin.math.sqrt

data class SldState(
    val lineIsoClosed: Boolean = true,
    val hvCbClosed: Boolean = true,
    val busCouplerClosed: Boolean = false,
    val txHvCbClosed: Boolean = true,
    val lvIncomerClosed: Boolean = true,
    val feeder1Closed: Boolean = true,
    val feeder2Closed: Boolean = true,
    val feeder3Closed: Boolean = true,
    val capBankClosed: Boolean = true,
    val earthSwitchClosed: Boolean = false,
    val oltcTap: Int = 9, // 1..17 (9 = nominal)
    val activeFault: String? = null,
    val lastWarning: String? = null
)

@Composable
fun SldSimulatorScreen(modifier: Modifier = Modifier) {
    val accents = LocalGridAccents.current
    var state by remember { mutableStateOf(SldState()) }
    var tickCount by remember { mutableIntStateOf(0) }

    val anim = rememberInfiniteTransition(label = "sld_flow")
    val flowPhase by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    // Derived live electrical telemetry
    val hvEnergized = state.lineIsoClosed && !state.earthSwitchClosed
    val bus132Energized = hvEnergized && state.hvCbClosed
    val txEnergized = bus132Energized && state.txHvCbClosed
    val bus11Energized = txEnergized && state.lvIncomerClosed && state.activeFault == null

    val tapFactor = 1.0 + (state.oltcTap - 9) * 0.0125
    val v132 = if (hvEnergized) 132.0 else 0.0
    val v11 = if (bus11Energized) (11.0 * tapFactor) else 0.0
    val activeFeeders = listOf(state.feeder1Closed, state.feeder2Closed, state.feeder3Closed).count { it }
    val mw = if (bus11Energized) activeFeeders * 6.4 else 0.0
    val baseMvar = if (bus11Energized) activeFeeders * 3.1 else 0.0
    val capMvar = if (bus11Energized && state.capBankClosed) 3.6 else 0.0
    val netMvar = (baseMvar - capMvar).coerceAtLeast(0.4)
    val mva = if (mw > 0) sqrt(mw * mw + netMvar * netMvar) else 0.0
    val pf = if (mva > 0) mw / mva else 0.0
    val current132 = if (v132 > 0 && mva > 0) (mva * 1000.0) / (sqrt(3.0) * v132) else 0.0
    val freq = if (hvEnergized && state.activeFault == null) 50.00 else if (state.activeFault != null) 49.84 else 0.0

    fun tryToggleLineIso() {
        if (state.hvCbClosed && state.lineIsoClosed) {
            state = state.copy(lastWarning = "INTERLOCK BLOCK: Open 132kV SF6 CB before opening Line Isolator! پہلے سرکٹ بریکر کھولیں۔")
            return
        }
        if (state.earthSwitchClosed && !state.lineIsoClosed) {
            state = state.copy(lastWarning = "INTERLOCK BLOCK: Open Earth Switch before closing Line Isolator! پہلے ارتھ سوئچ کھولیں۔")
            return
        }
        state = state.copy(lineIsoClosed = !state.lineIsoClosed, lastWarning = null)
        tickCount++
    }

    fun tryToggleEarthSwitch() {
        if (state.lineIsoClosed) {
            state = state.copy(lastWarning = "SAFETY BLOCK: Cannot close Earth Switch on energized line! پہلے آئسولیٹر کھولیں۔")
            return
        }
        state = state.copy(earthSwitchClosed = !state.earthSwitchClosed, lastWarning = null)
    }

    fun injectFault(name: String, tripHv: Boolean, tripLv: Boolean) {
        state = state.copy(
            activeFault = name,
            hvCbClosed = if (tripHv) false else state.hvCbClosed,
            txHvCbClosed = if (tripLv) false else state.txHvCbClosed,
            lvIncomerClosed = if (tripLv) false else state.lvIncomerClosed,
            lastWarning = "FAULT TRIP: $name — Investigate cause before resetting Lockout (86)!"
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = accents.orange.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accents.orange.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Warning", tint = accents.orange, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "EDUCATIONAL SIMULATION ONLY • Never connected to real SCADA or live switchgear.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Live Telemetry Strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TelemetryBox("132kV", String.format("%.1f kV", v132), accents.electric, Modifier.weight(1f))
                TelemetryBox("11kV", String.format("%.2f kV", v11), accents.orange, Modifier.weight(1f))
                TelemetryBox("LOAD", String.format("%.1f MW", mw), accents.green, Modifier.weight(1f))
                TelemetryBox("PF", String.format("%.2f", pf), accents.amber, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TelemetryBox("HV AMP", String.format("%.1f A", current132), accents.electric, Modifier.weight(1f))
                TelemetryBox("MVAR", String.format("%.1f", netMvar), accents.phaseB, Modifier.weight(1f))
                TelemetryBox("MVA", String.format("%.1f", mva), accents.orange, Modifier.weight(1f))
                TelemetryBox("FREQ", String.format("%.2f Hz", freq), if (state.activeFault != null) accents.red else accents.green, Modifier.weight(1f))
            }
        }

        // Active Alarm Banner
        if (state.activeFault != null || state.lastWarning != null) {
            item {
                val isFault = state.activeFault != null
                val col = if (isFault) accents.red else accents.amber
                Surface(
                    color = col.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, col, RoundedCornerShape(14.dp))
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            text = if (isFault) "ACTIVE ALARM • ${state.activeFault}" else "INTERLOCK ADVISORY",
                            style = MaterialTheme.typography.titleSmall,
                            color = col
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.lastWarning ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Interactive Canvas SLD Diagram
        item {
            val bg = if (accents.isDark) Color(0xFF061121) else Color(0xFFEDF3FA)
            val txtArgb = if (accents.isDark) android.graphics.Color.rgb(230, 240, 255) else android.graphics.Color.rgb(12, 34, 62)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg)
                    .border(1.dp, accents.cardBorder, RoundedCornerShape(18.dp))
                    .padding(10.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val lineY = h * 0.34f
                    val live132 = if (hvEnergized) accents.electric else Color.Gray
                    val liveBus = if (bus132Energized) accents.orange else Color.Gray
                    val live11 = if (bus11Energized) accents.green else Color.Gray

                    // 132kV Feeder to Busbar
                    drawLine(live132, Offset(w * 0.05f, lineY), Offset(w * 0.56f, lineY), strokeWidth = 5f)
                    if (bus132Energized) {
                        for (k in 0..3) {
                            val px = w * (0.05f + ((flowPhase + k * 0.25f) % 1f) * 0.50f)
                            drawCircle(Color.White, 5f, Offset(px, lineY))
                        }
                    }

                    // 132kV Main & Transfer Busbar
                    drawLine(liveBus, Offset(w * 0.56f, h * 0.14f), Offset(w * 0.56f, h * 0.62f), strokeWidth = 9f)
                    // Tx path
                    drawLine(if (txEnergized) accents.orange else Color.Gray, Offset(w * 0.56f, lineY), Offset(w * 0.80f, lineY), strokeWidth = 5f)
                    // 11kV Bus
                    drawLine(live11, Offset(w * 0.80f, h * 0.14f), Offset(w * 0.80f, h * 0.86f), strokeWidth = 8f)

                    // LA drop
                    val lax = w * 0.16f
                    drawLine(accents.orange, Offset(lax, lineY), Offset(lax, lineY + 46f), strokeWidth = 3f)
                    drawRect(accents.orange, Offset(lax - 8f, lineY + 18f), Size(16f, 18f), style = Stroke(3f))

                    // Isolator
                    val isox = w * 0.27f
                    drawLine(
                        if (state.lineIsoClosed) accents.electric else accents.red,
                        Offset(isox - 12f, lineY),
                        Offset(isox + 12f, if (state.lineIsoClosed) lineY else lineY - 18f),
                        strokeWidth = 5f
                    )
                    // Earth switch indicator
                    if (state.earthSwitchClosed) {
                        drawLine(accents.amber, Offset(isox + 20f, lineY), Offset(isox + 20f, lineY + 42f), strokeWidth = 4f)
                    }

                    // CT ring
                    val ctx = w * 0.37f
                    drawCircle(accents.electric, 12f, Offset(ctx, lineY), style = Stroke(3.5f))

                    // 132kV SF6 CB
                    val cbx = w * 0.47f
                    val cbCol = if (state.hvCbClosed) accents.green else accents.red
                    drawRect(cbCol.copy(alpha = 0.28f), Offset(cbx - 14f, lineY - 14f), Size(28f, 28f))
                    drawRect(cbCol, Offset(cbx - 14f, lineY - 14f), Size(28f, 28f), style = Stroke(3.5f))

                    // Power Transformer
                    val txx = w * 0.68f
                    drawCircle(accents.orange.copy(alpha = 0.2f), 19f, Offset(txx - 9f, lineY))
                    drawCircle(accents.orange, 19f, Offset(txx - 9f, lineY), style = Stroke(3.5f))
                    drawCircle(accents.electric, 19f, Offset(txx + 10f, lineY), style = Stroke(3.5f))

                    // 11kV Outgoing Feeders + Cap Bank
                    val outs = listOf(
                        Triple(0.22f, "F1", state.feeder1Closed),
                        Triple(0.42f, "F2", state.feeder2Closed),
                        Triple(0.62f, "F3", state.feeder3Closed),
                        Triple(0.80f, "CAP", state.capBankClosed)
                    )
                    outs.forEach { (fy, lbl, closed) ->
                        val yy = h * fy
                        val fCol = if (bus11Energized && closed) accents.green else if (!closed) accents.red else Color.Gray
                        drawLine(fCol, Offset(w * 0.80f, yy), Offset(w * 0.94f, yy), strokeWidth = 4f)
                        if (bus11Energized && closed) {
                            val px = w * (0.81f + flowPhase * 0.12f)
                            drawCircle(Color.White, 4f, Offset(px, yy))
                        }
                        drawContext.canvas.nativeCanvas.drawText(
                            lbl, w * 0.955f, yy + 7f,
                            android.graphics.Paint().apply {
                                color = txtArgb; textSize = 20f; isAntiAlias = true; isFakeBoldText = true
                            }
                        )
                    }

                    // Labels
                    val paint = android.graphics.Paint().apply {
                        color = txtArgb; textSize = 18f; isAntiAlias = true; isFakeBoldText = true; textAlign = android.graphics.Paint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText("132kV IN", w * 0.08f, lineY - 22f, paint)
                    drawContext.canvas.nativeCanvas.drawText("LA", lax, lineY + 66f, paint)
                    drawContext.canvas.nativeCanvas.drawText("ISO", isox, lineY - 28f, paint)
                    drawContext.canvas.nativeCanvas.drawText("CT", ctx, lineY + 34f, paint)
                    drawContext.canvas.nativeCanvas.drawText("SF6 CB", cbx, lineY + 34f, paint)
                    drawContext.canvas.nativeCanvas.drawText("TX T${state.oltcTap}", txx, lineY + 42f, paint)
                    drawContext.canvas.nativeCanvas.drawText("11kV BUS", w * 0.80f, h * 0.09f, paint)
                }
            }
        }

        // Switching Control Panel
        item {
            Text(
                text = "Simulated Switching Controls",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "آپریٹنگ پریکٹس: لوڈ پر آئسولیٹر کھولنے کی کوشش پر انٹرلاک وارننگ دکھائی جائے گی",
                style = urduTextStyle(13f, accents.fontScale),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwitchChip("Line ISO", state.lineIsoClosed, "sld_iso_btn") { tryToggleLineIso() }
                SwitchChip("Earth SW", state.earthSwitchClosed, "sld_es_btn") { tryToggleEarthSwitch() }
                SwitchChip("132kV CB", state.hvCbClosed, "sld_hv_cb_btn") {
                    if (state.activeFault != null) state = state.copy(lastWarning = "Reset Lockout (86) before closing CB!")
                    else state = state.copy(hvCbClosed = !state.hvCbClosed, lastWarning = null)
                }
                SwitchChip("Tx HV CB", state.txHvCbClosed, "sld_tx_cb_btn") {
                    if (state.activeFault != null) state = state.copy(lastWarning = "Reset Lockout (86) before closing Tx CB!")
                    else state = state.copy(txHvCbClosed = !state.txHvCbClosed, lastWarning = null)
                }
                SwitchChip("11kV Incomer", state.lvIncomerClosed, "sld_lv_cb_btn") {
                    state = state.copy(lvIncomerClosed = !state.lvIncomerClosed, lastWarning = null)
                }
                SwitchChip("Bus Coupler", state.busCouplerClosed, "sld_coupler_btn") {
                    state = state.copy(busCouplerClosed = !state.busCouplerClosed)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwitchChip("Feeder 1", state.feeder1Closed, "sld_f1_btn") { state = state.copy(feeder1Closed = !state.feeder1Closed) }
                SwitchChip("Feeder 2", state.feeder2Closed, "sld_f2_btn") { state = state.copy(feeder2Closed = !state.feeder2Closed) }
                SwitchChip("Feeder 3", state.feeder3Closed, "sld_f3_btn") { state = state.copy(feeder3Closed = !state.feeder3Closed) }
                SwitchChip("Cap Bank 3.6MVAR", state.capBankClosed, "sld_cap_btn") { state = state.copy(capBankClosed = !state.capBankClosed) }
            }
        }

        // OLTC Tap Control
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accents.cardBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("OLTC Tap Position", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Tap ${state.oltcTap} / 17  •  ${String.format("%+.2f%%", (state.oltcTap - 9) * 1.25)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.electric
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { if (state.oltcTap > 1) state = state.copy(oltcTap = state.oltcTap - 1) },
                            modifier = Modifier.testTag("oltc_down_btn")
                        ) { Icon(Icons.Default.Remove, contentDescription = "Lower tap") }
                        OutlinedButton(
                            onClick = { if (state.oltcTap < 17) state = state.copy(oltcTap = state.oltcTap + 1) },
                            modifier = Modifier.testTag("oltc_up_btn")
                        ) { Icon(Icons.Default.Add, contentDescription = "Raise tap") }
                    }
                }
            }
        }

        // Fault Injection & Reset
        item {
            Text("Simulate Faults & Relay Alarms", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FaultBtn("OC 50/51") { injectFault("Overcurrent (50/51) Trip", false, true) }
                FaultBtn("EF 50N/51N") { injectFault("Earth Fault (50N/51N) Trip", false, true) }
                FaultBtn("Diff 87T") { injectFault("Transformer Differential (87T) Lockout 86", true, true) }
                FaultBtn("Buchholz") { injectFault("Buchholz Surge Trip + Lockout 86", true, true) }
                FaultBtn("SF6 Low") { state = state.copy(activeFault = "SF6 Stage-1 Low Gas Alarm", lastWarning = "SF6 density low — CB lockout armed if Stage-2 reached.") }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { state = SldState() },
                colors = ButtonDefaults.buttonColors(containerColor = accents.electric, contentColor = Color(0xFF06101F)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sld_reset_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset")
                Spacer(Modifier.width(8.dp))
                Text("Acknowledge, Clear Faults & Restore Normal SLD")
            }
        }
    }
}

@Composable
private fun TelemetryBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    val accents = LocalGridAccents.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SwitchChip(label: String, closed: Boolean, tag: String, onClick: () -> Unit) {
    val accents = LocalGridAccents.current
    FilterChip(
        selected = closed,
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (closed) accents.green else accents.red)
                )
                Spacer(Modifier.width(6.dp))
                Text("$label (${if (closed) "ON" else "OFF"})")
            }
        }
    )
}

@Composable
private fun FaultBtn(label: String, onClick: () -> Unit) {
    val accents = LocalGridAccents.current
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(48.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = accents.red)
    ) {
        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(label)
    }
}
