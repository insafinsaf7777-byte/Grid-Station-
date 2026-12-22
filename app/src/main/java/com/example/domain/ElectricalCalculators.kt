package com.example.domain

import com.example.data.model.CableSpec
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class CalculationOutput(
    val title: String,
    val primaryValue: String,
    val secondaryLine: String,
    val formulaUsed: String,
    val steps: List<String>,
    val assumptionsNote: String,
    val urduNote: String,
    val isWarning: Boolean = false,
    val verdictBadge: String? = null,
    val isPass: Boolean? = null
)

object ElectricalCalculators {
    private const val SQRT3 = 1.7320508075688772

    // A. Three-Phase / Single-Phase Power & Apparent/Reactive
    fun calculatePower(
        isThreePhase: Boolean,
        voltageVolts: Double,
        currentAmps: Double,
        powerFactor: Double,
        hours: Double = 1.0,
        tariffPerKwh: Double = 0.0
    ): CalculationOutput? {
        if (voltageVolts <= 0 || currentAmps < 0 || powerFactor !in 0.01..1.0) return null
        val factor = if (isThreePhase) SQRT3 else 1.0
        val sKva = factor * voltageVolts * currentAmps / 1000.0
        val pKw = sKva * powerFactor
        val qKvar = sqrt((sKva * sKva - pKw * pKw).coerceAtLeast(0.0))
        val kwh = pKw * hours.coerceAtLeast(0.0)
        val cost = kwh * tariffPerKwh.coerceAtLeast(0.0)
        val phaseLabel = if (isThreePhase) "3-Phase (Line-to-Line)" else "1-Phase"
        val steps = mutableListOf(
            "Phase Mode: $phaseLabel | V = ${fmt(voltageVolts)} V, I = ${fmt(currentAmps)} A, PF = ${fmt(powerFactor)}",
            "S(kVA) = ${if (isThreePhase) "√3" else "1"} × ${fmt(voltageVolts)} × ${fmt(currentAmps)} ÷ 1000 = ${fmt(sKva)} kVA (${fmt(sKva / 1000.0, 3)} MVA)",
            "P(kW) = S × PF = ${fmt(sKva)} × ${fmt(powerFactor)} = ${fmt(pKw)} kW (${fmt(pKw / 1000.0, 3)} MW)",
            "Q(kVAR) = √(S² − P²) = √(${fmt(sKva)}² − ${fmt(pKw)}²) = ${fmt(qKvar)} kVAR (${fmt(qKvar / 1000.0, 3)} MVAR)"
        )
        if (hours > 0) {
            steps += "Energy E = ${fmt(pKw)} kW × ${fmt(hours)} h = ${fmt(kwh)} kWh" +
                if (tariffPerKwh > 0) " | Cost ≈ ${fmt(cost)}" else ""
        }
        return CalculationOutput(
            title = if (isThreePhase) "Three-Phase Power Result" else "Single-Phase Power Result",
            primaryValue = if (pKw >= 1000) "${fmt(pKw / 1000.0, 3)} MW" else "${fmt(pKw, 2)} kW",
            secondaryLine = "S = ${if (sKva >= 1000) "${fmt(sKva / 1000.0, 3)} MVA" else "${fmt(sKva, 2)} kVA"}  •  Q = ${if (qKvar >= 1000) "${fmt(qKvar / 1000.0, 3)} MVAR" else "${fmt(qKvar, 2)} kVAR"}",
            formulaUsed = if (isThreePhase)
                "P(kW)=√3·V·I·PF/1000 | S(kVA)=√3·V·I/1000 | Q=√(S²−P²)"
            else
                "P(kW)=V·I·PF/1000 | S(kVA)=V·I/1000 | Q=√(S²−P²)",
            steps = steps,
            assumptionsNote = "Balanced sinusoidal load; voltage entered MUST be line-to-line (V_LL) for 3-phase calculations.",
            urduNote = "تھری فیز حساب کے لیے وولٹیج ہمیشہ لائن ٹو لائن اور پاور فیکٹر درج کرنا ضروری ہے۔"
        )
    }

    // B. Power Conversions (kW<->MW, kVA<->MVA, MVA<->MW)
    fun convertPowerUnit(value: Double, mode: String, pf: Double): CalculationOutput? {
        if (value < 0 || pf !in 0.01..1.0) return null
        return when (mode) {
            "kW → MW" -> CalculationOutput("kW to MW", "${fmt(value / 1000.0, 4)} MW", "${fmt(value)} kW ÷ 1000", "MW = kW / 1000",
                listOf("Input = ${fmt(value)} kW", "MW = ${fmt(value)} ÷ 1000 = ${fmt(value / 1000.0, 4)} MW"),
                "Exact metric conversion.", "ایک میگا واٹ میں 1000 کلو واٹ ہوتے ہیں۔")
            "MW → kW" -> CalculationOutput("MW to kW", "${fmt(value * 1000.0, 1)} kW", "${fmt(value)} MW × 1000", "kW = MW × 1000",
                listOf("Input = ${fmt(value)} MW", "kW = ${fmt(value)} × 1000 = ${fmt(value * 1000.0, 1)} kW"),
                "Exact metric conversion.", "میگا واٹ کو 1000 سے ضرب دینے پر کلو واٹ ملتے ہیں۔")
            "kVA → MVA" -> CalculationOutput("kVA to MVA", "${fmt(value / 1000.0, 4)} MVA", "${fmt(value)} kVA ÷ 1000", "MVA = kVA / 1000",
                listOf("Input = ${fmt(value)} kVA", "MVA = ${fmt(value)} ÷ 1000 = ${fmt(value / 1000.0, 4)} MVA"),
                "Exact apparent power conversion.", "ایک ایم وی اے میں 1000 کے وی اے ہوتے ہیں۔")
            "MVA → kVA" -> CalculationOutput("MVA to kVA", "${fmt(value * 1000.0, 1)} kVA", "${fmt(value)} MVA × 1000", "kVA = MVA × 1000",
                listOf("Input = ${fmt(value)} MVA", "kVA = ${fmt(value)} × 1000 = ${fmt(value * 1000.0, 1)} kVA"),
                "Exact apparent power conversion.", "ایم وی اے کو 1000 سے ضرب دیں۔")
            "MVA → MW" -> {
                val mw = value * pf
                val mvar = sqrt((value * value - mw * mw).coerceAtLeast(0.0))
                CalculationOutput("MVA to MW", "${fmt(mw, 3)} MW", "MVAR = ${fmt(mvar, 3)} MVAR @ PF=${fmt(pf)}",
                    "MW = MVA × cos φ",
                    listOf("Input = ${fmt(value)} MVA, PF = ${fmt(pf)}", "MW = ${fmt(value)} × ${fmt(pf)} = ${fmt(mw, 3)} MW", "MVAR = √(${fmt(value)}² − ${fmt(mw, 3)}²) = ${fmt(mvar, 3)} MVAR"),
                    "Active power strictly requires Power Factor (cos φ).", "ایکٹیو پاور (MW) نکالنے کے لیے پاور فیکٹر ضروری ہے۔")
            }
            "MW → MVA" -> {
                val mva = value / pf
                val mvar = sqrt((mva * mva - value * value).coerceAtLeast(0.0))
                CalculationOutput("MW to MVA", "${fmt(mva, 3)} MVA", "MVAR = ${fmt(mvar, 3)} MVAR @ PF=${fmt(pf)}",
                    "MVA = MW / cos φ",
                    listOf("Input = ${fmt(value)} MW, PF = ${fmt(pf)}", "MVA = ${fmt(value)} ÷ ${fmt(pf)} = ${fmt(mva, 3)} MVA", "MVAR = ${fmt(mvar, 3)} MVAR"),
                    "Apparent power depends on load power factor.", "اپیرنٹ پاور پاور فیکٹر پر منحصر ہوتی ہے۔")
            }
            else -> null
        }
    }

    // C. Power -> Current (kW / MW / MVA -> Ampere) — NEVER ignores Voltage, Phase, PF
    fun calculateCurrentFromPower(
        isThreePhase: Boolean,
        powerValue: Double,
        powerUnit: String, // "kW", "MW", "kVA", "MVA"
        voltageKv: Double,
        powerFactor: Double
    ): CalculationOutput? {
        if (powerValue <= 0 || voltageKv <= 0) return null
        val isActive = powerUnit == "kW" || powerUnit == "MW"
        if (isActive && powerFactor !in 0.01..1.0) return null
        val scaleToKw = if (powerUnit == "MW" || powerUnit == "MVA") 1000.0 else 1.0
        val baseS_kVA = if (isActive) (powerValue * scaleToKw) / powerFactor else (powerValue * scaleToKw)
        val denom = (if (isThreePhase) SQRT3 else 1.0) * voltageKv
        val amps = baseS_kVA / denom
        return CalculationOutput(
            title = "Line Current Calculation",
            primaryValue = "${fmt(amps, 2)} A",
            secondaryLine = "S = ${fmt(baseS_kVA, 2)} kVA @ ${fmt(voltageKv, 2)} kV ${if (isThreePhase) "3-Ph L-L" else "1-Ph"}",
            formulaUsed = if (isActive)
                "I = P(kW) / (${if (isThreePhase) "√3" else "1"} × V(kV) × PF)"
            else
                "I = S(kVA) / (${if (isThreePhase) "√3" else "1"} × V(kV))",
            steps = listOf(
                "Input Power = ${fmt(powerValue)} $powerUnit" + if (isActive) ", PF = ${fmt(powerFactor)}" else "",
                "Equivalent Apparent Power S = ${fmt(baseS_kVA, 2)} kVA",
                "Line-to-Line Voltage = ${fmt(voltageKv, 3)} kV (${if (isThreePhase) "3-Phase" else "1-Phase"})",
                "I = ${fmt(baseS_kVA, 2)} ÷ (${if (isThreePhase) "1.732" else "1"} × ${fmt(voltageKv, 3)}) = ${fmt(amps, 2)} A"
            ),
            assumptionsNote = "Never calculate Amps ↔ MW without specifying Voltage, Phase Configuration, and Power Factor.",
            urduNote = "بغیر وولٹیج، فیز کنکشن اور پاور فیکٹر کے ایمپیئر اور میگا واٹ کی تبدیلی ممکن نہیں۔"
        )
    }

    // D. Transformer Engineering (Full-load HV/LV, MW/MVAR, PF, %VR, Efficiency, %Z, Cooling)
    fun calculateTransformer(
        mvaRating: Double,
        hvKv: Double,
        lvKv: Double,
        impedancePct: Double,
        loadMva: Double,
        coreLossKw: Double,
        copperLossKw: Double,
        powerFactor: Double = 0.90,
        percentR: Double = 0.65,
        ambientTempC: Double = 35.0,
        coolingStage: String = "ONAF"
    ): CalculationOutput? {
        if (mvaRating <= 0 || hvKv <= 0 || lvKv <= 0 || impedancePct <= 0 || powerFactor !in 0.1..1.0) return null
        val iHv = (mvaRating * 1000.0) / (SQRT3 * hvKv)
        val iLv = (mvaRating * 1000.0) / (SQRT3 * lvKv)
        val vRatio = hvKv / lvKv
        val loadingPct = (loadMva / mvaRating) * 100.0
        val kLoad = loadMva / mvaRating
        val iLoadHv = iHv * kLoad
        val iLoadLv = iLv * kLoad
        val iScLvKa = (iLv / (impedancePct / 100.0)) / 1000.0
        val mwLoad = loadMva * powerFactor
        val sinPhi = sin(acos(powerFactor))
        val mvarLoad = loadMva * sinPhi
        val pOutKw = mwLoad * 1000.0
        val totalLossKw = coreLossKw + copperLossKw * kLoad * kLoad
        val efficiency = if (pOutKw + totalLossKw > 0) (pOutKw / (pOutKw + totalLossKw)) * 100.0 else 0.0
        val pctX = sqrt((impedancePct * impedancePct - percentR * percentR).coerceAtLeast(0.0))
        val vrFullPct = percentR * powerFactor + pctX * sinPhi
        val vrLoadPct = kLoad * vrFullPct
        val approxTopOilC = (ambientTempC + 20.0 + 38.0 * kLoad * kLoad).coerceAtMost(130.0)
        val coolingNote = when {
            loadingPct > 100.0 -> "OVERLOAD! Check emergency rating & OTI/WTI immediately."
            coolingStage == "ONAN" && loadingPct > 75.0 -> "Near ONAN limit — verify ONAF cooling fan bank auto-start."
            approxTopOilC > 85.0 -> "High estimated top-oil (${fmt(approxTopOilC, 1)}°C) — inspect radiators & fans."
            else -> "$coolingStage cooling adequate for current ambient (${fmt(ambientTempC, 0)}°C)."
        }
        return CalculationOutput(
            title = "Transformer Ratings & Performance",
            primaryValue = "HV: ${fmt(iHv, 1)} A  |  LV: ${fmt(iLv, 0)} A",
            secondaryLine = "Load: ${fmt(loadingPct, 1)}% (${fmt(mwLoad, 2)} MW, ${fmt(mvarLoad, 2)} MVAR) • %VR: ${fmt(vrLoadPct, 2)}% • η: ${fmt(efficiency, 2)}%",
            formulaUsed = "I_FL=(MVA×1000)/(√3×kV) | %VR≈k·(%R·cosφ+%X·sinφ) | Loss=P_c+k²·P_cu",
            steps = listOf(
                "Voltage Ratio = ${fmt(hvKv)} ÷ ${fmt(lvKv)} = ${fmt(vRatio, 2)} : 1 (${coolingStage})",
                "Rated FL Current: HV = ${fmt(iHv, 2)} A | LV = ${fmt(iLv, 1)} A",
                "Actual Load Current @ ${fmt(loadMva)} MVA (${fmt(loadingPct, 1)}%): HV = ${fmt(iLoadHv, 2)} A | LV = ${fmt(iLoadLv, 1)} A",
                "Active / Reactive @ PF ${fmt(powerFactor, 2)}: P = ${fmt(mwLoad, 2)} MW  |  Q = ${fmt(mvarLoad, 2)} MVAR",
                "Voltage Regulation (%R=${fmt(percentR, 2)}%, %X=${fmt(pctX, 2)}%): Full-load ≈ ${fmt(vrFullPct, 2)}% | At load ≈ ${fmt(vrLoadPct, 2)}%",
                "Approx LV Short-Circuit Current (infinite HV bus) ≈ ${fmt(iScLvKa, 2)} kA",
                "Total Losses = ${fmt(coreLossKw)} + ${fmt(copperLossKw)}×(${fmt(kLoad, 2)})² = ${fmt(totalLossKw, 1)} kW → η = ${fmt(efficiency, 2)}%",
                "Thermal & Cooling Advisory: Est. Top-Oil ≈ ${fmt(approxTopOilC, 0)}°C — $coolingNote"
            ),
            assumptionsNote = "Indicative engineering calculations. Verify exact %R, %X, losses, cooling curve, and loading guide limits (IEC 60076-7 / IEEE C57.91) from the FAT sheet.",
            urduNote = "یہ حسابات معیاری ریفرنس فارمولوں پر مبنی ہیں۔ اصل لاسز، کولنگ اور لوڈ لمٹ کے لیے FAT رپورٹ اور IEC/IEEE معیار چیک کریں۔",
            isWarning = loadingPct > 100.0 || approxTopOilC > 85.0
        )
    }

    // D2. 11kV XLPE Feeder Cable Sizing, Voltage Drop & Short-Circuit Withstand
    fun calculateCableSizing(
        voltageKv: Double,
        loadValue: Double,
        isMw: Boolean,
        powerFactor: Double,
        isCopper: Boolean,
        lengthMeters: Double,
        installationMethod: String, // "Buried", "Tray", "Duct"
        parallelRuns: Int,
        faultKa: Double,
        faultDurationSec: Double,
        specs: List<CableSpec>
    ): CalculationOutput? {
        if (voltageKv <= 0 || loadValue <= 0 || powerFactor !in 0.1..1.0 || lengthMeters <= 0 || parallelRuns !in 1..6 || faultDurationSec <= 0 || specs.isEmpty()) return null
        val loadKw = if (isMw) loadValue * 1000.0 else loadValue
        val loadKva = loadKw / powerFactor
        val totalCurrentA = loadKva / (SQRT3 * voltageKv)
        val perRunCurrentA = totalCurrentA / parallelRuns

        val deratingFactor = when (installationMethod) {
            "Tray" -> 0.92
            "Duct" -> 0.80
            else -> 0.88 // Direct buried soil/grouping allowance
        }

        val kAdiabatic = if (isCopper) 143.0 else 94.0 // XLPE 90°C -> 250°C IEC 60949
        val minScAreaMm2 = (faultKa * 1000.0 * sqrt(faultDurationSec)) / kAdiabatic

        fun baseAmpacity(s: CableSpec): Int = when {
            isCopper && installationMethod == "Tray" -> s.ampacityCuTray
            isCopper -> s.ampacityCuBuried
            installationMethod == "Tray" -> s.ampacityAlTray
            else -> s.ampacityAlBuried
        }

        val recommended = specs.firstOrNull { spec ->
            val deratedAmp = baseAmpacity(spec) * deratingFactor
            deratedAmp >= perRunCurrentA && spec.sizeMm2 >= minScAreaMm2
        } ?: specs.last()

        val deratedPerRun = baseAmpacity(recommended) * deratingFactor
        val totalDeratedA = deratedPerRun * parallelRuns
        val thermalLoadingPct = (perRunCurrentA / deratedPerRun) * 100.0

        val rOhmKm = if (isCopper) recommended.rCuOhmPerKm else recommended.rAlOhmPerKm
        val xOhmKm = recommended.xOhmPerKm
        val sinPhi = sin(acos(powerFactor))
        val lengthKm = lengthMeters / 1000.0
        val dropVolts = SQRT3 * perRunCurrentA * lengthKm * (rOhmKm * powerFactor + xOhmKm * sinPhi)
        val dropPct = (dropVolts / (voltageKv * 1000.0)) * 100.0

        val scWithstandKa = (kAdiabatic * recommended.sizeMm2) / (1000.0 * sqrt(faultDurationSec))
        val ampOk = totalDeratedA >= totalCurrentA
        val scOk = scWithstandKa >= faultKa
        val vdOk = dropPct <= 5.0
        val overallPass = ampOk && scOk && vdOk

        val matLabel = if (isCopper) "Copper (Cu)" else "Aluminium (Al)"
        return CalculationOutput(
            title = "11kV XLPE Cable Sizing Result",
            primaryValue = "$parallelRuns × ${recommended.sizeMm2} mm² (${recommended.approxKcmil} kcmil)",
            secondaryLine = "$matLabel • I_total: ${fmt(totalCurrentA, 1)} A • VD: ${fmt(dropPct, 2)}% • I_sc cap: ${fmt(scWithstandKa, 1)} kA",
            formulaUsed = "I=P/(√3·V·PF) | ΔV=√3·I_run·L(km)·(R·cosφ+X·sinφ) | I_sc=(k·A)/(1000·√t)",
            steps = listOf(
                "Total Design Current = ${fmt(loadKw, 1)} kW ÷ (√3 × ${fmt(voltageKv, 1)} kV × ${fmt(powerFactor, 2)}) = ${fmt(totalCurrentA, 1)} A (${fmt(perRunCurrentA, 1)} A/run)",
                "Installation: $installationMethod (Derating Factor = ${fmt(deratingFactor, 2)}) → Derated Ampacity/run = ${fmt(deratedPerRun, 0)} A (${fmt(totalDeratedA, 0)} A total)",
                "Thermal Loading = ${fmt(thermalLoadingPct, 1)}% of derated 90°C XLPE limit (${if (ampOk) "OK" else "EXCEEDS — increase runs or size!"})",
                "3-Ph Voltage Drop (${fmt(lengthMeters, 0)} m): ΔV = ${fmt(dropVolts, 1)} V → ${fmt(dropPct, 2)}% (${if (vdOk) "≤5% typical OK" else ">5% HIGH — add parallel run!"})",
                "Adiabatic SC Withstand (k=${kAdiabatic.toInt()}, t=${fmt(faultDurationSec, 2)} s): Min Area = ${fmt(minScAreaMm2, 0)} mm² | Selected = ${fmt(scWithstandKa, 1)} kA (${if (scOk) "OK" else "INSUFFICIENT!"})"
            ),
            assumptionsNote = "IMPORTANT: Cable failure does NOT occur at one universal current value! Actual rating depends on soil thermal resistivity, burial depth, grouping, ambient temperature, sheath bonding & manufacturer IEC 60287 datasheet.",
            urduNote = "اہم وضاحت: کیبل کسی ایک ہی مقررہ کرنٹ پر فیل نہیں ہوتی۔ اصل گنجائش زمین کی حرارت، گہرائی، گروپنگ، شیلڈ بانڈنگ اور کمپنی کی ڈیٹا شیٹ پر منحصر ہوتی ہے۔",
            isWarning = !overallPass,
            verdictBadge = if (overallPass) "PASS — Meets Thermal, VD & SC" else "REVIEW — Increase Size or Parallel Runs",
            isPass = overallPass
        )
    }

    // E. CT & PT Secondary Ratio Calculator
    fun calculateCtPt(
        isCt: Boolean,
        primaryRated: Double,
        secondaryRated: Double,
        measuredPrimary: Double
    ): CalculationOutput? {
        if (primaryRated <= 0 || secondaryRated <= 0 || measuredPrimary < 0) return null
        val ratio = primaryRated / secondaryRated
        val secVal = measuredPrimary / ratio
        return if (isCt) {
            CalculationOutput(
                title = "CT Ratio & Secondary Current",
                primaryValue = "${fmt(secVal, 3)} A",
                secondaryLine = "CT Ratio = ${fmt(ratio, 1)} : 1  (${fmt(primaryRated, 0)}/${fmt(secondaryRated, 0)} A)",
                formulaUsed = "I_sec = I_pri × (I_ct_sec / I_ct_pri)",
                steps = listOf(
                    "CT Ratio = ${fmt(primaryRated, 0)} ÷ ${fmt(secondaryRated, 0)} = ${fmt(ratio, 2)}",
                    "Secondary Current = ${fmt(measuredPrimary)} ÷ ${fmt(ratio, 2)} = ${fmt(secVal, 3)} A",
                    "Load % of CT Rating = ${fmt((measuredPrimary / primaryRated) * 100.0, 1)}%"
                ),
                assumptionsNote = "SAFETY WARNING: NEVER open-circuit an energized CT secondary! Always apply shorting links first.",
                urduNote = "انتہائی اہم: چلتے ہوئے سی ٹی کی سیکنڈری کبھی اوپن نہ چھوڑیں ورنہ خطرناک ہائی وولٹیج بن جاتا ہے۔",
                isWarning = measuredPrimary > primaryRated * 1.2
            )
        } else {
            CalculationOutput(
                title = "PT / CVT Secondary Voltage",
                primaryValue = "${fmt(secVal, 2)} V L-L",
                secondaryLine = "PT Ratio = ${fmt(ratio, 1)} : 1  |  Phase L-N ≈ ${fmt(secVal / SQRT3, 2)} V",
                formulaUsed = "V_sec = V_pri / (V_pt_pri / V_pt_sec)",
                steps = listOf(
                    "PT Ratio = ${fmt(primaryRated)} ÷ ${fmt(secondaryRated)} = ${fmt(ratio, 2)} : 1",
                    "Secondary L-L = ${fmt(measuredPrimary)} ÷ ${fmt(ratio, 2)} = ${fmt(secVal, 2)} V",
                    "Secondary L-N = ${fmt(secVal, 2)} ÷ 1.732 = ${fmt(secVal / SQRT3, 2)} V"
                ),
                assumptionsNote = "SAFETY: Never short-circuit a PT secondary winding.",
                urduNote = "پی ٹی کے سیکنڈری ٹرمینلز کو کبھی شارٹ سرکٹ نہ کریں۔"
            )
        }
    }

    // F. Capacitor Bank & Power Factor Correction
    fun calculateCapacitorBank(
        activePowerMw: Double,
        existingPf: Double,
        targetPf: Double,
        busVoltageKv: Double
    ): CalculationOutput? {
        if (activePowerMw <= 0 || existingPf !in 0.1..0.999 || targetPf !in 0.1..0.999 || busVoltageKv <= 0) return null
        if (targetPf <= existingPf) {
            return CalculationOutput(
                title = "PF Correction Check",
                primaryValue = "0.00 MVAR",
                secondaryLine = "Target PF must exceed existing PF",
                formulaUsed = "Qc = P × (tan φ₁ − tan φ₂)",
                steps = listOf("Existing PF (${fmt(existingPf, 2)}) is already ≥ Target PF (${fmt(targetPf, 2)})."),
                assumptionsNote = "Over-compensation can push busbar voltage too high during light load.",
                urduNote = "مطلوبہ پاور فیکٹر موجودہ پاور فیکٹر سے زیادہ ہونا چاہیے۔",
                isWarning = true
            )
        }
        val phi1 = acos(existingPf)
        val phi2 = acos(targetPf)
        val qcMvar = activePowerMw * (tan(phi1) - tan(phi2))
        val capAmps = (qcMvar * 1000.0) / (SQRT3 * busVoltageKv)
        val oldMva = activePowerMw / existingPf
        val newMva = activePowerMw / targetPf
        val releasedMva = oldMva - newMva
        return CalculationOutput(
            title = "Capacitor Bank Sizing",
            primaryValue = "${fmt(qcMvar, 2)} MVAR",
            secondaryLine = "Bank I ≈ ${fmt(capAmps, 1)} A @ ${fmt(busVoltageKv, 1)} kV  •  Released: ${fmt(releasedMva, 2)} MVA",
            formulaUsed = "Qc = P × (tan φ₁ − tan φ₂)  |  I_c = (Qc×1000)/(√3×kV)",
            steps = listOf(
                "tan φ₁ = tan(acos(${fmt(existingPf, 2)})) = ${fmt(tan(phi1), 4)}",
                "tan φ₂ = tan(acos(${fmt(targetPf, 2)})) = ${fmt(tan(phi2), 4)}",
                "Qc = ${fmt(activePowerMw)} × (${fmt(tan(phi1), 4)} − ${fmt(tan(phi2), 4)}) = ${fmt(qcMvar, 2)} MVAR",
                "Old MVA = ${fmt(oldMva, 2)} MVA → New MVA = ${fmt(newMva, 2)} MVA (Released ${fmt(releasedMva, 2)} MVA)",
                "3-Phase Bank Current ≈ ${fmt(capAmps, 1)} A at ${fmt(busVoltageKv)} kV"
            ),
            assumptionsNote = "Check standard bank step sizes (e.g., 2.4 / 3.6 / 4.8 MVAR) and harmonic resonance before selecting detuning reactors.",
            urduNote = "کیپیسٹر بینک بند کرنے کے بعد ڈسچارج ٹائم (عام طور پر 5 منٹ) مکمل کیے بغیر دوبارہ آن نہ کریں۔"
        )
    }

    // G. Battery Bank, Charging Current, Backup & Specific Gravity Temp Correction
    fun calculateBatteryBank(
        cellCount: Int,
        cellFloatVoltage: Double,
        capacityAh: Double,
        dcLoadAmps: Double,
        usableFactor: Double = 0.85,
        measuredSg: Double = 1.225,
        tempCelsius: Double = 25.0
    ): CalculationOutput? {
        if (cellCount <= 0 || cellFloatVoltage <= 0 || capacityAh <= 0 || dcLoadAmps <= 0) return null
        val nomDc = cellCount * 2.0
        val totalFloat = cellCount * cellFloatVoltage
        val chargeC10 = capacityAh * 0.10
        val backupHours = (capacityAh * usableFactor.coerceIn(0.4, 1.0)) / dcLoadAmps
        val sgCorrected = measuredSg + 0.0007 * (tempCelsius - 25.0)
        return CalculationOutput(
            title = "DC Battery Bank & SG Assessment",
            primaryValue = "${fmt(totalFloat, 1)} V DC  •  ${fmt(backupHours, 1)} h",
            secondaryLine = "Nom: ${fmt(nomDc, 0)}V  •  C10 Charge: ${fmt(chargeC10, 1)} A  •  SG@25°C: ${fmt(sgCorrected, 4)}",
            formulaUsed = "V = N×V_cell | T = (Ah×η)/I_load | SG_25 = SG + 0.0007×(T−25)",
            steps = listOf(
                "Cells = $cellCount × ${fmt(cellFloatVoltage, 2)} V = ${fmt(totalFloat, 1)} V DC float (${fmt(nomDc, 0)} V nominal at 2V/cell)",
                "Typical C10 Recharge Current ≈ 0.10 × ${fmt(capacityAh, 0)} Ah = ${fmt(chargeC10, 1)} A",
                "Est. Backup = (${fmt(capacityAh, 0)} × ${fmt(usableFactor, 2)}) ÷ ${fmt(dcLoadAmps, 1)} A = ${fmt(backupHours, 2)} hours",
                "SG Temp Correction: ${fmt(measuredSg, 3)} + 0.0007 × (${fmt(tempCelsius, 1)} − 25) = ${fmt(sgCorrected, 4)} @ 25°C"
            ),
            assumptionsNote = "Battery type, electrolyte nominal SG, temperature reference, and recharge current MUST be confirmed against the battery manufacturer's manual.",
            urduNote = "ایس جی اور فلوٹ وولٹیج کی اصل حد بیٹری کی قسم اور مینوفیکچرر کی ہدایت کے مطابق طے ہوتی ہے۔"
        )
    }

    // H. Dedicated Earthing Resistance Calculator (User-configurable 0.1–0.5 Ω learning target)
    fun calculateEarthingAssessment(
        measuredOhms: Double,
        targetOhms: Double
    ): CalculationOutput? {
        if (measuredOhms < 0 || targetOhms <= 0) return null
        val diff = measuredOhms - targetOhms
        val pass = measuredOhms <= targetOhms
        val inspectionSteps = if (pass) {
            listOf(
                "Measured: ${fmt(measuredOhms, 3)} Ω  |  Selected Learning Target: ${fmt(targetOhms, 2)} Ω",
                "Difference = ${String.format("%+.3f", diff)} Ω  →  Meets the selected learning target (PASS).",
                "Next: Record reading in annual Earthing Register with date, weather/soil moisture, and test instrument calibration.",
                "Continue visual check of earth strips, riser welds, and crushed gravel layer."
            )
        } else {
            listOf(
                "Measured: ${fmt(measuredOhms, 3)} Ω  |  Selected Learning Target: ${fmt(targetOhms, 2)} Ω",
                "Difference = ${String.format("%+.3f", diff)} Ω  →  Does NOT meet selected learning target (REVIEW).",
                "Next Inspection 1: Inspect bolted test links, clamps, and riser strips for corrosion or loose lugs.",
                "Next Inspection 2: Re-check test stake placement (62% fall-of-potential rule) and ambient soil dryness.",
                "Next Inspection 3: Evaluate pit watering/approved soil enhancement or additional parallel earth electrodes per design."
            )
        }
        return CalculationOutput(
            title = "Earthing Resistance Assessment",
            primaryValue = "${fmt(measuredOhms, 3)} Ω",
            secondaryLine = "Target: ${fmt(targetOhms, 2)} Ω  •  Diff: ${String.format("%+.3f", diff)} Ω",
            formulaUsed = "Compare R_measured vs Selected Learning Target (Δ = R_meas − R_target)",
            steps = inspectionSteps,
            assumptionsNote = "IMPORTANT: This ${fmt(targetOhms, 2)} Ω value is a user-selected illustrative learning target, NOT a universal mandatory standard for every substation. Always apply the approved project grounding design & IEEE 80 / utility safety standards.",
            urduNote = if (pass)
                "پیمائش (${fmt(measuredOhms, 3)} اوہم) آپ کے منتخب کردہ ٹارگٹ (${fmt(targetOhms, 2)} اوہم) سے کم یا برابر ہے۔ حقیقی گرڈ کے لیے منظور شدہ پروجیکٹ ڈیزائن چیک کریں۔"
            else
                "توجہ درکار: پیمائش (${fmt(measuredOhms, 3)} اوہم) منتخب ٹارگٹ (${fmt(targetOhms, 2)} اوہم) سے زیادہ ہے۔ ارتھ پٹ، کلیمپ، نمی اور کنکشن کا فوری معائنہ کریں۔",
            isWarning = !pass,
            verdictBadge = if (pass) "PASS — Meets Target" else "REVIEW — Above Target",
            isPass = pass
        )
    }

    private fun fmt(value: Double, decimals: Int = 2): String {
        if (abs(value) < 0.00001) return "0"
        return String.format("%.${decimals}f", value)
    }
}
