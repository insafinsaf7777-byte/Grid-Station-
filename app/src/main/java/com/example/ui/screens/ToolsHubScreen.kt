package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.FormulaBookmarkEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.model.FormulaRef
import com.example.data.model.MaintenanceChecklistItem
import com.example.domain.CalculationOutput
import com.example.domain.ElectricalCalculators
import com.example.ui.theme.LocalGridAccents
import com.example.ui.theme.urduTextStyle

@Composable
fun ToolsHubScreen(
    initialTab: Int = 0, // 0=Calculators, 1=Earthing, 2=Maintenance, 3=Formulas
    formulas: List<FormulaRef>,
    bookmarkedFormulaIds: Set<String>,
    onToggleFormulaBookmark: (FormulaRef, Boolean) -> Unit,
    checklists: List<MaintenanceChecklistItem>,
    maintenanceRecords: List<MaintenanceRecordEntity>,
    onSaveMaintenanceRecord: (MaintenanceRecordEntity) -> Unit,
    onDeleteMaintenanceRecord: (Long) -> Unit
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
            listOf("Calculators", "Earthing Ω", "Maintenance", "Formulas").forEachIndexed { idx, lbl ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    modifier = Modifier.testTag("tools_tab_$idx"),
                    label = { Text(lbl) }
                )
            }
        }
        when (tab) {
            0 -> CalculatorCenterView()
            1 -> EarthingCalculatorView()
            2 -> MaintenanceChecklistView(checklists, maintenanceRecords, onSaveMaintenanceRecord, onDeleteMaintenanceRecord)
            else -> FormulasLibraryView(formulas, bookmarkedFormulaIds, onToggleFormulaBookmark)
        }
    }
}

@Composable
private fun CalculatorCenterView() {
    var category by remember { mutableIntStateOf(0) }
    val cats = listOf("Power", "Units", "Current (I)", "Transformer", "CT / PT", "Capacitor", "Battery/SG")
    var result by remember { mutableStateOf<CalculationOutput?>(null) }
    val accents = LocalGridAccents.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cats.forEachIndexed { i, title ->
                    FilterChip(
                        selected = category == i,
                        onClick = { category = i; result = null },
                        label = { Text(title) }
                    )
                }
            }
        }

        item {
            when (category) {
                0 -> PowerCalcForm { result = it }
                1 -> UnitConvertForm { result = it }
                2 -> PowerToCurrentForm { result = it }
                3 -> TransformerCalcForm { result = it }
                4 -> CtPtCalcForm { result = it }
                5 -> CapacitorCalcForm { result = it }
                else -> BatteryCalcForm { result = it }
            }
        }

        result?.let { out ->
            item { CalculationResultCard(out) }
        }
    }
}

@Composable
private fun PowerCalcForm(onResult: (CalculationOutput?) -> Unit) {
    var is3Ph by remember { mutableStateOf(true) }
    var v by remember { mutableStateOf("132000") }
    var i by remember { mutableStateOf("200") }
    var pf by remember { mutableStateOf("0.90") }
    var hrs by remember { mutableStateOf("24") }
    var tariff by remember { mutableStateOf("0") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = is3Ph, onClick = { is3Ph = true }, label = { Text("3-Phase (L-L)") })
            FilterChip(selected = !is3Ph, onClick = { is3Ph = false }, label = { Text("1-Phase") })
        }
        NumField(v, { v = it }, "Voltage V_LL (Volts, e.g. 400 / 11000 / 132000)")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(i, { i = it }, "Current (A)", Modifier.weight(1f))
            NumField(pf, { pf = it }, "Power Factor", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(hrs, { hrs = it }, "Hours (kWh)", Modifier.weight(1f))
            NumField(tariff, { tariff = it }, "Tariff/kWh", Modifier.weight(1f))
        }
        CalcButton("Calculate P / S / Q / kWh") {
            onResult(
                ElectricalCalculators.calculatePower(
                    is3Ph,
                    v.toDoubleOrNull() ?: 0.0,
                    i.toDoubleOrNull() ?: 0.0,
                    pf.toDoubleOrNull() ?: 0.0,
                    hrs.toDoubleOrNull() ?: 0.0,
                    tariff.toDoubleOrNull() ?: 0.0
                )
            )
        }
    }
}

@Composable
private fun UnitConvertForm(onResult: (CalculationOutput?) -> Unit) {
    val modes = listOf("kW → MW", "MW → kW", "kVA → MVA", "MVA → kVA", "MVA → MW", "MW → MVA")
    var mode by remember { mutableStateOf("MVA → MW") }
    var value by remember { mutableStateOf("40") }
    var pf by remember { mutableStateOf("0.85") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            modes.forEach { m -> FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) }) }
        }
        NumField(value, { value = it }, "Value")
        if (mode == "MVA → MW" || mode == "MW → MVA") {
            NumField(pf, { pf = it }, "Power Factor (cos φ, required)")
        }
        CalcButton("Convert Units") {
            onResult(ElectricalCalculators.convertPowerUnit(value.toDoubleOrNull() ?: 0.0, mode, pf.toDoubleOrNull() ?: 0.85))
        }
    }
}

@Composable
private fun PowerToCurrentForm(onResult: (CalculationOutput?) -> Unit) {
    var is3Ph by remember { mutableStateOf(true) }
    var unit by remember { mutableStateOf("MW") }
    var power by remember { mutableStateOf("20") }
    var kv by remember { mutableStateOf("132") }
    var pf by remember { mutableStateOf("0.90") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = is3Ph, onClick = { is3Ph = true }, label = { Text("3-Phase") })
            FilterChip(selected = !is3Ph, onClick = { is3Ph = false }, label = { Text("1-Phase") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("kW", "MW", "kVA", "MVA").forEach { u ->
                FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(power, { power = it }, "Power ($unit)", Modifier.weight(1f))
            NumField(kv, { kv = it }, "Voltage L-L (kV)", Modifier.weight(1f))
        }
        NumField(pf, { pf = it }, "Power Factor (required for kW/MW)")
        CalcButton("Calculate Line Current (A)") {
            onResult(ElectricalCalculators.calculateCurrentFromPower(is3Ph, power.toDoubleOrNull() ?: 0.0, unit, kv.toDoubleOrNull() ?: 0.0, pf.toDoubleOrNull() ?: 0.9))
        }
    }
}

@Composable
private fun TransformerCalcForm(onResult: (CalculationOutput?) -> Unit) {
    var mva by remember { mutableStateOf("26") }
    var hv by remember { mutableStateOf("132") }
    var lv by remember { mutableStateOf("11") }
    var z by remember { mutableStateOf("10.5") }
    var load by remember { mutableStateOf("20") }
    var core by remember { mutableStateOf("22") }
    var cu by remember { mutableStateOf("115") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(mva, { mva = it }, "Rating (MVA)", Modifier.weight(1f))
            NumField(load, { load = it }, "Actual Load (MVA)", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(hv, { hv = it }, "HV (kV)", Modifier.weight(1f))
            NumField(lv, { lv = it }, "LV (kV)", Modifier.weight(1f))
            NumField(z, { z = it }, "%Z", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(core, { core = it }, "Core Loss (kW)", Modifier.weight(1f))
            NumField(cu, { cu = it }, "Cu Loss FL (kW)", Modifier.weight(1f))
        }
        CalcButton("Calculate Tx Current, %Load, I_sc & η") {
            onResult(
                ElectricalCalculators.calculateTransformer(
                    mva.toDoubleOrNull() ?: 0.0, hv.toDoubleOrNull() ?: 0.0,
                    lv.toDoubleOrNull() ?: 0.0, z.toDoubleOrNull() ?: 0.0,
                    load.toDoubleOrNull() ?: 0.0, core.toDoubleOrNull() ?: 0.0,
                    cu.toDoubleOrNull() ?: 0.0
                )
            )
        }
    }
}

@Composable
private fun CtPtCalcForm(onResult: (CalculationOutput?) -> Unit) {
    var isCt by remember { mutableStateOf(true) }
    var pri by remember { mutableStateOf("1200") }
    var sec by remember { mutableStateOf("5") }
    var meas by remember { mutableStateOf("600") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = isCt, onClick = { isCt = true; pri = "1200"; sec = "5"; meas = "600" }, label = { Text("CT Ratio (A)") })
            FilterChip(selected = !isCt, onClick = { isCt = false; pri = "132000"; sec = "110"; meas = "128000" }, label = { Text("PT/CVT Ratio (V)") })
        }
        if (isCt) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("1200/5", "800/5", "600/5", "200/5").forEach { r ->
                    FilterChip(selected = "$pri/$sec" == r, onClick = {
                        val p = r.split("/")
                        pri = p[0]; sec = p[1]
                    }, label = { Text(r) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(pri, { pri = it }, if (isCt) "Primary Rated (A)" else "Primary Rated (V)", Modifier.weight(1f))
            NumField(sec, { sec = it }, if (isCt) "Secondary Rated (A)" else "Secondary Rated (V)", Modifier.weight(1f))
        }
        NumField(meas, { meas = it }, if (isCt) "Actual Primary Current (A)" else "Actual Primary Voltage (V L-L)")
        CalcButton(if (isCt) "Calculate CT Secondary Current" else "Calculate PT Secondary Voltage") {
            onResult(ElectricalCalculators.calculateCtPt(isCt, pri.toDoubleOrNull() ?: 0.0, sec.toDoubleOrNull() ?: 0.0, meas.toDoubleOrNull() ?: 0.0))
        }
    }
}

@Composable
private fun CapacitorCalcForm(onResult: (CalculationOutput?) -> Unit) {
    var mw by remember { mutableStateOf("10") }
    var pf1 by remember { mutableStateOf("0.75") }
    var pf2 by remember { mutableStateOf("0.95") }
    var kv by remember { mutableStateOf("11") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(mw, { mw = it }, "Active Power (MW)", Modifier.weight(1f))
            NumField(kv, { kv = it }, "Bus Voltage (kV)", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(pf1, { pf1 = it }, "Existing PF", Modifier.weight(1f))
            NumField(pf2, { pf2 = it }, "Target PF", Modifier.weight(1f))
        }
        CalcButton("Calculate Required MVAR") {
            onResult(ElectricalCalculators.calculateCapacitorBank(mw.toDoubleOrNull() ?: 0.0, pf1.toDoubleOrNull() ?: 0.0, pf2.toDoubleOrNull() ?: 0.0, kv.toDoubleOrNull() ?: 0.0))
        }
    }
}

@Composable
private fun BatteryCalcForm(onResult: (CalculationOutput?) -> Unit) {
    var cells by remember { mutableStateOf("55") }
    var vf by remember { mutableStateOf("2.25") }
    var ah by remember { mutableStateOf("200") }
    var load by remember { mutableStateOf("20") }
    var sg by remember { mutableStateOf("1.225") }
    var temp by remember { mutableStateOf("32") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(cells, { cells = it }, "Cell Count", Modifier.weight(1f))
            NumField(vf, { vf = it }, "V/Cell (Float)", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(ah, { ah = it }, "Capacity (Ah)", Modifier.weight(1f))
            NumField(load, { load = it }, "DC Load (A)", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(sg, { sg = it }, "Measured SG", Modifier.weight(1f))
            NumField(temp, { temp = it }, "Temp (°C)", Modifier.weight(1f))
        }
        CalcButton("Calculate DC Bank, Backup & SG@25°C") {
            onResult(
                ElectricalCalculators.calculateBatteryBank(
                    cells.toIntOrNull() ?: 0, vf.toDoubleOrNull() ?: 0.0,
                    ah.toDoubleOrNull() ?: 0.0, load.toDoubleOrNull() ?: 0.0,
                    0.85, sg.toDoubleOrNull() ?: 1.225, temp.toDoubleOrNull() ?: 25.0
                )
            )
        }
    }
}

@Composable
fun EarthingCalculatorView() {
    val accents = LocalGridAccents.current
    var measured by remember { mutableStateOf("0.42") }
    var target by remember { mutableStateOf(0.5) }
    val targets = listOf(0.1, 0.2, 0.3, 0.4, 0.5)
    var output by remember {
        mutableStateOf(ElectricalCalculators.calculateEarthingAssessment(0.42, 0.5))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accents.cardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Earthing Resistance Calculator", style = MaterialTheme.typography.titleLarge, color = accents.green)
                    Text(
                        "ارتھنگ ریزسٹنس کیلکولیٹر — منتخب کردہ تعلیمی ہدف کے مطابق موازنہ",
                        style = urduTextStyle(14f, accents.fontScale),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "NOTE: The 0.1 Ω – 0.5 Ω options below are user-selectable learning targets, NOT a universal limit for every substation. Always use your approved project grounding design.",
                        style = MaterialTheme.typography.bodySmall,
                        color = accents.orange
                    )
                    Text("Select Learning Target (Ω):", style = MaterialTheme.typography.titleSmall)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        targets.forEach { t ->
                            FilterChip(
                                selected = target == t,
                                onClick = {
                                    target = t
                                    output = ElectricalCalculators.calculateEarthingAssessment(measured.toDoubleOrNull() ?: 0.0, target)
                                },
                                modifier = Modifier.testTag("earth_target_$t"),
                                label = { Text("${t} Ω") }
                            )
                        }
                    }
                    NumField(measured, { measured = it }, "Measured Earth Resistance (Ohms Ω)", Modifier.testTag("earth_measured_input"))
                    CalcButton("Assess Earth Resistance") {
                        output = ElectricalCalculators.calculateEarthingAssessment(measured.toDoubleOrNull() ?: -1.0, target)
                    }
                }
            }
        }
        output?.let { item { CalculationResultCard(it) } }
    }
}

@Composable
private fun MaintenanceChecklistView(
    checklists: List<MaintenanceChecklistItem>,
    records: List<MaintenanceRecordEntity>,
    onSave: (MaintenanceRecordEntity) -> Unit,
    onDelete: (Long) -> Unit
) {
    val accents = LocalGridAccents.current
    var freq by remember { mutableStateOf("Daily") }
    var inspector by remember { mutableStateOf("Operator") }
    var showLogHistory by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Daily", "Monthly", "Quarterly", "Annual").forEach { f ->
                    FilterChip(selected = !showLogHistory && freq == f, onClick = { freq = f; showLogHistory = false }, label = { Text(f) })
                }
                FilterChip(selected = showLogHistory, onClick = { showLogHistory = true }, label = { Text("Saved Logs (${records.size})") })
            }
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = inspector,
                onValueChange = { inspector = it },
                label = { Text("Inspector / Operator Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showLogHistory) {
            if (records.isEmpty()) {
                item {
                    Text("No saved inspection records yet. Tap PASS or ACTION on any checklist item to log.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                items(records, key = { it.id }) { rec ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${rec.systemName} • ${rec.frequency} • ${rec.status}", style = MaterialTheme.typography.titleSmall,
                                    color = if (rec.status == "OK") accents.green else accents.orange)
                                Text(rec.note, style = MaterialTheme.typography.bodySmall)
                                Text("Inspector: ${rec.inspectorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDelete(rec.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete log", tint = accents.red)
                            }
                        }
                    }
                }
            }
        } else {
            items(checklists.filter { it.frequency == freq }, key = { it.id }) { item ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, if (item.isCritical) accents.orange.copy(alpha = 0.5f) else accents.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${item.system.uppercase()} • ${if (item.isCritical) "CRITICAL CHECK" else item.frequency.uppercase()}",
                            style = MaterialTheme.typography.labelSmall, color = if (item.isCritical) accents.orange else accents.electric)
                        Text(item.taskEn, style = MaterialTheme.typography.titleSmall)
                        Text(item.taskUr, style = urduTextStyle(13.5f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.inspectionNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onSave(MaintenanceRecordEntity(itemId = item.id, systemName = item.system, frequency = item.frequency, status = "OK", note = item.taskEn, inspectorName = inspector.ifBlank { "Operator" }))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accents.green, contentColor = Color.Black),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Log OK") }
                            Button(
                                onClick = {
                                    onSave(MaintenanceRecordEntity(itemId = item.id, systemName = item.system, frequency = item.frequency, status = "ACTION", note = "Review: ${item.taskEn}", inspectorName = inspector.ifBlank { "Operator" }))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accents.orange, contentColor = Color.Black),
                                modifier = Modifier.height(48.dp)
                            ) { Text("Flag Action") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulasLibraryView(
    formulas: List<FormulaRef>,
    bookmarkedIds: Set<String>,
    onToggle: (FormulaRef, Boolean) -> Unit
) {
    val accents = LocalGridAccents.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(formulas, key = { it.id }) { f ->
            val saved = f.id in bookmarkedIds
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, accents.cardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(f.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = accents.orange)
                            Text(f.titleEn, style = MaterialTheme.typography.titleMedium)
                            Text(f.titleUr, style = urduTextStyle(14f, accents.fontScale), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onToggle(f, saved) }) {
                            Icon(
                                if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark formula",
                                tint = if (saved) accents.orange else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(color = accents.electric.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                        Text(f.expression, style = MaterialTheme.typography.labelMedium, color = accents.electric, modifier = Modifier.padding(10.dp))
                    }
                    Text("${f.unitsNote}  •  Ex: ${f.example}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun CalculationResultCard(output: CalculationOutput) {
    val accents = LocalGridAccents.current
    val accent = when {
        output.isPass == true -> accents.green
        output.isPass == false || output.isWarning -> accents.orange
        else -> accents.electric
    }
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, accent, RoundedCornerShape(18.dp))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (output.isWarning || output.isPass == false) Icons.Default.Warning else Icons.Default.CheckCircle,
                    contentDescription = null, tint = accent, modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(output.verdictBadge ?: output.title, style = MaterialTheme.typography.labelLarge, color = accent)
            }
            Text(output.primaryValue, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(output.secondaryLine, style = MaterialTheme.typography.labelMedium, color = accent)
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Formula: ${output.formulaUsed}", style = MaterialTheme.typography.labelSmall, color = accents.electric, modifier = Modifier.padding(10.dp))
            }
            output.steps.forEachIndexed { idx, step ->
                Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
            }
            Text(output.urduNote, style = urduTextStyle(14f, accents.fontScale), color = MaterialTheme.colorScheme.onSurface)
            Text(output.assumptionsNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NumField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun CalcButton(text: String, onClick: () -> Unit) {
    val accents = LocalGridAccents.current
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = accents.electric, contentColor = Color(0xFF06101F)),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("calc_execute_btn")
    ) {
        Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}
