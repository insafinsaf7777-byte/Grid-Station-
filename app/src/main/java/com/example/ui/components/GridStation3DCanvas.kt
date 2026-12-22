package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.model.DiagramType
import com.example.data.model.SimulatorEquipmentInfo
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class GridYardPreset(val label: String, val kVLabel: String) {
    KV_132("132kV Yard", "132/11kV"),
    KV_220("220kV Yard", "220/132kV"),
    KV_500("500kV EHV", "500/220kV"),
    CAPACITOR_3D("Capacitor Bank 3D", "11kV MVAR")
}

data class Vec3(val x: Float, val y: Float, val z: Float)

data class Box3D(
    val id: String,
    val center: Vec3,
    val size: Vec3, // w, h, d
    val color: Color,
    val label: String? = null,
    val clickableInfo: SimulatorEquipmentInfo? = null,
    val isBushing: Boolean = false
)

object SimulatorEquipmentCatalog {
    val tx = SimulatorEquipmentInfo("sim_tx", "TX", "Power Transformer", "پاور ٹرانسفارمر", "132/11kV • 31.5/40 MVA (ONAN/ONAF)", "Core oil-immersed step-down transformer (10–63+ MVA preferred ratings) with radiators, conservator, OLTC, and Buchholz relay.", "پاور ٹرانسفارمر وولٹیج کو 132kV سے 11kV میں کم کرتا ہے اور اس پر ریڈی ایٹر، کنزرویٹر، OLTC اور بیکولز ریلے لگی ہوتی ہے۔", DiagramType.POWER_TRANSFORMER, "rtg_tx")
    val auxTx = SimulatorEquipmentInfo("sim_aux", "AUX", "Auxiliary Transformer", "آگزلیری ٹرانسفارمر", "11kV/400V • 200 kVA", "Supplies internal station cooling fans, battery chargers, HVAC, and lighting.", "اسٹیشن کے پنکھوں، بیٹری چارجر اور لائٹس کو 400V/230V اے سی سپلائی دیتا ہے۔", DiagramType.POWER_TRANSFORMER, "tx_03")
    val sf6 = SimulatorEquipmentInfo("sim_sf6", "SF6 CB", "SF6 Circuit Breaker", "ایس ایف 6 سرکٹ بریکر", "132kV/145kV Um (220/252kV Um) • Ir 2000A • Isc 40kA", "Carries 2000A continuously and interrupts 40kA short-circuit fault arcs ONLY when commanded by protection relays (O-0.3s-CO-3min-CO).", "2000A مسلسل لوڈ اور 40kA شارٹ سرکٹ کاٹتا ہے، مگر خود نہیں بلکہ ریلے کے حکم پر ٹرپ کوائل سے کھلتا ہے۔", DiagramType.BREAKER_RATINGS_252KV, "rtg_cb")
    val ct = SimulatorEquipmentInfo("sim_ct", "CT", "Current Transformer", "کرنٹ ٹرانسفارمر", "1200/800/600/5A • 0.2/5P20 • Burden VA", "Series instrument CT. Does NOT trip independently! Protection relays read CT signals to trip the CB. NEVER leave secondary open!", "سی ٹی خود ٹرپ نہیں ہوتا بلکہ سگنل پروٹیکشن ریلے کو دیتا ہے۔ چلتے ہوئے سی ٹی کی سیکنڈری کبھی اوپن نہ چھوڑیں۔", DiagramType.CT_PT_CIRCUIT, "rtg_ctpt")
    val pt = SimulatorEquipmentInfo("sim_pt", "PT/CVT", "Capacitive Voltage Transformer", "پی ٹی / سی وی ٹی", "132/230kV → 110V L-L (63.5V L-N) • PLCC", "Measures voltage only and couples PLCC; does NOT act as an overcurrent protection device. Never short secondary!", "پی ٹی اور سی وی ٹی صرف وولٹیج ناپتے ہیں اور اوور کرنٹ پروٹیکشن آلہ نہیں ہیں۔ سیکنڈری کبھی شارٹ نہ کریں۔", DiagramType.WAVE_TRAP_CVT, "rtg_ctpt")
    val iso = SimulatorEquipmentInfo("sim_iso", "ISO/ES", "Isolator & Earth Switch", "آئسولیٹر اور ارتھ سوئچ", "2000A Cont. • 40kA (3s) • OFF-LOAD ONLY", "NOT an overcurrent tripping device! Must NOT interrupt load current unless specifically load-break rated. Interlocked with CB & Earth Switch.", "آئسولیٹر اوور کرنٹ ٹرپنگ آلہ نہیں اور لوڈ کرنٹ نہیں کاٹ سکتا۔ انٹرلاک بریکر بند ہونے پر اسے کھلنے سے روکتے ہیں۔", DiagramType.BREAKER_RATINGS_252KV, "rtg_iso")
    val cable = SimulatorEquipmentInfo("sim_cable", "11kV CBL", "11kV XLPE Feeder Cable", "11 کے وی ایکس ایل پی ای کیبل", "3×300 / 1×500 mm² (≈592/987 kcmil) • 90°C XLPE", "Connects TX LV terminals to 11kV switchgear. Non-magnetic AWA on single-core prevents eddy heating. Failure is NOT at one universal current — verify IEC 60287 datasheet.", "یہ ٹرانسفارمر کی 11kV سائیڈ کو سوئچ گیئر سے جوڑتی ہے۔ کیبل کسی ایک مقررہ کرنٹ پر فیل نہیں ہوتی؛ اصل گنجائش ڈیٹا شیٹ اور تنصیب پر منحصر ہے۔", DiagramType.CABLE_XLPE, "cbl_01")
    val la = SimulatorEquipmentInfo("sim_la", "LA", "Lightning Arrester (ZnO)", "لائٹننگ اریسٹر", "120kV / 216kV • 10kA ZnO", "Diverts lightning and switching surges directly to the buried earth mat.", "آسمانی بجلی اور سرج کو فوراً زمین کے نیچے ارتھ میٹ میں اتار دیتا ہے۔", DiagramType.EARTHING_GRID, "gnd_01")
    val cap = SimulatorEquipmentInfo("sim_cap", "CAP", "Capacitor Bank", "کیپیسٹر بینک", "11kV • 3.6 MVAR", "Series-parallel capacitor cans supplying leading MVAR to raise power factor.", "لیڈنگ ایم وی اے آر فراہم کر کے پاور فیکٹر کو بہتر بناتا ہے۔", DiagramType.CAPACITOR_BANK, "cap_01")
    val bat = SimulatorEquipmentInfo("sim_bat", "DC", "Battery Room & Charger", "بیٹری روم و چارجر", "110V / 220V DC • 200Ah", "Station lifeline keeping trip coils, protection relays, and SCADA powered during outages.", "بجلی بند ہونے پر بھی ٹرپ کوائل اور پروٹیکشن ریلے کو مسلسل ڈی سی سپلائی دیتا ہے۔", DiagramType.BATTERY_CHARGER, "dc_01")
    val ctrl = SimulatorEquipmentInfo("sim_ctrl", "CTRL", "Control Room & Panels", "کنٹرول روم و پینلز", "C&R • SCADA • 50/51/86/87T", "Houses numerical relays, annunciator alarms, control panels, and station logbooks.", "یہاں تمام پروٹیکشن ریلے، میٹر، اسکاڈا اور الارم پینل نصب ہوتے ہیں۔", DiagramType.PROTECTION_SCHEME, "gs_14")
    val tower = SimulatorEquipmentInfo("sim_twr", "TWR", "Transmission Tower & Gantry", "ٹرانسمیشن ٹاور و گینٹری", "132/220kV (252kV Um)/500kV", "Steel lattice gantry supporting incoming R-Y-B phase conductors and shield wires.", "آنے والی R-Y-B لائنوں اور اوپری ارتھ وائر کو محفوظ بلندی پر تھامتا ہے۔", DiagramType.GRID_FLOW_500KV, "rtg_252")
    val bus = SimulatorEquipmentInfo("sim_bus", "BUS", "Overhead Tubular Busbar", "بس بار", "Al Alloy • R-Y-B • 2000–4000A", "Common collector connecting incoming bays to power transformers.", "تمام ان کمنگ اور آؤٹ گوئنگ بیز کو آپس میں جوڑنے والا مرکزی موصل ہے۔", DiagramType.BUSBAR_DOUBLE, "gs_11")
}

/**
 * Real interactive software-projected 3D renderer on Compose Canvas
 * supporting 360° yaw rotation, pitch tilt, pinch/button zoom, camera pan,
 * painter's depth-sorting, animated R-Y-B power flow particles, and tap hit-testing.
 */
@Composable
fun GridStation3DCanvas(
    yard: GridYardPreset,
    yawDeg: Float,
    pitchDeg: Float,
    zoom: Float,
    panOffset: Offset,
    lightweightMode: Boolean,
    showFlow: Boolean,
    cbClosed: Boolean = true,
    isoClosed: Boolean = true,
    faultActive: Boolean = false,
    onTransformGesture: (yawDelta: Float, pitchDelta: Float, zoomFactor: Float, panDelta: Offset) -> Unit,
    onSelectEquipment: (SimulatorEquipmentInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val anim = rememberInfiniteTransition(label = "3d_flow")
    val flowT by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "flow"
    )

    var lastHitBoxes by remember { mutableStateOf<List<Pair<Offset, Pair<Float, SimulatorEquipmentInfo>>>>(emptyList()) }

    val sceneBoxes = remember(yard, cbClosed, isoClosed, faultActive) { buildYardScene(yard, cbClosed, isoClosed, faultActive) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    if (gestureZoom != 1f) {
                        onTransformGesture(0f, 0f, gestureZoom, pan * 0.4f)
                    } else {
                        onTransformGesture(pan.x * 0.32f, -pan.y * 0.25f, 1f, Offset.Zero)
                    }
                }
            }
            .pointerInput(lastHitBoxes) {
                detectTapGestures { tap ->
                    val hit = lastHitBoxes
                        .filter { (pt, pair) ->
                            val r = pair.first
                            val dx = tap.x - pt.x
                            val dy = tap.y - pt.y
                            dx * dx + dy * dy <= r * r
                        }
                        .minByOrNull { (pt, _) ->
                            val dx = tap.x - pt.x
                            val dy = tap.y - pt.y
                            dx * dx + dy * dy
                        }
                    hit?.second?.second?.let(onSelectEquipment)
                }
            }
    ) {
        val cx = size.width * 0.5f + panOffset.x
        val cy = size.height * 0.54f + panOffset.y
        val baseScale = minOf(size.width, size.height) * 0.095f * zoom
        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val cosY = cos(yawRad).toFloat()
        val sinY = sin(yawRad).toFloat()
        val cosP = cos(pitchRad).toFloat()
        val sinP = sin(pitchRad).toFloat()

        fun project(p: Vec3): Pair<Offset, Float> {
            val rx = p.x * cosY - p.z * sinY
            val rz = p.x * sinY + p.z * cosY
            val ry = p.y * cosP - rz * sinP
            val depth = p.y * sinP + rz * cosP + 16f
            val persp = 15f / depth.coerceAtLeast(3.5f)
            return Offset(cx + rx * baseScale * persp, cy - ry * baseScale * persp) to depth
        }

        // Ground yard grid
        val gridExtent = if (yard == GridYardPreset.CAPACITOR_3D) 4 else 6
        val gridCol = Color(0xFF1F3C63)
        for (i in -gridExtent..gridExtent) {
            val (a1, _) = project(Vec3(i.toFloat(), 0f, -gridExtent.toFloat()))
            val (a2, _) = project(Vec3(i.toFloat(), 0f, gridExtent.toFloat()))
            val (b1, _) = project(Vec3(-gridExtent.toFloat(), 0f, i.toFloat()))
            val (b2, _) = project(Vec3(gridExtent.toFloat(), 0f, i.toFloat()))
            drawLine(gridCol, a1, a2, strokeWidth = 1.5f)
            drawLine(gridCol, b1, b2, strokeWidth = 1.5f)
        }

        // Overhead R-Y-B conductors & animated power flow particles
        if (yard != GridYardPreset.CAPACITOR_3D) {
            val busY = if (yard == GridYardPreset.KV_500) 2.9f else 2.5f
            val phases = listOf(
                Color(0xFFFF4D4D) to -0.55f,
                Color(0xFFFFD600) to 0f,
                Color(0xFF2997FF) to 0.55f
            )
            phases.forEach { (col, dz) ->
                val pStart = Vec3(-5.2f, busY, dz)
                val pEnd = Vec3(4.5f, busY, dz)
                val (s1, _) = project(pStart)
                val (s2, _) = project(pEnd)
                drawLine(col.copy(alpha = 0.85f), s1, s2, strokeWidth = if (lightweightMode) 2.5f else 4f)
                if (showFlow && !lightweightMode) {
                    for (k in 0..3) {
                        val t = (flowT + k * 0.25f) % 1f
                        val fp = Vec3(pStart.x + (pEnd.x - pStart.x) * t, busY, dz)
                        val (sp, _) = project(fp)
                        drawCircle(Color.White, 4.5f, sp)
                        drawCircle(col, 8f, sp, alpha = 0.45f)
                    }
                }
            }
            // Feeder drop lines to transformer bay
            listOf(-3.2f, -1.6f, 0.2f, 2.0f).forEach { bx ->
                val (t1, _) = project(Vec3(bx, busY, 0f))
                val (t2, _) = project(Vec3(bx, 1.0f, 0f))
                drawLine(Color(0xFF00D4FF).copy(alpha = 0.6f), t1, t2, strokeWidth = 2f)
            }
        } else {
            // Capacitor bank R-Y-B header buses
            listOf(Color(0xFFFF4D4D) to -1.1f, Color(0xFFFFD600) to 0f, Color(0xFF2997FF) to 1.1f).forEach { (col, dx) ->
                val (p1, _) = project(Vec3(dx, 2.2f, -2.5f))
                val (p2, _) = project(Vec3(dx, 2.2f, 2.5f))
                drawLine(col, p1, p2, strokeWidth = 4.5f)
                if (showFlow) {
                    val tz = -2.5f + flowT * 5f
                    val (pp, _) = project(Vec3(dx, 2.2f, tz))
                    drawCircle(Color.White, 5f, pp)
                }
            }
        }

        // Depth-sort 3D equipment boxes (Painter's Algorithm)
        val sorted = sceneBoxes.map { box ->
            val (centerPt, depth) = project(box.center)
            Triple(box, centerPt, depth)
        }.sortedByDescending { it.third }

        val hits = mutableListOf<Pair<Offset, Pair<Float, SimulatorEquipmentInfo>>>()
        val labelPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.WHITE
            textSize = if (lightweightMode) 18f else 21f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
        }

        sorted.forEach { (box, centerPt, depth) ->
            drawBox3D(box, ::project, lightweightMode)
            box.clickableInfo?.let { info ->
                val approxRadius = (maxOf(box.size.x, box.size.y, box.size.z) * baseScale * 15f / depth.coerceAtLeast(4f)).coerceIn(32f, 82f)
                hits += centerPt to (approxRadius to info)
            }
            box.label?.let { lbl ->
                val (topPt, _) = project(Vec3(box.center.x, box.center.y + box.size.y * 0.65f + 0.25f, box.center.z))
                drawContext.canvas.nativeCanvas.drawText(lbl, topPt.x, topPt.y, labelPaint)
            }
        }
        lastHitBoxes = hits
    }
}

private fun DrawScope.drawBox3D(
    box: Box3D,
    project: (Vec3) -> Pair<Offset, Float>,
    wireframeOnly: Boolean
) {
    val hw = box.size.x / 2f
    val hh = box.size.y / 2f
    val hd = box.size.z / 2f
    val c = box.center
    val corners = listOf(
        Vec3(c.x - hw, c.y - hh, c.z - hd), // 0
        Vec3(c.x + hw, c.y - hh, c.z - hd), // 1
        Vec3(c.x + hw, c.y - hh, c.z + hd), // 2
        Vec3(c.x - hw, c.y - hh, c.z + hd), // 3
        Vec3(c.x - hw, c.y + hh, c.z - hd), // 4
        Vec3(c.x + hw, c.y + hh, c.z - hd), // 5
        Vec3(c.x + hw, c.y + hh, c.z + hd), // 6
        Vec3(c.x - hw, c.y + hh, c.z + hd)  // 7
    ).map { project(it).first }

    val faces = listOf(
        listOf(4, 5, 6, 7) to 1.0f,  // top brightest
        listOf(0, 1, 5, 4) to 0.72f, // front
        listOf(1, 2, 6, 5) to 0.58f, // right
        listOf(2, 3, 7, 6) to 0.68f, // back
        listOf(3, 0, 4, 7) to 0.52f  // left
    )

    faces.forEach { (idxs, shade) ->
        val path = Path().apply {
            moveTo(corners[idxs[0]].x, corners[idxs[0]].y)
            lineTo(corners[idxs[1]].x, corners[idxs[1]].y)
            lineTo(corners[idxs[2]].x, corners[idxs[2]].y)
            lineTo(corners[idxs[3]].x, corners[idxs[3]].y)
            close()
        }
        if (!wireframeOnly) {
            drawPath(path, box.color.copy(alpha = 0.92f).scaleRgb(shade))
        }
        drawPath(
            path,
            if (wireframeOnly) box.color else Color(0xFF0A192F).copy(alpha = 0.55f),
            style = Stroke(if (wireframeOnly) 2.2f else 1.2f)
        )
    }
}

private fun Color.scaleRgb(f: Float): Color =
    Color((red * f).coerceIn(0f, 1f), (green * f).coerceIn(0f, 1f), (blue * f).coerceIn(0f, 1f), alpha)

private fun buildYardScene(
    yard: GridYardPreset,
    cbClosed: Boolean = true,
    isoClosed: Boolean = true,
    faultActive: Boolean = false
): List<Box3D> {
    if (yard == GridYardPreset.CAPACITOR_3D) {
        val list = mutableListOf<Box3D>()
        val cols = listOf(-1.1f, 0f, 1.1f)
        val rows = listOf(-1.8f, -0.6f, 0.6f, 1.8f)
        cols.forEachIndexed { ci, x ->
            val pCol = when (ci) { 0 -> Color(0xFFEF4444); 1 -> Color(0xFFFACC15); else -> Color(0xFF3B82F6) }
            // Steel rack base
            list += Box3D("rack_$ci", Vec3(x, 0.35f, 0f), Vec3(0.75f, 0.7f, 4.4f), Color(0xFF475569))
            rows.forEachIndexed { ri, z ->
                list += Box3D("can_${ci}_$ri", Vec3(x, 1.1f, z), Vec3(0.45f, 0.85f, 0.55f), Color(0xFF00D4FF), if (ri == 0 && ci == 1) "CAP UNIT" else null, SimulatorEquipmentCatalog.cap)
                list += Box3D("bsh_${ci}_$ri", Vec3(x, 1.75f, z), Vec3(0.14f, 0.5f, 0.14f), pCol)
            }
        }
        // Control / VCB box
        list += Box3D("cap_cb", Vec3(2.8f, 0.85f, 0f), Vec3(1.0f, 1.7f, 1.2f), Color(0xFF10B981), "VCB", SimulatorEquipmentCatalog.sf6)
        return list
    }

    val towerH = when (yard) {
        GridYardPreset.KV_132 -> 3.0f
        GridYardPreset.KV_220 -> 3.5f
        else -> 4.1f
    }
    val txColor = when (yard) {
        GridYardPreset.KV_132 -> Color(0xFF38BDF8)
        GridYardPreset.KV_220 -> Color(0xFFFF7A1A)
        else -> Color(0xFF60A5FA)
    }

    return listOf(
        // Incoming Gantry Tower & Outgoing Tower
        Box3D("twr_in", Vec3(-5.0f, towerH / 2f, 0f), Vec3(0.55f, towerH, 2.2f), Color(0xFF64748B), "${yard.label.take(5)} TWR", SimulatorEquipmentCatalog.tower),
        Box3D("twr_bus", Vec3(0.2f, (towerH - 0.3f) / 2f, -2.5f), Vec3(0.4f, towerH - 0.3f, 0.4f), Color(0xFF64748B)),
        Box3D("twr_out", Vec3(4.5f, (towerH - 0.4f) / 2f, 0f), Vec3(0.45f, towerH - 0.4f, 1.8f), Color(0xFF64748B), "FEEDER", SimulatorEquipmentCatalog.bus),

        // Lightning Arrester
        Box3D("la", Vec3(-3.8f, 1.0f, 0f), Vec3(0.4f, 2.0f, 1.1f), Color(0xFFF59E0B), "LA", SimulatorEquipmentCatalog.la),
        // CVT / PT
        Box3D("pt", Vec3(-2.8f, 0.9f, -0.8f), Vec3(0.45f, 1.8f, 0.9f), Color(0xFFA78BFA), "CVT/PT", SimulatorEquipmentCatalog.pt),
        // Isolator & Earth Switch
        Box3D("iso", Vec3(-2.1f, 0.85f, 0.5f), Vec3(0.8f, 1.7f, 1.0f), if (isoClosed) Color(0xFF94A3B8) else Color(0xFFF59E0B), if (isoClosed) "ISO CLOSED" else "ISO OPEN", SimulatorEquipmentCatalog.iso),
        // CT
        Box3D("ct", Vec3(-1.1f, 0.95f, 0f), Vec3(0.5f, 1.9f, 1.1f), if (faultActive) Color(0xFFEF4444) else Color(0xFF00D4FF), "CT 1200/5", SimulatorEquipmentCatalog.ct),
        // SF6 Circuit Breaker
        Box3D("sf6", Vec3(-0.1f, 1.0f, 0f), Vec3(0.9f, 2.0f, 1.6f), when { faultActive -> Color(0xFFEF4444); cbClosed -> Color(0xFF10B981); else -> Color(0xFF64748B) }, if (cbClosed) "CB CLOSED" else "CB OPEN", SimulatorEquipmentCatalog.sf6),

        // Power Transformer + Conservator + Bushings + Radiators
        Box3D("tx_tank", Vec3(2.0f, 1.0f, 0f), Vec3(1.8f, 2.0f, 2.2f), if (faultActive) Color(0xFFEF4444) else txColor, "POWER TX", SimulatorEquipmentCatalog.tx),
        Box3D("tx_cons", Vec3(2.0f, 2.45f, -0.8f), Vec3(1.4f, 0.55f, 0.55f), Color(0xFFFFB278)),
        Box3D("tx_b1", Vec3(1.5f, 2.35f, 0.4f), Vec3(0.22f, 0.9f, 0.22f), Color(0xFFFF4D4D)),
        Box3D("tx_b2", Vec3(2.0f, 2.35f, 0.4f), Vec3(0.22f, 0.9f, 0.22f), Color(0xFFFFD600)),
        Box3D("tx_b3", Vec3(2.5f, 2.35f, 0.4f), Vec3(0.22f, 0.9f, 0.22f), Color(0xFF2997FF)),

        // 11kV XLPE Underground Feeder Cable Duct Run (clickable!)
        Box3D("cable_11kv", Vec3(3.45f, 0.35f, 1.45f), Vec3(2.2f, 0.6f, 0.75f), Color(0xFF38BDF8), "11kV XLPE", SimulatorEquipmentCatalog.cable),

        // Auxiliary Transformer
        Box3D("aux_tx", Vec3(2.0f, 0.55f, 2.4f), Vec3(0.9f, 1.1f, 0.9f), Color(0xFFFB923C), "AUX TX", SimulatorEquipmentCatalog.auxTx),

        // Capacitor Bank
        Box3D("cap", Vec3(-0.3f, 0.65f, 2.8f), Vec3(1.8f, 1.3f, 1.2f), Color(0xFF06B6D4), "CAP BANK", SimulatorEquipmentCatalog.cap),

        // Battery Room & Control Room Building
        Box3D("bat", Vec3(-3.0f, 0.7f, 2.8f), Vec3(1.5f, 1.4f, 1.3f), Color(0xFF22C55E), "BATTERY DC", SimulatorEquipmentCatalog.bat),
        Box3D("ctrl", Vec3(-2.5f, 0.9f, -3.2f), Vec3(2.6f, 1.8f, 1.8f), Color(0xFF1E3A5F), "CONTROL ROOM", SimulatorEquipmentCatalog.ctrl)
    )
}
