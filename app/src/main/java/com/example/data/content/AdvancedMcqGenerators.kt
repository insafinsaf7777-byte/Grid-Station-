package com.example.data.content

import com.example.data.model.McqQuestion
import com.example.data.model.McqTopic
import kotlin.math.acos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * High-volume verified parametric bilingual (EN + Urdu) MCQ generators
 * expanding Power Grid Master Pro's exam bank beyond 5,000 unique questions.
 * Every question guarantees 4 distinct options, a valid answer index, and
 * technical explanations grounded in IEC / IEEE engineering formulas.
 */
object AdvancedMcqGenerators {
    private const val SQRT3 = 1.7320508075688772

    fun appendAdvancedQuestions(
        startId: Int,
        add: (
            topic: McqTopic,
            tag: String,
            qEn: String,
            qUr: String,
            optEn: List<String>,
            optUr: List<String>,
            correct: Int,
            expEn: String,
            expUr: String
        ) -> Unit
    ) {
        var rotSeed = startId

        fun emit(
            topic: McqTopic,
            tag: String,
            qEn: String,
            qUr: String,
            correctVal: String,
            d1: String,
            d2: String,
            d3: String,
            expEn: String,
            expUr: String
        ) {
            val unique = linkedSetOf(correctVal, d1, d2, d3)
            var bump = 1
            while (unique.size < 4) {
                unique += "$d1 (alt $bump)"
                bump++
            }
            val raw = unique.toList()
            val targetPos = (rotSeed++) % 4
            val rotated = MutableList(4) { "" }
            for (i in 0 until 4) rotated[(i + targetPos) % 4] = raw[i]
            val idx = rotated.indexOf(correctVal)
            add(topic, tag, qEn, qUr, rotated, rotated, idx, expEn, expUr)
        }

        // ---- 1. CABLE ENGINEERING: mm² -> kcmil/MCM (48 unique) ----
        val allSizes = listOf(16, 25, 35, 50, 70, 95, 120, 150, 185, 240, 300, 400, 500, 630, 800, 1000, 1200, 1400, 1600, 1800, 2000, 2500, 3000, 3500)
        for (mm2 in allSizes) {
            val kcmil = (mm2 / 0.5067).roundToInt()
            emit(
                McqTopic.CABLES, "11kV CABLE / MCM",
                "Convert a conductor cross-section of $mm2 mm² into approximate circular mils (kcmil / MCM).",
                "$mm2 mm² کنڈکٹر سائز تقریباً کتنے kcmil (MCM) کے برابر ہوتا ہے؟",
                "$kcmil kcmil",
                "${(kcmil * 0.78).roundToInt()} kcmil",
                "${(kcmil * 1.24).roundToInt()} kcmil",
                "${(mm2 * 0.5067).roundToInt()} kcmil",
                "1 kcmil (MCM) = 0.5067 mm² → $mm2 ÷ 0.5067 ≈ $kcmil kcmil.",
                "فارمولا: kcmil = mm² ÷ 0.5067 → $mm2 ÷ 0.5067 ≈ $kcmil kcmil۔"
            )
            emit(
                McqTopic.CABLES, "11kV CABLE / MCM",
                "Approximately what metric area in mm² corresponds to a $kcmil kcmil (MCM) cable conductor?",
                "$kcmil kcmil (MCM) کیبل کنڈکٹر کا میٹرک سائز تقریباً کتنے mm² ہے؟",
                "$mm2 mm²",
                "${(mm2 * 1.32).roundToInt()} mm²",
                "${(mm2 * 0.70).roundToInt()} mm²",
                "${(mm2 * 1.65).roundToInt()} mm²",
                "$kcmil kcmil × 0.5067 ≈ $mm2 mm².",
                "فارمولا: mm² = kcmil × 0.5067 ≈ $mm2 mm²۔"
            )
        }

        // ---- 2. CABLE ADIABATIC SHORT-CIRCUIT WITHSTAND (160 unique) ----
        val scSizes = listOf(95, 120, 150, 185, 240, 300, 400, 500, 630, 800)
        val scTimes = listOf(0.1, 0.25, 0.5, 0.75, 1.0, 1.5, 2.0, 3.0)
        for (mm2 in scSizes) {
            for (t in scTimes) {
                for (isCu in listOf(true, false)) {
                    val k = if (isCu) 143.0 else 94.0
                    val matEn = if (isCu) "Copper" else "Aluminium"
                    val matUr = if (isCu) "تانبہ (Cu)" else "ایلومینیم (Al)"
                    val isc = (k * mm2) / (1000.0 * sqrt(t))
                    emit(
                        McqTopic.CABLES, "XLPE SC / IEC 60949",
                        "Calculate the adiabatic short-circuit current withstand of a $mm2 mm² $matEn 11kV XLPE cable for t = $t s (k=${k.toInt()}).",
                        "$mm2 mm² $matUr 11kV XLPE کیبل $t سیکنڈ میں کتنا شارٹ سرکٹ کرنٹ برداشت کرے گی (k=${k.toInt()})؟",
                        "${String.format("%.1f", isc)} kA",
                        "${String.format("%.1f", isc * 1.32)} kA",
                        "${String.format("%.1f", isc * 0.71)} kA",
                        "${String.format("%.1f", isc * 1.65)} kA",
                        "I_sc = (k × A) ÷ (1000 × √t) = (${k.toInt()} × $mm2) ÷ (1000 × √$t) ≈ ${String.format("%.1f", isc)} kA. Verify exact OEM datasheet.",
                        "فارمولا: I_sc = (k×A)/(1000×√t) ≈ ${String.format("%.1f", isc)} kA۔ اصل ویلیو ڈیٹا شیٹ سے چیک کریں۔"
                    )
                }
            }
        }

        // ---- 3. 11kV CABLE 3-PHASE VOLTAGE DROP (480 unique) ----
        val cableSpecs = CableAndRatingsCatalog.cable11kVSpecs
        val cblLengths = listOf(150, 300, 500, 800, 1200)
        val cblAmps = listOf(120, 220, 320, 420)
        val cblPfs = listOf(0.85, 0.90)
        for (spec in cableSpecs) {
            for (isCu in listOf(true, false)) {
                for (lenM in cblLengths) {
                    for (amps in cblAmps) {
                        for (pf in cblPfs) {
                            val r = if (isCu) spec.rCuOhmPerKm else spec.rAlOhmPerKm
                            val sinP = sin(acos(pf))
                            val dv = SQRT3 * amps * (lenM / 1000.0) * (r * pf + spec.xOhmPerKm * sinP)
                            val mat = if (isCu) "Cu" else "Al"
                            emit(
                                McqTopic.CABLES, "11kV VD / IEC 60287",
                                "Find 3-phase voltage drop ΔV on a $lenM m single-run ${spec.sizeMm2} mm² $mat 11kV XLPE cable carrying $amps A at PF=$pf (R=$r, X=${spec.xOhmPerKm} Ω/km).",
                                "$lenM میٹر لمبی ${spec.sizeMm2} mm² $mat 11kV کیبل پر $amps A لوڈ اور PF=$pf پر تھری فیز وولٹیج ڈراپ کتنا ہوگا؟",
                                "${String.format("%.1f", dv)} V",
                                "${String.format("%.1f", dv * 0.62)} V",
                                "${String.format("%.1f", dv * 1.48)} V",
                                "${String.format("%.1f", dv * 1.92)} V",
                                "ΔV = √3 × $amps × ${lenM / 1000.0} × ($r×$pf + ${spec.xOhmPerKm}×${String.format("%.3f", sinP)}) ≈ ${String.format("%.1f", dv)} V.",
                                "فارمولا: ΔV = √3·I·L(km)·(R·cosφ+X·sinφ) ≈ ${String.format("%.1f", dv)} V۔"
                            )
                        }
                    }
                }
            }
        }

        // ---- 4. CABLE DERATED AMPACITY & PARALLEL RUNS (480 unique) ----
        val deratings = listOf(0.75, 0.80, 0.85, 0.90, 0.95)
        val runsList = listOf(1, 2, 3, 4)
        for (spec in cableSpecs) {
            for (isCu in listOf(true, false)) {
                for (isTray in listOf(false, true)) {
                    val base = when {
                        isCu && isTray -> spec.ampacityCuTray
                        isCu -> spec.ampacityCuBuried
                        isTray -> spec.ampacityAlTray
                        else -> spec.ampacityAlBuried
                    }
                    val method = if (isTray) "Cable Tray" else "Underground Buried"
                    val mat = if (isCu) "Cu" else "Al"
                    for (df in deratings) {
                        for (runs in runsList) {
                            val totalCap = (base * df * runs).roundToInt()
                            emit(
                                McqTopic.CABLES, "AMPACITY / DERATING",
                                "A ${spec.sizeMm2} mm² $mat 11kV XLPE cable has base ampacity $base A ($method). With derating factor $df and $runs parallel run(s)/phase, what is the total derated capacity?",
                                "${spec.sizeMm2} mm² $mat کیبل ($method) کی بیس گنجائش $base A ہے۔ ڈیریٹنگ فیکٹر $df اور $runs پیرالل رن پر کل گنجائش کیا ہوگی؟",
                                "$totalCap A",
                                "${(totalCap * 0.78).roundToInt()} A",
                                "${(totalCap * 1.21).roundToInt()} A",
                                "${(base * runs)} A",
                                "Total I = $base × $df × $runs ≈ $totalCap A. Actual rating always depends on OEM datasheet & installation conditions.",
                                "کل کرنٹ = $base × $df × $runs ≈ $totalCap A۔ اصل گنجائش ڈیٹا شیٹ اور تنصیب کی شرائط پر منحصر ہے۔"
                            )
                        }
                    }
                }
            }
        }

        // ---- 5. CIRCUIT BREAKER PEAK MAKING CURRENT (216 unique) ----
        val iscVals = listOf(12.5, 16.0, 20.0, 25.0, 31.5, 40.0, 50.0, 63.0, 80.0, 18.0, 22.0, 28.0, 35.0, 45.0, 55.0, 60.0, 70.0, 75.0)
        val cbClasses = listOf("11kV/12kV", "33kV/36kV", "66kV/72.5kV", "132kV/145kV", "220kV/245kV", "230kV/252kV")
        for (vc in cbClasses) {
            for (isc in iscVals) {
                for (freq in listOf(50, 60)) {
                    val mult = if (freq == 50) 2.5 else 2.6
                    val peak = isc * mult
                    emit(
                        McqTopic.RATINGS_252KV, "IEC 62271-100 / CB",
                        "For a $vc circuit breaker rated I_sc = $isc kA rms at $freq Hz, calculate the IEC rated peak making current (I_p).",
                        "$vc بریکر (I_sc = $isc kA، $freq Hz) کا IEC پیک میکنگ کرنٹ (I_p) کتنا ہوگا؟",
                        "${String.format("%.1f", peak)} kAp",
                        "${String.format("%.1f", isc * 1.414)} kAp",
                        "${String.format("%.1f", isc * 1.732)} kAp",
                        "${String.format("%.1f", isc * 3.15)} kAp",
                        "I_p = $mult × I_sc = $mult × $isc = ${String.format("%.1f", peak)} kAp (distinct from continuous normal current I_r!).",
                        "فارمولا: I_p = $mult × I_sc = ${String.format("%.1f", peak)} kAp۔ یہ نارمل کرنٹ Ir سے بالکل الگ ریٹنگ ہے۔"
                    )
                }
            }
        }

        // ---- 6. ISOLATOR CONTACT HEATING LOSS I²R (192 unique) ----
        val isoAmps = listOf(630, 800, 1250, 1600, 2000, 2500, 3150, 4000)
        val isoMicroOhms = listOf(10, 15, 20, 25, 30, 40, 50, 60, 75, 90, 100, 120)
        for (ia in isoAmps) {
            for (uOhm in isoMicroOhms) {
                val watts1 = ia.toDouble() * ia.toDouble() * (uOhm * 1e-6)
                val watts3 = watts1 * 3.0
                emit(
                    McqTopic.RATINGS_252KV, "ISOLATOR / CRM",
                    "An off-load isolator carrying $ia A has a single-pole contact resistance of $uOhm μΩ. Calculate the resistive power loss per pole.",
                    "$ia A لوڈ والے آئسولیٹر کی ایک پول کانٹیکٹ ریزسٹنس $uOhm μΩ ہو تو فی پول پاور لاس کتنا ہوگا؟",
                    "${String.format("%.1f", watts1)} W",
                    "${String.format("%.1f", watts1 * 0.5)} W",
                    "${String.format("%.1f", watts1 * 2.0)} W",
                    "${String.format("%.1f", watts1 * 3.4)} W",
                    "P = I² × R = $ia² × $uOhm×10⁻⁶ = ${String.format("%.1f", watts1)} W/pole. Note: Isolators are NOT overcurrent tripping devices!",
                    "P = I² × R = ${String.format("%.1f", watts1)} W فی پول۔ یاد رکھیں: آئسولیٹر اوور کرنٹ ٹرپنگ آلہ نہیں ہے۔"
                )
                emit(
                    McqTopic.RATINGS_252KV, "ISOLATOR / 3-PH",
                    "A 3-phase isolator carrying balanced $ia A has $uOhm μΩ contact resistance on each pole. Estimate TOTAL 3-pole contact heating loss.",
                    "تھری فیز آئسولیٹر میں $ia A لوڈ اور ہر پول $uOhm μΩ ریزسٹنس پر کل تینوں پولز کا پاور لاس کیا ہوگا؟",
                    "${String.format("%.1f", watts3)} W",
                    "${String.format("%.1f", watts1)} W",
                    "${String.format("%.1f", watts3 * 1.75)} W",
                    "${String.format("%.1f", watts3 * 0.55)} W",
                    "Total P = 3 × I² × R = ${String.format("%.1f", watts3)} W. High resistance causes hot-spots visible in IR thermography.",
                    "کل پاور لاس = 3 × I² × R = ${String.format("%.1f", watts3)} W۔ زیادہ لاس گرم اسپاٹ پیدا کرتا ہے۔"
                )
            }
        }

        // ---- 7. 252kV Um vs Un & BREAKER Ir/Isc CHECKS (336 unique) ----
        val umPairs = listOf(
            11 to 12, 33 to 36, 66 to 72, 132 to 145, 220 to 245, 230 to 252, 500 to 550
        )
        val irSet = listOf(1250, 2000, 3150, 4000)
        val scSet = listOf(20, 25, 31, 40, 50, 63, 16, 28, 35, 45, 55, 70)
        for ((un, um) in umPairs) {
            for (ir in irSet) {
                for (isc in scSet) {
                    emit(
                        McqTopic.RATINGS_252KV, "IEC 60071 / Um",
                        "A substation switchgear unit is stamped Un=$un kV / Um=$um kV, Ir=$ir A, Isc=$isc kA. Which statement is engineering-correct?",
                        "ایک سوئچ گیئر پر Un=$un kV / Um=$um kV اور Ir=$ir A, Isc=$isc kA لکھا ہے؛ کون سا بیان درست ہے؟",
                        "Continuous $ir A & fault break $isc kA rms (max equip. V=$um kV)",
                        "Trips automatically by itself at exactly $ir A",
                        "Can only interrupt $ir A short-circuit fault current",
                        "Nominal system voltage must equal $um kV always",
                        "Um ($um kV) is highest equipment voltage (≥ Un $un kV); Ir ($ir A) is continuous current while Isc ($isc kA) is short-circuit breaking rating commanded by relays.",
                        "Um ($um kV) آلے کا زیادہ سے زیادہ برداشت وولٹیج ہے؛ Ir ($ir A) مسلسل لوڈ اور Isc ($isc kA) ریلے سے کنٹرول ہونے والی فالٹ بریکنگ طاقت ہے۔"
                    )
                }
            }
        }

        // ---- 8. CT SECONDARY CURRENT & BURDEN VA (440 unique) ----
        val ctPriList = listOf(200, 300, 400, 600, 800, 1000, 1200, 1600, 2000, 2500)
        val ctLoadPcts = listOf(15, 25, 35, 45, 55, 65, 75, 85, 95, 105, 115, 125)
        for (pri in ctPriList) {
            for (sec in listOf(5, 1)) {
                for (pct in ctLoadPcts) {
                    val iPri = pri * pct / 100.0
                    val iSec = iPri * sec / pri
                    emit(
                        McqTopic.CT_PT, "CT RATIO / IEC 61869",
                        "A $pri/${sec}A CT carries $pct% load (${String.format("%.0f", iPri)} A primary). What current flows in the secondary relay/meter loop?",
                        "$pri/${sec}A سی ٹی پر $pct% لوڈ (${String.format("%.0f", iPri)} A) ہو تو سیکنڈری کرنٹ کتنا ہوگا؟",
                        "${String.format("%.2f", iSec)} A",
                        "${String.format("%.2f", iSec * 1.45)} A",
                        "${String.format("%.2f", iSec * 0.58)} A",
                        "${String.format("%.2f", iSec * 2.1)} A",
                        "I_sec = I_pri × ($sec/$pri) = ${String.format("%.2f", iSec)} A. Note: CT does NOT trip independently—relays use this signal.",
                        "I_sec = ${String.format("%.2f", iSec)} A۔ سی ٹی خود ٹرپ نہیں ہوتا بلکہ سگنل ریلے کو دیتا ہے۔"
                    )
                }
            }
        }

        val iSecBurden = listOf(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0)
        val zLoopList = (1..25).map { it * 0.2 } // 0.2 to 5.0 Ω
        for (isec in iSecBurden) {
            for (z in zLoopList) {
                val va = isec * isec * z
                emit(
                    McqTopic.CT_PT, "CT BURDEN / VA",
                    "A CT secondary carries ${String.format("%.1f", isec)} A through total loop impedance (leads + relay) of ${String.format("%.1f", z)} Ω. Calculate the VA burden.",
                    "سی ٹی سیکنڈری کرنٹ ${String.format("%.1f", isec)} A اور لوپ امپیڈینس ${String.format("%.1f", z)} Ω ہو تو کل VA برڈن کیا ہوگا؟",
                    "${String.format("%.1f", va)} VA",
                    "${String.format("%.1f", isec * z)} VA",
                    "${String.format("%.1f", va * 1.65)} VA",
                    "${String.format("%.1f", va * 0.45)} VA",
                    "VA Burden = I_sec² × Z = ${String.format("%.1f", isec)}² × ${String.format("%.1f", z)} = ${String.format("%.1f", va)} VA (1A cuts loss 25× vs 5A!).",
                    "فارمولا: VA = I_sec² × Z = ${String.format("%.1f", va)} VA۔"
                )
            }
        }

        // ---- 9. PT / CVT SECONDARY VOLTAGE (160 unique) ----
        val ptKvList = listOf(11, 33, 66, 132, 220, 230, 400, 500)
        val vPctList = listOf(88, 92, 95, 97, 99, 100, 102, 104, 106, 110)
        for (kv in ptKvList) {
            for (vp in vPctList) {
                val secLL = 110.0 * vp / 100.0
                val secLN = secLL / SQRT3
                emit(
                    McqTopic.CT_PT, "PT / CVT RATIO",
                    "A ${kv}kV / 110V PT/CVT experiences $vp% of nominal primary voltage. What is its secondary line-to-line voltage?",
                    "${kv}kV / 110V پی ٹی پر نارمل کا $vp% وولٹیج ہو تو سیکنڈری لائن ٹو لائن وولٹیج کیا ہوگا؟",
                    "${String.format("%.1f", secLL)} V",
                    "${String.format("%.1f", secLN)} V",
                    "${String.format("%.1f", secLL * 1.25)} V",
                    "${String.format("%.1f", secLL * 0.72)} V",
                    "V_sec(L-L) = 110 × ($vp/100) = ${String.format("%.1f", secLL)} V. PT/CVT measures voltage only, NOT overcurrent protection!",
                    "V_sec(L-L) = ${String.format("%.1f", secLL)} V۔ پی ٹی/سی وی ٹی اوور کرنٹ پروٹیکشن کا آلہ نہیں ہے۔"
                )
                emit(
                    McqTopic.CT_PT, "PT / CVT L-N",
                    "On a ${kv}kV / 110V PT/CVT at $vp% bus voltage, calculate the secondary phase-to-neutral (L-N) voltage.",
                    "${kv}kV / 110V سی وی ٹی پر $vp% وولٹیج پر فیز ٹو نیوٹرل (L-N) سیکنڈری وولٹیج کتنا ہوگا؟",
                    "${String.format("%.1f", secLN)} V",
                    "${String.format("%.1f", secLL)} V",
                    "${String.format("%.1f", secLN * 1.38)} V",
                    "${String.format("%.1f", secLN * 0.65)} V",
                    "V_LN = V_LL ÷ √3 = ${String.format("%.1f", secLL)} ÷ 1.732 = ${String.format("%.1f", secLN)} V.",
                    "V_LN = V_LL ÷ √3 = ${String.format("%.1f", secLN)} V۔"
                )
            }
        }

        // ---- 10. TRANSFORMERS 10 TO 250 MVA: CURRENT, MW/MVAR, %VR, LOSSES (1140 unique) ----
        val txMvas = listOf(10.0, 13.0, 20.0, 26.0, 31.5, 40.0, 50.0, 63.0, 80.0, 100.0, 160.0, 250.0)
        val txKvs = listOf(11.0, 33.0, 66.0, 132.0, 220.0, 230.0, 500.0)
        for (mva in txMvas) {
            for (kv in txKvs) {
                for (loadFrac in listOf(1.0, 0.8)) {
                    val iAmps = (mva * loadFrac * 1000.0) / (SQRT3 * kv)
                    val pctLbl = (loadFrac * 100).roundToInt()
                    emit(
                        McqTopic.TRANSFORMER, "TX $mva MVA",
                        "Calculate the $pctLbl% load line current on the ${kv.toInt()} kV winding of a $mva MVA 3-phase power transformer.",
                        "$mva MVA ٹرانسفارمر کی ${kv.toInt()} kV سائیڈ پر $pctLbl% لوڈ پر لائن کرنٹ کتنا ہوگا؟",
                        "${String.format("%.1f", iAmps)} A",
                        "${String.format("%.1f", iAmps * 1.35)} A",
                        "${String.format("%.1f", iAmps * 0.68)} A",
                        "${String.format("%.1f", iAmps * 1.732)} A",
                        "I = (${mva * loadFrac} × 1000) ÷ (√3 × ${kv.toInt()}) ≈ ${String.format("%.1f", iAmps)} A.",
                        "فارمولا: I = (MVA×1000)/(√3×kV) ≈ ${String.format("%.1f", iAmps)} A۔"
                    )
                }
            }
        }

        val loadPcts = listOf(40, 55, 70, 80, 90, 100)
        val pfs = listOf(0.75, 0.80, 0.85, 0.90, 0.95)
        for (mva in txMvas) {
            for (lp in loadPcts) {
                for (pf in pfs) {
                    val s = mva * lp / 100.0
                    val mw = s * pf
                    val mvar = s * sin(acos(pf))
                    emit(
                        McqTopic.TRANSFORMER, "TX MW/MVAR",
                        "A $mva MVA transformer operates at $lp% loading (${String.format("%.1f", s)} MVA) and PF=$pf lagging. Find active power (MW) and reactive power (MVAR).",
                        "$mva MVA ٹرانسفارمر $lp% لوڈ اور PF=$pf پر کتنے MW اور MVAR سپلائی کرے گا؟",
                        "${String.format("%.2f", mw)} MW, ${String.format("%.2f", mvar)} MVAR",
                        "${String.format("%.2f", mvar)} MW, ${String.format("%.2f", mw)} MVAR",
                        "${String.format("%.2f", s)} MW, ${String.format("%.2f", mw * 0.5)} MVAR",
                        "${String.format("%.2f", mw * 0.82)} MW, ${String.format("%.2f", mvar * 1.25)} MVAR",
                        "P = S×cosφ = ${String.format("%.2f", mw)} MW; Q = S×sinφ = ${String.format("%.2f", mvar)} MVAR.",
                        "P = S×PF = ${String.format("%.2f", mw)} MW اور Q = S×sinφ = ${String.format("%.2f", mvar)} MVAR۔"
                    )
                }
            }
        }

        val pctRs = listOf(0.4, 0.55, 0.7, 0.85, 1.0, 1.2)
        val pctXs = listOf(6.0, 8.0, 10.0, 11.5, 12.5, 14.0)
        for (pr in pctRs) {
            for (px in pctXs) {
                for (pf in pfs) {
                    for (k in listOf(0.75, 1.0)) {
                        val vr = k * (pr * pf + px * sin(acos(pf)))
                        emit(
                            McqTopic.TRANSFORMER, "TX %VR",
                            "Estimate transformer % voltage regulation at ${(k * 100).roundToInt()}% load (lagging PF=$pf) with %R=$pr% and %X=$px%.",
                            "ٹرانسفارمر میں %R=$pr% اور %X=$px% ہو تو ${(k * 100).roundToInt()}% لوڈ اور PF=$pf پر %VR کتنا ہوگا؟",
                            "${String.format("%.2f", vr)}%",
                            "${String.format("%.2f", vr * 0.62)}%",
                            "${String.format("%.2f", vr * 1.44)}%",
                            "${String.format("%.2f", vr * 1.95)}%",
                            "%VR ≈ k·(%R·cosφ + %X·sinφ) ≈ ${String.format("%.2f", vr)}%.",
                            "فارمولا: %VR ≈ k·(%R·cosφ + %X·sinφ) ≈ ${String.format("%.2f", vr)}%۔"
                        )
                    }
                }
            }
        }

        val effPcts = listOf(30, 45, 60, 75, 85, 95, 100)
        for (mva in txMvas) {
            val coreKw = (mva * 0.75 + 6.0).roundToInt()
            val cuFlKw = (mva * 3.8 + 15.0).roundToInt()
            for (lp in effPcts) {
                for (pf in listOf(0.80, 0.90, 0.95)) {
                    val k = lp / 100.0
                    val totalLoss = coreKw + cuFlKw * k * k
                    emit(
                        McqTopic.TRANSFORMER, "TX LOSSES",
                        "A $mva MVA transformer has core loss $coreKw kW and full-load copper loss $cuFlKw kW. Find total loss at $lp% loading (PF=$pf).",
                        "$mva MVA ٹرانسفارمر میں کور لاس $coreKw kW اور فل لوڈ کاپر لاس $cuFlKw kW ہیں۔ $lp% لوڈ (PF=$pf) پر کل لاس کتنا ہوگا؟",
                        "${String.format("%.1f", totalLoss)} kW",
                        "${String.format("%.1f", coreKw + cuFlKw * k)} kW",
                        "${String.format("%.1f", totalLoss * 1.38)} kW",
                        "${String.format("%.1f", (coreKw + cuFlKw).toDouble() * 0.5)} kW",
                        "Total Loss = P_core + k²×P_cu = $coreKw + ${String.format("%.2f", k * k)}×$cuFlKw = ${String.format("%.1f", totalLoss)} kW.",
                        "کاپر لاس لوڈ کے مربع (k²) سے بدلتے ہیں: کل لاس = ${String.format("%.1f", totalLoss)} kW۔"
                    )
                }
            }
        }

        // ---- 11. 3-PHASE POWER, PF CORRECTION, BATTERY, ENERGY, EARTHING, IDMT ----
        val pKvs = listOf(0.4, 11.0, 33.0, 66.0, 132.0, 220.0)
        val pAmps = listOf(50, 100, 150, 200, 250, 350, 500, 650, 800, 1000)
        for (kv in pKvs) {
            for (ia in pAmps) {
                for (pf in pfs) {
                    val kw = SQRT3 * kv * ia * pf
                    val ansStr = if (kw >= 1000) "${String.format("%.2f", kw / 1000.0)} MW" else "${String.format("%.1f", kw)} kW"
                    val d1Str = if (kw >= 1000) "${String.format("%.2f", kw * 1.32 / 1000.0)} MW" else "${String.format("%.1f", kw * 1.32)} kW"
                    val d2Str = if (kw >= 1000) "${String.format("%.2f", kw * 0.68 / 1000.0)} MW" else "${String.format("%.1f", kw * 0.68)} kW"
                    val d3Str = if (kw >= 1000) "${String.format("%.2f", kw * 1.73 / 1000.0)} MW" else "${String.format("%.1f", kw * 1.73)} kW"
                    emit(
                        McqTopic.CALCULATIONS, "3-PH POWER",
                        "Calculate 3-phase active power P for V_LL = $kv kV, I = $ia A, and lagging PF = $pf.",
                        "تھری فیز وولٹیج $kv kV، کرنٹ $ia A اور پاور فیکٹر $pf پر ایکٹیو پاور کیا ہوگی؟",
                        ansStr, d1Str, d2Str, d3Str,
                        "P = √3 × V_LL × I × PF = $ansStr.",
                        "فارمولا: P = √3·V·I·PF = $ansStr۔"
                    )
                }
            }
        }

        val capMws = listOf(2, 4, 6, 8, 10, 12, 15, 20, 25, 30, 35, 40)
        val pf1List = listOf(0.68, 0.72, 0.76, 0.80, 0.84)
        val pf2List = listOf(0.90, 0.93, 0.95, 0.98)
        for (mw in capMws) {
            for (pf1 in pf1List) {
                for (pf2 in pf2List) {
                    val qc = mw * (tan(acos(pf1)) - tan(acos(pf2)))
                    emit(
                        McqTopic.CALCULATIONS, "PF CORRECTION",
                        "Calculate capacitor bank rating (MVAR) to improve a $mw MW load from PF $pf1 to $pf2.",
                        "$mw MW لوڈ کا پاور فیکٹر $pf1 سے $pf2 کرنے کے لیے کتنے MVAR کیپیسٹر درکار ہوں گے؟",
                        "${String.format("%.2f", qc)} MVAR",
                        "${String.format("%.2f", qc * 0.65)} MVAR",
                        "${String.format("%.2f", qc * 1.38)} MVAR",
                        "${String.format("%.2f", qc * 1.82)} MVAR",
                        "Qc = P × (tan φ₁ − tan φ₂) = ${String.format("%.2f", qc)} MVAR.",
                        "فارمولا: Qc = P·(tanφ₁ − tanφ₂) = ${String.format("%.2f", qc)} MVAR۔"
                    )
                }
            }
        }

        val batAhs = listOf(100, 150, 200, 250, 300, 350, 400, 450, 500, 600)
        val batLoads = listOf(10, 15, 20, 25, 30, 40, 60, 80)
        for (ah in batAhs) {
            for (ld in batLoads) {
                for (eta in listOf(0.75, 0.80, 0.85)) {
                    val hrs = (ah * eta) / ld
                    emit(
                        McqTopic.BATTERY_DC, "DC BACKUP",
                        "Estimate backup hours for a $ah Ah substation battery bank carrying $ld A DC load with usable factor $eta.",
                        "$ah Ah بیٹری بینک $ld A ڈی سی لوڈ (یوز ایبل فیکٹر $eta) پر کتنے گھنٹے بیک اپ دے گا؟",
                        "${String.format("%.1f", hrs)} h",
                        "${String.format("%.1f", hrs * 1.35)} h",
                        "${String.format("%.1f", hrs * 0.65)} h",
                        "${String.format("%.1f", hrs * 1.78)} h",
                        "T = (Ah × η) ÷ I_dc = ($ah × $eta) ÷ $ld ≈ ${String.format("%.1f", hrs)} hours.",
                        "بیک اپ ٹائم = ($ah × $eta) ÷ $ld ≈ ${String.format("%.1f", hrs)} گھنٹے۔"
                    )
                }
            }
        }

        val enMws = listOf(1, 2, 3, 5, 8, 10, 12, 15, 20, 25, 35, 50)
        val enHrs = listOf(2, 4, 6, 8, 10, 12, 18, 24)
        for (mw in enMws) {
            for (h in enHrs) {
                for (rate in listOf(15, 25, 35)) {
                    val mwh = mw * h
                    emit(
                        McqTopic.CALCULATIONS, "ENERGY / MWh",
                        "A feeder delivers steady $mw MW for $h hours at illustrative tariff $rate units/MWh. What is total energy delivered?",
                        "ایک فیڈر $mw MW مسلسل $h گھنٹے دے تو کل کتنی انرجی (MWh) ہوگی (ٹیرف $rate)؟",
                        "$mwh MWh",
                        "${mwh + mw} MWh",
                        "${(mwh * 0.5)} MWh",
                        "${(mwh * 2)} MWh",
                        "Energy = P × t = $mw × $h = $mwh MWh (${mwh * 1000} kWh).",
                        "انرجی = $mw × $h = $mwh MWh۔"
                    )
                }
            }
        }

        // Earthing resistance fault current & target check (300 unique)
        val earthTargets = listOf(0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.8, 1.0, 1.5, 2.0)
        val earthMeas = listOf(0.08, 0.15, 0.22, 0.28, 0.35, 0.42, 0.48, 0.55, 0.68, 0.85, 1.1, 1.4, 1.8, 2.4, 3.2)
        for (tgt in earthTargets) {
            for (m in earthMeas) {
                val diff = m - tgt
                val pass = m <= tgt
                emit(
                    McqTopic.SWITCHYARD, "EARTHING / IEEE 80",
                    "A field test records earth resistance $m Ω against a project learning target of $tgt Ω. What is the difference (Δ = R_meas − R_target)?",
                    "ارتھنگ ریڈنگ $m Ω ہے اور ٹارگٹ $tgt Ω ہے۔ فرق (Δ) اور نتیجہ کیا ہوگا؟",
                    "${String.format("%+.2f", diff)} Ω (${if (pass) "PASS" else "REVIEW"})",
                    "${String.format("%+.2f", -diff)} Ω (${if (!pass) "PASS" else "REVIEW"})",
                    "${String.format("%.2f", m + tgt)} Ω (PASS)",
                    "${String.format("%.2f", m * tgt)} Ω (REVIEW)",
                    "Δ = $m − $tgt = ${String.format("%+.2f", diff)} Ω. Always follow approved grounding design, not one universal number.",
                    "فرق = ${String.format("%+.2f", diff)} Ω۔ اصل حد منظور شدہ پروجیکٹ ڈیزائن کے مطابق طے ہوتی ہے۔"
                )
                val gpr = (2000.0 * m).roundToInt()
                emit(
                    McqTopic.SWITCHYARD, "EARTHING GPR",
                    "If 2.0 kA earth-fault current flows into a grid of resistance $m Ω against target $tgt Ω, estimate Ground Potential Rise (GPR = I × R).",
                    "2.0 kA ارتھ فالٹ کرنٹ اور $m Ω مزاحمت (ٹارگٹ $tgt Ω) پر GPR کتنا ہوگا؟",
                    "$gpr V",
                    "${(gpr * 0.5).roundToInt()} V",
                    "${(gpr * 1.5).roundToInt()} V",
                    "${(gpr * 2.2).roundToInt()} V",
                    "GPR = I_f × R_g = 2000 × $m = $gpr V.",
                    "GPR = 2000 × $m = $gpr وولٹ۔"
                )
            }
        }

        // Protection IEC Standard Inverse IDMT trip times (192 unique)
        val psmList = listOf(2, 3, 4, 5, 6, 8, 12, 16)
        val tmsList = listOf(0.05, 0.08, 0.1, 0.15, 0.2, 0.25, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8)
        for (psm in psmList) {
            for (tms in tmsList) {
                val tripSec = (0.14 * tms) / (psm.toDouble().pow(0.02) - 1.0)
                emit(
                    McqTopic.PROTECTION, "IDMT / ANSI 51",
                    "Using IEC Standard Inverse curve t = 0.14·TMS/(PSM^0.02 − 1), calculate trip time for PSM = $psm and TMS = $tms.",
                    "IEC اسٹینڈرڈ انورس کرو میں PSM = $psm اور TMS = $tms پر ریلے ٹرپ ٹائم کتنا ہوگا؟",
                    "${String.format("%.2f", tripSec)} s",
                    "${String.format("%.2f", tripSec * 0.55)} s",
                    "${String.format("%.2f", tripSec * 1.48)} s",
                    "${String.format("%.2f", tripSec * 2.2)} s",
                    "t = (0.14 × $tms) ÷ ($psm^0.02 − 1) ≈ ${String.format("%.2f", tripSec)} seconds.",
                    "فارمولے کے مطابق ٹرپ ٹائم ≈ ${String.format("%.2f", tripSec)} سیکنڈ۔"
                )
                emit(
                    McqTopic.PROTECTION, "IDMT / 51N",
                    "An earth-fault 51N IEC SI relay with TMS = $tms sees fault multiple PSM = $psm. What approximate operating time commands the CB trip coil?",
                    "51N ارتھ فالٹ ریلے (TMS=$tms، PSM=$psm) تقریباً کتنی دیر میں بریکر کو ٹرپ کمانڈ دے گی؟",
                    "${String.format("%.2f", tripSec)} s",
                    "${String.format("%.2f", tripSec * 1.6)} s",
                    "${String.format("%.2f", tripSec * 0.45)} s",
                    "${String.format("%.2f", tms * psm)} s",
                    "Numerical relay calculates t ≈ ${String.format("%.2f", tripSec)} s using CT signal and fires DC trip coil.",
                    "ریلے سی ٹی سگنل پڑھ کر ≈ ${String.format("%.2f", tripSec)} سیکنڈ میں بریکر کو ٹرپ کرواتی ہے۔"
                )
            }
        }
    }
}
