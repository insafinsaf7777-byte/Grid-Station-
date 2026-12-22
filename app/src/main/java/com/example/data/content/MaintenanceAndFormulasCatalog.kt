package com.example.data.content

import com.example.data.model.FormulaRef
import com.example.data.model.MaintenanceChecklistItem

object MaintenanceAndFormulasCatalog {

    val formulaLibrary: List<FormulaRef> = listOf(
        FormulaRef("f_3p_p", "Power", "Three-Phase Active Power", "تھری فیز ایکٹیو پاور", "P(kW) = √3 × V_LL × I_L × cos φ / 1000", "V_LL in V, I_L in A", "400V, 100A, PF 0.85 → 58.89 kW"),
        FormulaRef("f_3p_s", "Power", "Three-Phase Apparent Power", "تھری فیز اپیرنٹ پاور", "S(kVA) = √3 × V_LL × I_L / 1000", "V_LL in V, I_L in A", "132kV, 150A → 34.29 MVA"),
        FormulaRef("f_3p_q", "Power", "Reactive Power Relation", "ری ایکٹیو پاور فارمولا", "Q(kVAR) = √(S² − P²)", "S in kVA, P in kW", "S=100, P=80 → Q=60 kVAR"),
        FormulaRef("f_pf", "Power", "Power Factor", "پاور فیکٹر", "cos φ = P / S = kW / kVA", "Dimensionless 0..1", "40 MW / 45 MVA = 0.889"),
        FormulaRef("f_1p_p", "Power", "Single-Phase Active Power", "سنگل فیز ایکٹیو پاور", "P(kW) = V × I × cos φ / 1000", "V in V, I in A", "230V, 20A, PF 0.9 → 4.14 kW"),
        FormulaRef("f_kwh", "Energy", "Energy Consumption", "بجلی کا استعمال (kWh)", "E(kWh) = P(kW) × t(hours)", "Cost = E × Tariff", "50 kW × 8 h = 400 kWh"),
        FormulaRef("f_tx_i", "Transformer", "Transformer Full-Load Current", "ٹرانسفارمر فل لوڈ کرنٹ", "I_FL = (MVA × 1000) / (√3 × kV)", "3-Phase Line Current", "26 MVA @ 132kV → 113.7 A"),
        FormulaRef("f_tx_eff", "Transformer", "Transformer Efficiency", "ٹرانسفارمر کی کارکردگی", "η% = P_out / (P_out + P_core + P_cu) × 100", "P_cu scales with load²", "Typical power Tx > 99%"),
        FormulaRef("f_tx_z", "Transformer", "Approx Fault Current (%Z)", "تخمینہ شارٹ سرکٹ کرنٹ", "I_sc = I_FL / (%Z / 100)", "Infinite bus approx.", "I_FL=1000A, Z=10% → 10 kA"),
        FormulaRef("f_ct", "CT / PT", "CT Secondary Current", "سی ٹی سیکنڈری کرنٹ", "I_sec = I_pri × (I_ct_sec / I_ct_pri)", "NEVER open energized CT!", "800/5 CT @ 400A → 2.5 A"),
        FormulaRef("f_pt", "CT / PT", "PT Secondary Voltage", "پی ٹی سیکنڈری وولٹیج", "V_sec = V_pri / (V_pt_pri / V_pt_sec)", "Typical V_sec = 110V L-L", "132kV/110V @ 128kV → 106.7V"),
        FormulaRef("f_cap", "Capacitor", "PF Correction MVAR", "پاور فیکٹر بہتری MVAR", "Qc = P × (tan φ₁ − tan φ₂)", "φ = acos(PF)", "10MW, 0.75→0.95 = 5.53 MVAR"),
        FormulaRef("f_bat_v", "Battery", "DC Bank Voltage & Backup", "بیٹری وولٹیج و بیک اپ ٹائم", "V_DC = N × V_cell  |  T = (Ah × η) / I_load", "Lead-acid ~2V nom", "55×2.25V = 123.75V float"),
        FormulaRef("f_sg", "Battery", "SG Temp Correction (Lead-Acid)", "ایس جی ٹمپریچر درستگی", "SG_corr ≈ SG_meas + 0.0007 × (T°C − 25°C)", "Verify OEM ref temp", "1.220 @ 35°C → 1.227 @ 25°C"),
        FormulaRef("f_pi", "Testing", "Polarization Index (PI)", "پولرائزیشن انڈیکس", "PI = IR_10min / IR_1min", "IEEE 43 trending", "4000 MΩ / 1600 MΩ = 2.5"),
        FormulaRef("f_idmt", "Protection", "IEC Standard Inverse Relay", "آئی ڈی ایم ٹی ریلے ٹائم", "t = TMS × 0.14 / (PSM^0.02 − 1)", "PSM = I_fault / I_pickup", "TMS=0.2, PSM=5 → 0.86 s")
    )

    val maintenanceChecklists: List<MaintenanceChecklistItem> = listOf(
        // DAILY
        MaintenanceChecklistItem("m_d01", "Transformer", "Daily", "Check OTI, WTI & Oil Level (MOG/OLTC/Bushings)", "او ٹی آئی، ڈبلیو ٹی آئی اور تیل کی سطح چیک کریں", "Log peak & current temperatures; verify oil sight glasses.", true),
        MaintenanceChecklistItem("m_d02", "Transformer", "Daily", "Inspect Silica Gel Breather color & oil-seal cup", "سلیکا جیل کا رنگ اور آئل کپ چیک کریں", "Ensure breather crystals are dry and cup has oil.", false),
        MaintenanceChecklistItem("m_d03", "Circuit Breaker", "Daily", "Record SF6 gas pressure / density & operation counter", "SF6 گیس پریشر اور آپریشن کاؤنٹر نوٹ کریں", "Check green zone vs OEM temperature chart.", true),
        MaintenanceChecklistItem("m_d04", "Battery Bank", "Daily", "Log DC Busbar float voltage, charging amps & Earth Fault status", "ڈی سی فلوٹ وولٹیج، کرنٹ اور ارتھ فالٹ چیک کریں", "Verify normal float value & zero DC earth fault alarm.", true),
        MaintenanceChecklistItem("m_d05", "Battery Charger", "Daily", "Check Charger Float/Boost indicator, ventilation fans & room temp", "چارجر موڈ، فین اور بیٹری روم کا درجہ حرارت چیک کریں", "Keep exhaust ventilation running continuously.", false),
        MaintenanceChecklistItem("m_d06", "Control Room", "Daily", "Inspect Annunciator window, relay healthy LEDs & TCS lamps", "الارم پینل، ریلے ہیلتھ لائٹ اور ٹی سی ایس چیک کریں", "Zero unacknowledged alarms; record hourly logsheet.", true),
        MaintenanceChecklistItem("m_d07", "Lightning Arrester", "Daily", "Read LA surge counters & total leakage current meter", "لائٹننگ اریسٹر سرج کاؤنٹر اور لیکیج کرنٹ نوٹ کریں", "Compare with previous day after thunderstorms.", false),
        // MONTHLY
        MaintenanceChecklistItem("m_m01", "Transformer", "Monthly", "Test cooling fan/pump auto-start & clean radiator fins", "کولنگ فین/پمپ آٹو اسٹارٹ اور ریڈی ایٹر صفائی", "Verify smooth bearings and correct airflow direction.", false),
        MaintenanceChecklistItem("m_m02", "Battery Bank", "Monthly", "Measure pilot cell Specific Gravity, voltage & electrolyte level", "پائلٹ سیلز کی اسپیسیفک گریویٹی، وولٹیج اور لیول چیک کریں", "Top up ONLY distilled water if low; wear PPE.", true),
        MaintenanceChecklistItem("m_m03", "Isolator", "Monthly", "Visual jaw alignment check & IR thermography on clamps", "آئسولیٹر جاز اور تھرموگرافی چیک", "Flag any hot spot >10–15°C above adjacent phase.", false),
        MaintenanceChecklistItem("m_m04", "CT/PT", "Monthly", "Check CT/PT oil sight glasses, marshalling box silica & heaters", "سی ٹی/پی ٹی آئل گلاس اور مارشلنگ باکس ہیٹر", "Keep terminal blocks dry and insect-sealed.", false),
        MaintenanceChecklistItem("m_m05", "Capacitor Bank", "Monthly", "Inspect cans for bulging, leaks, fuse flags & unbalance amps", "کیپیسٹر یونٹ پھولنا، لیک، فیوز اور ان بیلنس کرنٹ", "Wait full discharge time before close inspection.", true),
        MaintenanceChecklistItem("m_m06", "Earthing System", "Monthly", "Check exposed earth strips, joints & gravel cleanliness", "ظاہری ارتھ پٹیاں، جوڑ اور بجری کی حالت", "Verify no stolen/corroded copper strips or weeds.", false),
        // QUARTERLY
        MaintenanceChecklistItem("m_q01", "Battery Bank", "Quarterly", "Full individual cell SG + voltage survey across entire bank", "مکمل بیٹری بینک کے ہر سیل کی SG اور وولٹیج ریڈنگ", "Log into Battery SG Tracker; flag weak cells >0.030 spread.", true),
        MaintenanceChecklistItem("m_q02", "Protection Relays", "Quarterly", "Review DR event logs, time sync & backup relay battery", "ریلے ڈسٹربنس ریکارڈر اور ٹائم سنک چیک", "Confirm healthy DC supply and no warning codes.", false),
        MaintenanceChecklistItem("m_q03", "Control Room", "Quarterly", "Inspect CO2/DCP fire extinguishers, PPE gloves & rescue hook", "فائر ایکسٹنگوئشر اور حفاظتی پی پی ای کا معائنہ", "Check pressure gauge & calibration expiry dates.", true),
        MaintenanceChecklistItem("m_q04", "Transformer", "Quarterly", "Bleed Buchholz test cock & verify OLTC breather / counter", "بیکولز ایئر چیک اور او ایل ٹی سی بریتھر/کاؤنٹر", "Verify OLTC motor heater and limit switches.", false),
        // ANNUAL
        MaintenanceChecklistItem("m_a01", "Transformer", "Annual", "Full Oil DGA, BDV, Moisture (ppm), Acidity & IR/PI diagnostic", "آئل ڈی جی اے، بی ڈی وی، نمی، تیزابیت اور آئی آر/پی آئی", "Trend against previous years & IEC 60422 limits.", true),
        MaintenanceChecklistItem("m_a02", "Circuit Breaker", "Annual", "CRM contact resistance, Open/Close timing & SF6 moisture/purity", "بریکر سی آر ایم، ٹائمنگ اور SF6 نمی/پیورٹی ٹیسٹ", "Schedule outage with PTW & certified gas handling.", true),
        MaintenanceChecklistItem("m_a03", "CT/PT", "Annual", "Tan Delta, Capacitance, IR & secondary earthing verification", "سی ٹی/پی ٹی ٹین ڈیلٹا، کیپیسٹنس اور ارتھنگ ٹیسٹ", "Confirm CT secondary grounded at ONE point only.", true),
        MaintenanceChecklistItem("m_a04", "Protection Relays", "Annual", "Secondary injection calibration & full functional trip test", "ریلے سیکنڈری انجیکشن اور مکمل ٹرپ میٹرکس ٹیسٹ", "Prove 87/21/50/51/50BF/86 trip CB coils cleanly.", true),
        MaintenanceChecklistItem("m_a05", "Earthing System", "Annual", "Fall-of-potential Earth Resistance test on all pits & grid", "تمام ارتھ پٹس اور گرڈ کی ریزسٹنس ٹیسٹنگ", "Compare against approved project grounding design.", true),
        MaintenanceChecklistItem("m_a06", "Capacitor Bank", "Annual", "Capacitance measurement per can, discharge resistor & relay test", "کیپیسٹنس پیمائش، ڈسچارج ریزسٹر اور ان بیلنس ریلے ٹیسٹ", "Confirm safe discharge time after isolation.", false),
        MaintenanceChecklistItem("m_a07", "Lightning Arrester", "Annual", "Resistive leakage current / power-loss diagnostic & cleaning", "اریسٹر لیکیج کرنٹ ڈائیگنوسٹک اور صفائی", "Replace any ZnO stack exceeding OEM leakage threshold.", false)
    )
}
