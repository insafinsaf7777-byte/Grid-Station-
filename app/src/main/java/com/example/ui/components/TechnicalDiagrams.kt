package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.data.model.DiagramType
import com.example.ui.theme.LocalGridAccents

/**
 * Crisp schematic engineering diagrams drawn natively with Compose Canvas
 * matching theme tokens for dark navy or light blueprint viewing.
 */
@Composable
fun TechnicalDiagramCard(
    diagramType: DiagramType,
    caption: String,
    modifier: Modifier = Modifier
) {
    val accents = LocalGridAccents.current
    val bgColor = if (accents.isDark) Color(0xFF071324) else Color(0xFFEDF3FA)
    val lineColor = if (accents.isDark) Color(0xFFD6E6FA) else Color(0xFF0F294A)
    val mutedGrid = if (accents.isDark) Color(0xFF132845) else Color(0xFFD3DFEE)
    val textArgb = if (accents.isDark) android.graphics.Color.rgb(214, 232, 250) else android.graphics.Color.rgb(12, 34, 62)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, accents.cardBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accents.electric)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "TECHNICAL SCHEMATIC • $caption",
                style = MaterialTheme.typography.labelSmall,
                color = accents.electric
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawBlueprintGrid(mutedGrid)
                when (diagramType) {
                    DiagramType.SLD_132KV -> drawSld132(lineColor, accents.electric, accents.orange, accents.green, textArgb)
                    DiagramType.GRID_FLOW_500KV -> drawGridFlow500(lineColor, accents.electric, accents.orange, accents.green, accents.phaseR, accents.phaseY, accents.phaseB, textArgb)
                    DiagramType.BUSBAR_DOUBLE -> drawDoubleBusbar(lineColor, accents.electric, accents.orange, accents.green, textArgb)
                    DiagramType.POWER_TRANSFORMER -> drawPowerTransformer(lineColor, accents.electric, accents.orange, accents.green, textArgb)
                    DiagramType.OLTC_BUCHHOLZ -> drawOltcBuchholz(lineColor, accents.electric, accents.orange, accents.red, accents.amber, textArgb)
                    DiagramType.TRANSFORMER_TESTING_SET -> drawTestingSet(lineColor, accents.electric, accents.orange, accents.green, textArgb)
                    DiagramType.CAPACITOR_BANK -> drawCapacitorBank(lineColor, accents.electric, accents.green, accents.orange, textArgb)
                    DiagramType.BATTERY_CHARGER -> drawBatteryCharger(lineColor, accents.electric, accents.green, accents.orange, accents.red, textArgb)
                    DiagramType.RECTIFIER_BRIDGE -> drawRectifierBridge(lineColor, accents.electric, accents.orange, accents.green, textArgb)
                    DiagramType.CT_PT_CIRCUIT -> drawCtPtCircuit(lineColor, accents.electric, accents.red, accents.amber, textArgb)
                    DiagramType.SF6_BREAKER -> drawSf6Breaker(lineColor, accents.electric, accents.green, accents.orange, textArgb)
                    DiagramType.EARTHING_GRID -> drawEarthingGrid(lineColor, accents.green, accents.orange, accents.electric, textArgb)
                    DiagramType.PROTECTION_SCHEME -> drawProtectionScheme(lineColor, accents.electric, accents.red, accents.orange, accents.green, textArgb)
                    DiagramType.WAVE_TRAP_CVT -> drawWaveTrapCvt(lineColor, accents.electric, accents.orange, accents.green, textArgb)
                    DiagramType.CABLE_XLPE -> drawCableXlpe(lineColor, accents.electric, accents.orange, accents.green, accents.amber, accents.red, textArgb)
                    DiagramType.BREAKER_RATINGS_252KV -> drawBreakerRatings252(lineColor, accents.electric, accents.orange, accents.green, accents.red, accents.amber, textArgb)
                }
            }
        }
    }
}

private fun DrawScope.drawBlueprintGrid(gridColor: Color) {
    val step = 28f
    var x = 0f
    while (x <= size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

private fun DrawScope.label(text: String, x: Float, y: Float, colorArgb: Int, sizePx: Float = 24f, center: Boolean = true) {
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = colorArgb
            textSize = sizePx
            textAlign = if (center) android.graphics.Paint.Align.CENTER else android.graphics.Paint.Align.LEFT
            isFakeBoldText = true
        }
        drawText(text, x, y, paint)
    }
}

private fun DrawScope.drawSld132(line: Color, cyan: Color, orange: Color, green: Color, textC: Int) {
    val y = size.height * 0.45f
    val w = size.width
    val nodes = listOf(0.08f, 0.21f, 0.34f, 0.47f, 0.62f, 0.77f, 0.91f)
    val names = listOf("132kV", "LA", "ISO", "CT", "SF6 CB", "TX", "11kV")
    // Main trunk line
    drawLine(cyan, Offset(w * 0.05f, y), Offset(w * 0.95f, y), strokeWidth = 4f)
    // Busbar vertical accents
    drawLine(orange, Offset(w * 0.55f, y - 42f), Offset(w * 0.55f, y + 42f), strokeWidth = 8f)
    label("BUS", w * 0.55f, y - 52f, textC, 20f)

    nodes.forEachIndexed { i, fx ->
        val cx = w * fx
        when (i) {
            1 -> { // LA to earth
                drawLine(orange, Offset(cx, y), Offset(cx, y + 42f), strokeWidth = 3f)
                drawRect(orange, Offset(cx - 10f, y + 18f), Size(20f, 20f), style = Stroke(3f))
                drawLine(green, Offset(cx - 14f, y + 48f), Offset(cx + 14f, y + 48f), strokeWidth = 3f)
            }
            2 -> { // Isolator blade
                drawCircle(line, 5f, Offset(cx - 14f, y))
                drawCircle(line, 5f, Offset(cx + 14f, y))
                drawLine(orange, Offset(cx - 12f, y), Offset(cx + 10f, y - 16f), strokeWidth = 4f)
            }
            3 -> { // CT coil circle
                drawCircle(cyan, 14f, Offset(cx, y), style = Stroke(3.5f))
                drawCircle(cyan, 14f, Offset(cx + 14f, y), style = Stroke(3.5f))
            }
            4 -> { // CB box
                drawRect(green.copy(alpha = 0.2f), Offset(cx - 16f, y - 16f), Size(32f, 32f))
                drawRect(green, Offset(cx - 16f, y - 16f), Size(32f, 32f), style = Stroke(3.5f))
            }
            5 -> { // Transformer twin circles
                drawCircle(orange.copy(alpha = 0.18f), 20f, Offset(cx - 10f, y))
                drawCircle(orange, 20f, Offset(cx - 10f, y), style = Stroke(3.5f))
                drawCircle(cyan, 20f, Offset(cx + 12f, y), style = Stroke(3.5f))
            }
            6 -> { // Outgoing feeders
                drawLine(green, Offset(cx, y - 38f), Offset(cx, y + 38f), strokeWidth = 6f)
                listOf(-28f, 0f, 28f).forEach { dy ->
                    drawLine(green, Offset(cx, y + dy), Offset(w * 0.98f, y + dy), strokeWidth = 3f)
                }
            }
        }
        label(names[i], cx, y + 74f, textC, 21f)
    }
    label("132kV INCOMER  →  STEP-DOWN TX  →  11kV FEEDERS", w * 0.5f, 28f, textC, 21f)
}

private fun DrawScope.drawGridFlow500(line: Color, cyan: Color, orange: Color, green: Color, r: Color, yCol: Color, b: Color, textC: Int) {
    val w = size.width
    val h = size.height
    // Three-phase conductors R-Y-B
    listOf(r to h * 0.28f, yCol to h * 0.35f, b to h * 0.42f).forEachIndexed { idx, (c, yy) ->
        drawLine(c, Offset(w * 0.08f, yy), Offset(w * 0.92f, yy), strokeWidth = 4f)
        label(listOf("R", "Y", "B")[idx], w * 0.05f, yy + 7f, textC, 20f)
    }
    val stages = listOf(0.14f to "500kV\nEHV", 0.38f to "220kV\nGRID", 0.62f to "132kV\nHUB", 0.86f to "11kV\nFEED")
    stages.forEachIndexed { i, (fx, lbl) ->
        val cx = w * fx
        val boxCol = when (i) { 0 -> orange; 1 -> cyan; 2 -> line; else -> green }
        drawRoundRect(boxCol.copy(alpha = 0.16f), Offset(cx - 44f, h * 0.55f), Size(88f, 62f), CornerRadius(12f))
        drawRoundRect(boxCol, Offset(cx - 44f, h * 0.55f), Size(88f, 62f), CornerRadius(12f), style = Stroke(3f))
        val lines = lbl.split("\n")
        label(lines[0], cx, h * 0.68f, textC, 22f)
        label(lines[1], cx, h * 0.80f, textC, 18f)
        drawLine(boxCol, Offset(cx, h * 0.42f), Offset(cx, h * 0.55f), strokeWidth = 3f)
        if (i < stages.lastIndex) {
            val nextX = w * stages[i + 1].first - 44f
            drawLine(cyan, Offset(cx + 44f, h * 0.69f), Offset(nextX, h * 0.69f), strokeWidth = 4f)
        }
    }
    label("P = (V₁·V₂ / X) · sin δ   |   500kV → 11kV BULK FLOW", w * 0.5f, 26f, textC, 20f)
}

private fun DrawScope.drawDoubleBusbar(line: Color, cyan: Color, orange: Color, green: Color, textC: Int) {
    val w = size.width
    val h = size.height
    val mainY = h * 0.27f
    val transY = h * 0.53f
    drawLine(cyan, Offset(w * 0.08f, mainY), Offset(w * 0.92f, mainY), strokeWidth = 7f)
    drawLine(orange, Offset(w * 0.08f, transY), Offset(w * 0.92f, transY), strokeWidth = 7f)
    label("MAIN BUS", w * 0.19f, mainY - 14f, textC, 20f)
    label("TRANSFER BUS", w * 0.22f, transY - 14f, textC, 20f)

    // Bay 1, Bay 2, Bus Coupler
    val bays = listOf(0.38f to "BAY 1", 0.62f to "BAY 2", 0.84f to "COUPLER")
    bays.forEachIndexed { idx, (fx, lbl) ->
        val x = w * fx
        drawLine(line, Offset(x, mainY), Offset(x, if (idx == 2) transY else h * 0.82f), strokeWidth = 3.5f)
        val cbY = if (idx == 2) (mainY + transY) / 2f else h * 0.69f
        val cbCol = if (idx == 2) orange else green
        drawRect(cbCol.copy(alpha = 0.2f), Offset(x - 14f, cbY - 14f), Size(28f, 28f))
        drawRect(cbCol, Offset(x - 14f, cbY - 14f), Size(28f, 28f), style = Stroke(3f))
        if (idx != 2) {
            // Bypass dashed path to transfer bus
            drawLine(orange, Offset(x + 26f, transY), Offset(x + 26f, h * 0.78f), strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
            drawLine(orange, Offset(x, h * 0.78f), Offset(x + 26f, h * 0.78f), strokeWidth = 2.5f)
        }
        label(lbl, x, h * 0.92f, textC, 20f)
    }
}

private fun DrawScope.drawPowerTransformer(line: Color, cyan: Color, orange: Color, green: Color, textC: Int) {
    val w = size.width
    val h = size.height
    // Main tank
    val tankX = w * 0.30f
    val tankW = w * 0.40f
    val tankY = h * 0.38f
    val tankH = h * 0.48f
    drawRoundRect(line.copy(alpha = 0.12f), Offset(tankX, tankY), Size(tankW, tankH), CornerRadius(10f))
    drawRoundRect(line, Offset(tankX, tankY), Size(tankW, tankH), CornerRadius(10f), style = Stroke(4f))

    // Radiators left & right
    for (i in 0..2) {
        val rxL = tankX - 24f - i * 16f
        val rxR = tankX + tankW + 10f + i * 16f
        drawRoundRect(cyan, Offset(rxL, tankY + 18f), Size(10f, tankH - 36f), CornerRadius(4f), style = Stroke(2.5f))
        drawRoundRect(cyan, Offset(rxR, tankY + 18f), Size(10f, tankH - 36f), CornerRadius(4f), style = Stroke(2.5f))
    }
    // Conservator tank top left
    drawRoundRect(orange.copy(alpha = 0.2f), Offset(w * 0.14f, h * 0.12f), Size(w * 0.22f, 34f), CornerRadius(16f))
    drawRoundRect(orange, Offset(w * 0.14f, h * 0.12f), Size(w * 0.22f, 34f), CornerRadius(16f), style = Stroke(3f))
    // Pipe through Buchholz
    drawLine(orange, Offset(w * 0.28f, h * 0.12f + 34f), Offset(tankX + 36f, tankY), strokeWidth = 5f)
    drawCircle(green, 9f, Offset(tankX - 10f, tankY - 22f))
    label("CONSERVATOR", w * 0.25f, h * 0.08f, textC, 18f)
    label("BUCHHOLZ", tankX - 50f, tankY - 18f, textC, 16f)

    // Bushings HV & LV
    listOf(tankX + tankW * 0.28f, tankX + tankW * 0.50f, tankX + tankW * 0.72f).forEach { bx ->
        drawLine(orange, Offset(bx, tankY), Offset(bx, tankY - 46f), strokeWidth = 10f)
        drawLine(line, Offset(bx - 10f, tankY - 18f), Offset(bx + 10f, tankY - 18f), strokeWidth = 3f)
        drawLine(line, Offset(bx - 10f, tankY - 32f), Offset(bx + 10f, tankY - 32f), strokeWidth = 3f)
    }
    label("HV/LV BUSHINGS", w * 0.58f, h * 0.12f, textC, 18f)

    // Core & Copper Windings cutaway inside tank
    drawRect(orange.copy(alpha = 0.22f), Offset(tankX + 26f, tankY + 26f), Size(tankW - 52f, tankH - 52f), style = Stroke(3f))
    drawCircle(cyan, 22f, Offset(tankX + tankW * 0.36f, tankY + tankH * 0.52f), style = Stroke(4f))
    drawCircle(orange, 22f, Offset(tankX + tankW * 0.64f, tankY + tankH * 0.52f), style = Stroke(4f))
    label("CRGO CORE • Cu COILS", w * 0.5f, tankY + tankH + 28f, textC, 20f)
    label("RADIATORS", w * 0.13f, tankY + tankH * 0.55f, textC, 16f)
    label("FANS (ONAF)", w * 0.87f, tankY + tankH * 0.55f, textC, 16f)
}

private fun DrawScope.drawOltcBuchholz(line: Color, cyan: Color, orange: Color, red: Color, amber: Color, textC: Int) {
    val w = size.width
    val h = size.height
    drawRoundRect(line, Offset(w * 0.08f, h * 0.42f), Size(w * 0.28f, h * 0.44f), CornerRadius(10f), style = Stroke(3.5f))
    label("MAIN TANK", w * 0.22f, h * 0.67f, textC, 20f)

    // Sloped pipe
    drawLine(orange, Offset(w * 0.36f, h * 0.46f), Offset(w * 0.68f, h * 0.24f), strokeWidth = 10f)
    // Buchholz body
    drawRect(red.copy(alpha = 0.25f), Offset(w * 0.47f, h * 0.28f), Size(64f, 44f))
    drawRect(red, Offset(w * 0.47f, h * 0.28f), Size(64f, 44f), style = Stroke(3f))
    label("BUCHHOLZ", w * 0.52f, h * 0.18f, textC, 19f)
    label("Gas→Alarm | Surge→Trip", w * 0.52f, h * 0.52f, textC, 17f)

    // Conservator
    drawRoundRect(cyan, Offset(w * 0.68f, h * 0.10f), Size(w * 0.24f, 48f), CornerRadius(22f), style = Stroke(3.5f))
    label("CONSERVATOR", w * 0.80f, h * 0.27f, textC, 17f)
    // Breather pipe down
    drawLine(amber, Offset(w * 0.86f, h * 0.10f + 48f), Offset(w * 0.86f, h * 0.72f), strokeWidth = 4f)
    drawRect(amber.copy(alpha = 0.3f), Offset(w * 0.82f, h * 0.56f), Size(32f, 44f))
    label("SILICA GEL", w * 0.82f, h * 0.86f, textC, 18f)

    // PRD
    drawRect(orange, Offset(w * 0.16f, h * 0.32f), Size(38f, 18f), style = Stroke(3f))
    label("PRD", w * 0.19f, h * 0.27f, textC, 18f)
}

private fun DrawScope.drawTestingSet(line: Color, cyan: Color, orange: Color, green: Color, textC: Int) {
    val w = size.width
    val h = size.height
    drawRoundRect(cyan.copy(alpha = 0.16f), Offset(w * 0.08f, h * 0.32f), Size(w * 0.26f, 88f), CornerRadius(12f))
    drawRoundRect(cyan, Offset(w * 0.08f, h * 0.32f), Size(w * 0.26f, 88f), CornerRadius(12f), style = Stroke(3.5f))
    label("TEST SET", w * 0.21f, h * 0.52f, textC, 20f)
    label("5kV / TTR / TD", w * 0.21f, h * 0.65f, textC, 16f)

    drawRoundRect(orange.copy(alpha = 0.16f), Offset(w * 0.62f, h * 0.28f), Size(w * 0.28f, 108f), CornerRadius(12f))
    drawRoundRect(orange, Offset(w * 0.62f, h * 0.28f), Size(w * 0.28f, 108f), CornerRadius(12f), style = Stroke(3.5f))
    label("DUT (TX)", w * 0.76f, h * 0.50f, textC, 22f)
    label("HV • LV • GND", w * 0.76f, h * 0.65f, textC, 17f)

    drawLine(orange, Offset(w * 0.34f, h * 0.44f), Offset(w * 0.62f, h * 0.44f), strokeWidth = 4f)
    drawLine(green, Offset(w * 0.34f, h * 0.64f), Offset(w * 0.62f, h * 0.64f), strokeWidth = 4f)
    label("HV LEAD (ISOLATED)", w * 0.48f, h * 0.38f, textC, 16f)
    label("RETURN / GUARD", w * 0.48f, h * 0.74f, textC, 16f)
    label("DISCHARGE WINDING AFTER EVERY TEST!", w * 0.5f, h * 0.92f, textC, 18f)
}

private fun DrawScope.drawCapacitorBank(line: Color, cyan: Color, green: Color, orange: Color, textC: Int) {
    val w = size.width
    val h = size.height
    drawLine(cyan, Offset(w * 0.10f, h * 0.22f), Offset(w * 0.90f, h * 0.22f), strokeWidth = 6f)
    label("11kV / 33kV BUSBAR", w * 0.5f, h * 0.14f, textC, 20f)
    listOf(0.28f, 0.50f, 0.72f).forEachIndexed { i, fx ->
        val cx = w * fx
        drawLine(line, Offset(cx, h * 0.22f), Offset(cx, h * 0.46f), strokeWidth = 3f)
        // Capacitor plates
        drawLine(green, Offset(cx - 22f, h * 0.46f), Offset(cx + 22f, h * 0.46f), strokeWidth = 5f)
        drawLine(green, Offset(cx - 22f, h * 0.56f), Offset(cx + 22f, h * 0.56f), strokeWidth = 5f)
        // Discharge resistor in parallel
        drawLine(orange, Offset(cx + 30f, h * 0.36f), Offset(cx + 30f, h * 0.66f), strokeWidth = 2.5f)
        drawRect(orange, Offset(cx + 23f, h * 0.45f), Size(14f, 24f), style = Stroke(2.5f))
        drawLine(line, Offset(cx, h * 0.36f), Offset(cx + 30f, h * 0.36f), strokeWidth = 2f)
        drawLine(line, Offset(cx, h * 0.66f), Offset(cx + 30f, h * 0.66f), strokeWidth = 2f)
        drawLine(line, Offset(cx, h * 0.56f), Offset(cx, h * 0.78f), strokeWidth = 3f)
        label(listOf("R", "Y", "B")[i], cx, h * 0.90f, textC, 20f)
    }
    drawLine(line, Offset(w * 0.28f, h * 0.78f), Offset(w * 0.72f, h * 0.78f), strokeWidth = 4f)
    label("NEUTRAL UNBALANCE (60/59N)", w * 0.5f, h * 0.95f, textC, 17f)
}

private fun DrawScope.drawBatteryCharger(line: Color, cyan: Color, green: Color, orange: Color, red: Color, textC: Int) {
    val w = size.width
    val h = size.height
    drawRoundRect(cyan.copy(alpha = 0.16f), Offset(w * 0.06f, h * 0.28f), Size(w * 0.26f, 88f), CornerRadius(12f))
    drawRoundRect(cyan, Offset(w * 0.06f, h * 0.28f), Size(w * 0.26f, 88f), CornerRadius(12f), style = Stroke(3.5f))
    label("RECTIFIER", w * 0.19f, h * 0.48f, textC, 19f)
    label("FLOAT/BOOST", w * 0.19f, h * 0.62f, textC, 16f)

    // Battery cells in series
    drawLine(red, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.88f, h * 0.38f), strokeWidth = 4.5f)
    drawLine(line, Offset(w * 0.32f, h * 0.74f), Offset(w * 0.88f, h * 0.74f), strokeWidth = 4.5f)
    label("+ 110V / 220V DC BUS", w * 0.60f, h * 0.28f, textC, 18f)
    for (i in 0..4) {
        val bx = w * 0.40f + i * 38f
        drawRect(green.copy(alpha = 0.22f), Offset(bx, h * 0.46f), Size(24f, 40f))
        drawRect(green, Offset(bx, h * 0.46f), Size(24f, 40f), style = Stroke(2.5f))
        label("2V", bx + 12f, h * 0.60f, textC, 14f)
    }
    label("BATTERY BANK (55 / 110 CELLS)", w * 0.57f, h * 0.90f, textC, 17f)
    label("TRIP\nCOILS", w * 0.90f, h * 0.55f, textC, 16f)
}

private fun DrawScope.drawRectifierBridge(line: Color, cyan: Color, orange: Color, green: Color, textC: Int) {
    val w = size.width
    val h = size.height
    drawLine(orange, Offset(w * 0.06f, h * 0.32f), Offset(w * 0.24f, h * 0.32f), strokeWidth = 4f)
    drawLine(orange, Offset(w * 0.06f, h * 0.50f), Offset(w * 0.24f, h * 0.50f), strokeWidth = 4f)
    drawLine(orange, Offset(w * 0.06f, h * 0.68f), Offset(w * 0.24f, h * 0.68f), strokeWidth = 4f)
    label("3-PH AC", w * 0.13f, h * 0.22f, textC, 18f)

    // 6-pulse bridge legs
    val legs = listOf(0.32f, 0.46f, 0.60f)
    drawLine(cyan, Offset(w * 0.28f, h * 0.24f), Offset(w * 0.88f, h * 0.24f), strokeWidth = 4.5f)
    drawLine(line, Offset(w * 0.28f, h * 0.78f), Offset(w * 0.88f, h * 0.78f), strokeWidth = 4.5f)
    legs.forEach { fx ->
        val x = w * fx
        drawLine(cyan, Offset(x, h * 0.24f), Offset(x, h * 0.78f), strokeWidth = 3f)
        drawCircle(orange, 10f, Offset(x, h * 0.36f))
        drawCircle(orange, 10f, Offset(x, h * 0.64f))
    }
    // Filter choke & cap
    drawRoundRect(green, Offset(w * 0.70f, h * 0.18f), Size(46f, 22f), CornerRadius(10f), style = Stroke(3.5f))
    label("LC FILTER", w * 0.77f, h * 0.50f, textC, 17f)
    label("+DC", w * 0.90f, h * 0.26f, textC, 19f)
    label("-DC", w * 0.90f, h * 0.80f, textC, 19f)
    label("6-PULSE SCR / DIODE BRIDGE  •  V_dc ≈ 1.35·V_LL·cos α", w * 0.5f, h * 0.95f, textC, 17f)
}

private fun DrawScope.drawCtPtCircuit(line: Color, cyan: Color, red: Color, amber: Color, textC: Int) {
    val w = size.width
    val h = size.height
    drawLine(amber, Offset(w * 0.06f, h * 0.28f), Offset(w * 0.94f, h * 0.28f), strokeWidth = 6f)
    label("HV LINE (SERIES CT / PARALLEL PT)", w * 0.5f, h * 0.16f, textC, 19f)
    // CT in series
    val ctx = w * 0.30f
    drawCircle(cyan, 20f, Offset(ctx, h * 0.28f), style = Stroke(4f))
    drawLine(cyan, Offset(ctx - 10f, h * 0.45f), Offset(ctx - 10f, h * 0.72f), strokeWidth = 3f)
    drawLine(cyan, Offset(ctx + 10f, h * 0.45f), Offset(ctx + 10f, h * 0.72f), strokeWidth = 3f)
    drawLine(red, Offset(ctx - 10f, h * 0.72f), Offset(ctx + 10f, h * 0.72f), strokeWidth = 4f)
    label("CT 1200/5", ctx, h * 0.86f, textC, 18f)
    label("SHORT LINK!", ctx, h * 0.65f, textC, 14f)

    // PT in parallel
    val ptx = w * 0.70f
    drawLine(line, Offset(ptx, h * 0.28f), Offset(ptx, h * 0.46f), strokeWidth = 3f)
    drawCircle(amber, 16f, Offset(ptx, h * 0.52f), style = Stroke(3.5f))
    drawCircle(amber, 16f, Offset(ptx, h * 0.66f), style = Stroke(3.5f))
    drawLine(line, Offset(ptx - 24f, h * 0.78f), Offset(ptx + 24f, h * 0.78f), strokeWidth = 3f)
    label("PT 132kV/110V", ptx, h * 0.90f, textC, 18f)
}

private fun DrawScope.drawSf6Breaker(line: Color, cyan: Color, green: Color, orange: Color, textC: Int) {
    val w = size.width
    val h = size.height
    // Pressurized chamber
    drawRoundRect(cyan.copy(alpha = 0.14f), Offset(w * 0.18f, h * 0.24f), Size(w * 0.64f, h * 0.44f), CornerRadius(32f))
    drawRoundRect(cyan, Offset(w * 0.18f, h * 0.24f), Size(w * 0.64f, h * 0.44f), CornerRadius(32f), style = Stroke(4f))
    // Fixed & moving contacts
    drawLine(line, Offset(w * 0.08f, h * 0.46f), Offset(w * 0.43f, h * 0.46f), strokeWidth = 8f)
    drawLine(line, Offset(w * 0.57f, h * 0.46f), Offset(w * 0.92f, h * 0.46f), strokeWidth = 8f)
    // Gas blast arc arrows
    drawLine(orange, Offset(w * 0.45f, h * 0.42f), Offset(w * 0.55f, h * 0.50f), strokeWidth = 4f)
    drawLine(orange, Offset(w * 0.45f, h * 0.50f), Offset(w * 0.55f, h * 0.42f), strokeWidth = 4f)
    label("SF6 GAS CHAMBER (~6–7 bar OEM)", w * 0.5f, h * 0.16f, textC, 19f)
    drawCircle(green, 16f, Offset(w * 0.28f, h * 0.80f), style = Stroke(3.5f))
    label("DENSITY MON", w * 0.28f, h * 0.95f, textC, 16f)
    drawRect(orange, Offset(w * 0.58f, h * 0.72f), Size(92f, 32f), style = Stroke(3f))
    label("SPRING/TC", w * 0.67f, h * 0.83f, textC, 16f)
}

private fun DrawScope.drawEarthingGrid(line: Color, green: Color, orange: Color, cyan: Color, textC: Int) {
    val w = size.width
    val h = size.height
    // Gravel top layer
    drawRect(orange.copy(alpha = 0.18f), Offset(w * 0.08f, h * 0.28f), Size(w * 0.84f, 22f))
    label("100–150mm CRUSHED GRAVEL SURFACE", w * 0.5f, h * 0.20f, textC, 17f)
    // Earth mat horizontal mesh
    val gridY = h * 0.62f
    for (i in 0..3) {
        val x = w * (0.16f + i * 0.22f)
        drawLine(green, Offset(x, gridY), Offset(x, h * 0.88f), strokeWidth = 5f)
        drawCircle(green, 6f, Offset(x, gridY))
    }
    drawLine(green, Offset(w * 0.12f, gridY), Offset(w * 0.88f, gridY), strokeWidth = 6f)
    // Step/Touch arrows
    drawLine(cyan, Offset(w * 0.28f, h * 0.28f), Offset(w * 0.28f, h * 0.08f), strokeWidth = 3f)
    drawRect(cyan, Offset(w * 0.23f, h * 0.08f), Size(28f, 22f), style = Stroke(2.5f))
    label("TOUCH V", w * 0.43f, h * 0.10f, textC, 16f)
    label("BURIED EARTH MAT + ELECTRODE RODS", w * 0.5f, h * 0.96f, textC, 17f)
}

private fun DrawScope.drawProtectionScheme(line: Color, cyan: Color, red: Color, orange: Color, green: Color, textC: Int) {
    val w = size.width
    val h = size.height
    val boxes = listOf(0.14f to "CT / PT", 0.40f to "RELAY\n50/51/87", 0.66f to "LOCKOUT\n86", 0.88f to "TRIP\nCOIL")
    boxes.forEachIndexed { idx, (fx, txt) ->
        val cx = w * fx
        val col = when (idx) { 0 -> cyan; 1 -> orange; 2 -> red; else -> green }
        drawRoundRect(col.copy(alpha = 0.18f), Offset(cx - 42f, h * 0.34f), Size(84f, 68f), CornerRadius(12f))
        drawRoundRect(col, Offset(cx - 42f, h * 0.34f), Size(84f, 68f), CornerRadius(12f), style = Stroke(3.5f))
        val lines = txt.split("\n")
        if (lines.size == 1) label(lines[0], cx, h * 0.55f, textC, 18f)
        else {
            label(lines[0], cx, h * 0.49f, textC, 17f)
            label(lines[1], cx, h * 0.61f, textC, 17f)
        }
        if (idx < boxes.lastIndex) {
            drawLine(line, Offset(cx + 42f, h * 0.52f), Offset(w * boxes[idx + 1].first - 42f, h * 0.52f), strokeWidth = 4f)
        }
    }
    label("110V / 220V DC INDEPENDENT SUPPLY  •  TCS MONITORED", w * 0.5f, h * 0.88f, textC, 17f)
}

private fun DrawScope.drawWaveTrapCvt(line: Color, cyan: Color, orange: Color, green: Color, textC: Int) {
    val w = size.width
    val h = size.height
    // Incoming line through Wave Trap coil
    drawLine(orange, Offset(w * 0.06f, h * 0.28f), Offset(w * 0.34f, h * 0.28f), strokeWidth = 5f)
    // Coil loops
    val path = Path().apply {
        moveTo(w * 0.34f, h * 0.28f)
        for (i in 0..3) {
            val sx = w * 0.34f + i * 28f
            quadraticTo(sx + 14f, h * 0.14f, sx + 28f, h * 0.28f)
        }
    }
    drawPath(path, orange, style = Stroke(5f))
    drawLine(orange, Offset(w * 0.34f + 112f, h * 0.28f), Offset(w * 0.94f, h * 0.28f), strokeWidth = 5f)
    label("WAVE TRAP (BLOCKS kHz)", w * 0.46f, h * 0.12f, textC, 18f)

    // CVT tapped below line
    val cx = w * 0.22f
    drawLine(cyan, Offset(cx, h * 0.28f), Offset(cx, h * 0.44f), strokeWidth = 3.5f)
    drawLine(cyan, Offset(cx - 18f, h * 0.44f), Offset(cx + 18f, h * 0.44f), strokeWidth = 4f)
    drawLine(cyan, Offset(cx - 18f, h * 0.54f), Offset(cx + 18f, h * 0.54f), strokeWidth = 4f)
    drawLine(cyan, Offset(cx, h * 0.54f), Offset(cx, h * 0.72f), strokeWidth = 3.5f)
    drawRect(green, Offset(cx - 26f, h * 0.72f), Size(52f, 28f), style = Stroke(3f))
    label("CVT + EMU", cx, h * 0.84f, textC, 16f)
    drawLine(green, Offset(cx + 26f, h * 0.80f), Offset(w * 0.74f, h * 0.80f), strokeWidth = 3.5f)
    drawRoundRect(green.copy(alpha = 0.2f), Offset(w * 0.74f, h * 0.70f), Size(92f, 38f), CornerRadius(10f))
    drawRoundRect(green, Offset(w * 0.74f, h * 0.70f), Size(92f, 38f), CornerRadius(10f), style = Stroke(3f))
    label("PLCC RACK", w * 0.83f, h * 0.83f, textC, 17f)
}

private fun DrawScope.drawCableXlpe(
    line: Color,
    cyan: Color,
    orange: Color,
    green: Color,
    amber: Color,
    red: Color,
    textC: Int
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.28f
    val cy = h * 0.54f
    val maxR = minOf(w * 0.20f, h * 0.36f)

    // Concentric XLPE cable layers (outer to inner)
    val layers = listOf(
        1.00f to Color(0xFF334155), // Outer PVC/HDPE sheath
        0.86f to orange,            // AWA/SWA Armour
        0.74f to amber,             // Metallic Cu tape/wire screen
        0.64f to line.copy(alpha = 0.45f), // Semi-con insulation screen
        0.56f to cyan,              // XLPE insulation (90°C cont / 250°C SC)
        0.34f to line.copy(alpha = 0.65f), // Conductor screen
        0.26f to red                // Compacted Cu/Al conductor
    )
    layers.forEach { (ratio, col) ->
        drawCircle(col.copy(alpha = 0.28f), maxR * ratio, Offset(cx, cy))
        drawCircle(col, maxR * ratio, Offset(cx, cy), style = Stroke(if (ratio == 0.56f || ratio == 0.26f) 3.5f else 2.2f))
    }
    label("11kV XLPE CROSS-SECTION (IEC 60502-2)", w * 0.5f, 24f, textC, 19f)

    // Callout legend on right side
    val lx = w * 0.55f
    val notes = listOf(
        Pair("1. Cu / Al Conductor (185–630 mm²)", red),
        Pair("2. Semi-con Conductor Screen", line),
        Pair("3. XLPE Dielectric (90°C / 250°C SC)", cyan),
        Pair("4. Cu Screen + Stress Cone End", amber),
        Pair("5. AWA (1C) / SWA (3C) Armour", orange),
        Pair("6. PVC/HDPE Sheath • Ground Fault Safe", green)
    )
    notes.forEachIndexed { idx, (txt, col) ->
        val yy = h * (0.28f + idx * 0.115f)
        drawCircle(col, 6f, Offset(lx, yy - 6f))
        label(txt, lx + 14f, yy, textC, 16.5f, center = false)
    }
    // Leader line from conductor to label area
    drawLine(cyan, Offset(cx + maxR * 0.56f, cy - 10f), Offset(lx - 12f, h * 0.51f), strokeWidth = 2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
}

private fun DrawScope.drawBreakerRatings252(
    line: Color,
    cyan: Color,
    orange: Color,
    green: Color,
    red: Color,
    amber: Color,
    textC: Int
) {
    val w = size.width
    val h = size.height
    label("252kV CLASS • Ir vs Isc • ISOLATOR OFF-LOAD BOUNDARY", w * 0.5f, 24f, textC, 18.5f)

    // Left block: Voltage Class Un vs Um
    val b1x = w * 0.05f
    val bw = w * 0.27f
    drawRoundRect(cyan.copy(alpha = 0.14f), Offset(b1x, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(12f))
    drawRoundRect(cyan, Offset(b1x, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(12f), style = Stroke(3f))
    label("VOLTAGE CLASS", b1x + bw / 2f, h * 0.34f, textC, 16f)
    label("Un: 220/230 kV", b1x + bw / 2f, h * 0.48f, textC, 16f)
    label("Um: 245/252 kV", b1x + bw / 2f, h * 0.60f, textC, 16f)
    label("BIL: 950–1050 kVp", b1x + bw / 2f, h * 0.72f, textC, 14.5f)

    // Center block: Circuit Breaker (Ir vs Isc)
    val b2x = w * 0.365f
    drawRoundRect(green.copy(alpha = 0.14f), Offset(b2x, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(12f))
    drawRoundRect(green, Offset(b2x, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(12f), style = Stroke(3f))
    label("SF6 BREAKER", b2x + bw / 2f, h * 0.34f, textC, 16f)
    label("Ir: 2000–4000 A", b2x + bw / 2f, h * 0.47f, textC, 16f)
    label("Isc: 40–50 kA rms", b2x + bw / 2f, h * 0.59f, textC, 16f)
    label("Ip: 2.5×Isc (Peak)", b2x + bw / 2f, h * 0.71f, textC, 14.5f)

    // Right block: Isolator OFF-LOAD ONLY
    val b3x = w * 0.68f
    drawRoundRect(red.copy(alpha = 0.14f), Offset(b3x, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(12f))
    drawRoundRect(red, Offset(b3x, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(12f), style = Stroke(3f))
    label("ISOLATOR (ISO)", b3x + bw / 2f, h * 0.34f, textC, 16f)
    label("Ir: 2000 A Cont.", b3x + bw / 2f, h * 0.47f, textC, 16f)
    label("Icw: 40 kA (3 s)", b3x + bw / 2f, h * 0.59f, textC, 16f)
    label("NO LOAD BREAK!", b3x + bw / 2f, h * 0.71f, textC, 14.5f)

    // Interlock arrows
    drawLine(orange, Offset(b1x + bw, h * 0.50f), Offset(b2x, h * 0.50f), strokeWidth = 3.5f)
    drawLine(amber, Offset(b2x + bw, h * 0.50f), Offset(b3x, h * 0.50f), strokeWidth = 3.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f)))
    label("CT→RELAY→TRIP COIL (CB BREAKS FAULT)   •   INTERLOCKED WITH ISO & EARTH SW", w * 0.5f, h * 0.91f, textC, 15.5f)
}
