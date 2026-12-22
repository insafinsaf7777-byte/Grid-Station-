package com.example.data.content

import com.example.data.model.AcademyCategory
import com.example.data.model.DiagramType
import com.example.data.model.Lesson
import com.example.data.model.QuickQuestion
import com.example.data.model.SpecificGravityRow

object SystemsAndSpecialtyCatalog {

    val specificGravityReferenceTable: List<SpecificGravityRow> = listOf(
        SpecificGravityRow(
            sg = "1.260",
            stateEn = "Typical High / Full Charge",
            stateUr = "مکمل چارج (مثالی حوالہ)",
            approxSoc = "~100%",
            cellVoltageNote = "~2.12–2.15V rest / 2.23–2.27V float (OEM)",
            actionEn = "Normal healthy illustrative level (typical tropical/station flooded cells may specify 1.210–1.260 per manufacturer).",
            actionUr = "اچھی حالت کی مثالی مثال؛ ہمیشہ بیٹری بنانے والی کمپنی کی مقررہ حد چیک کریں۔",
            tone = "good"
        ),
        SpecificGravityRow(
            sg = "1.245",
            stateEn = "Near Full / High Charge",
            stateUr = "تقریباً مکمل چارج",
            approxSoc = "~85–90%",
            cellVoltageNote = "~2.08–2.11V open circuit",
            actionEn = "Monitor float voltage balance across adjacent cells and record ambient/electrolyte temperature.",
            actionUr = "ملحقہ سیلز کے وولٹیج اور درجہ حرارت کا موازنہ کریں۔",
            tone = "good"
        ),
        SpecificGravityRow(
            sg = "1.225",
            stateEn = "Good / Partially Charged",
            stateUr = "معتدل چارج / ٹھیک (بعض ڈیزائن میں فل)",
            approxSoc = "~70–75% (or ~100% in low-SG stationary types)",
            cellVoltageNote = "~2.05–2.08V open circuit",
            actionEn = "Verify whether this battery model uses 1.215–1.225 as its nominal full-charge SG before boosting!",
            actionUr = "کچھ اسٹیشن بیٹریوں میں 1.215 تا 1.225 ہی فل چارج ہوتا ہے، لہٰذا مینوفیکچرر مینوئل ضرور دیکھیں۔",
            tone = "good"
        ),
        SpecificGravityRow(
            sg = "1.200",
            stateEn = "Partially Discharged",
            stateUr = "جزوی ڈسچارج",
            approxSoc = "~50–60%",
            cellVoltageNote = "~2.02–2.04V open circuit",
            actionEn = "Inspect charger AC supply, float setpoint, and recent DC load/outage duration. Consider controlled boost/equalizing if approved.",
            actionUr = "چارجر کی سپلائی اور لوڈ چیک کریں؛ کمپنی کے اصول کے مطابق بوسٹ یا ایکولائزنگ چارجنگ پر غور کریں۔",
            tone = "warn"
        ),
        SpecificGravityRow(
            sg = "1.150",
            stateEn = "Low Charge — Attention",
            stateUr = "کم اسپیسیفک گریویٹی — توجہ درکار",
            approxSoc = "~25–35%",
            cellVoltageNote = "~1.96–2.00V open circuit",
            actionEn = "Check for weak cell sulfation, charger failure, or high DC drain. Recharge promptly to avoid permanent plate sulfation.",
            actionUr = "کمزور سیل، چارجر فالٹ یا زیادہ ڈی سی لوڈ چیک کریں۔ پلیٹوں کی خرابی سے بچنے کے لیے فوری چارجنگ کریں۔",
            tone = "low"
        ),
        SpecificGravityRow(
            sg = "1.100",
            stateEn = "Critically Discharged / Weak Cell",
            stateUr = "انتہائی کم / کمزور سیل",
            approxSoc = "~0–10%",
            cellVoltageNote = "~1.85–1.92V open circuit",
            actionEn = "Critical backup risk! Isolate suspect cell per approved procedure, check internal short/sediment, and alert substation engineer.",
            actionUr = "شدید خطرہ! بیک اپ کم ہے، متعلقہ سیل کی جانچ کر کے سب اسٹیشن انجینئر کو مطلع کریں۔",
            tone = "low"
        )
    )

    val specialtyLessons: List<Lesson> = listOf(
        // CAPACITOR BANK
        Lesson(
            id = "cap_01", code = "L4-CAP", level = 4, category = AcademyCategory.CAPACITOR_BANK,
            titleEn = "Capacitor Bank & Power Factor Improvement",
            titleUr = "کیپیسٹر بینک اور پاور فیکٹر کی بہتری",
            subtitleEn = "Reactive Power Compensation, Series/Parallel Arrangement & Discharge Resistors",
            definitionEn = "A Capacitor Bank is an assembly of high-voltage capacitor cans wired in series-parallel groups installed on 11kV/33kV/132kV busbars to supply leading reactive power (MVAR) locally and improve power factor.",
            definitionUr = "کیپیسٹر بینک ہائی وولٹیج کیپیسٹر یونٹس کا مجموعہ ہوتا ہے جو 11kV یا 33kV بس بار پر ری ایکٹیو پاور (MVAR) فراہم کر کے پاور فیکٹر بہتر بناتا ہے۔",
            workingPrincipleEn = "Inductive loads (motors, transformers) draw lagging reactive current. Capacitors generate leading reactive current canceling out inductive VARs, lowering total line current, cutting I²R losses, and lifting bus voltage.",
            workingPrincipleUr = "موٹریں اور ٹرانسفارمر لیگنگ ری ایکٹیو کرنٹ لیتے ہیں جبکہ کیپیسٹر لیڈنگ کرنٹ پیدا کر کے اس کا اثر زائل کر دیتے ہیں۔ اس سے کرنٹ کم، لاسز کم اور وولٹیج بہتر ہوتا ہے۔",
            realLifeAppEn = "Typical 132/11kV stations install 2.4, 3.6, or 4.8 MVAR switched capacitor banks on 11kV busbars with dedicated VCB, isolator, detuning reactor, discharge resistors, and neutral unbalance relay (60/59N).",
            realLifeAppUr = "132/11kV گرڈ اسٹیشن میں عموماً 2.4 یا 3.6 ایم وی اے آر کے کیپیسٹر بینک 11kV بس بار پر لگائے جاتے ہیں۔",
            formula = "Q_c = P × (tan φ₁ − tan φ₂)  |  Q_c(MVAR) = V² × ω × C",
            exampleEn = "To raise a 10 MW load from PF 0.75 (tanφ=0.882) to 0.95 (tanφ=0.329): Qc = 10 × (0.882 − 0.329) = 5.53 MVAR.",
            exampleUr = "10 MW لوڈ کا پاور فیکٹر 0.75 سے 0.95 کرنے کے لیے تقریباً 5.53 MVAR کیپیسٹر بینک درکار ہے۔",
            practicalNotesEn = "Check internal/external fuses, neutral unbalance current, switching surges, and ambient overheating. Do NOT switch back ON before residual charge dissipates via discharge resistors (typically wait ≥5–10 minutes per IEEE/OEM!).",
            practicalNotesUr = "کیپیسٹر بینک بند کرنے کے بعد فوراً دوبارہ آن نہ کریں؛ ڈسچارج ریزسٹر کے ذریعے چارج ختم ہونے کا انتظار کریں۔",
            safetyNoteEn = "Capacitors store lethal DC charge even when isolated from the busbar! Wait full discharge time, verify zero volts, and manually discharge/earth every phase before touching.",
            safetyNoteUr = "کیپیسٹر بینک بند ہونے کے بعد بھی خطرناک چارج محفوظ رکھتا ہے! مقررہ وقت انتظار کر کے ڈسچارج راڈ سے ارتھ کریں۔",
            keySpecs = listOf("Common Sizes" to "2.4 / 3.6 / 4.8 MVAR", "Protection" to "50/51, 59, 60 Unbalance", "Wait Before Reclose" to "≥5 min (OEM)"),
            diagramType = DiagramType.CAPACITOR_BANK,
            quickQuiz = QuickQuestion(
                "Why are discharge resistors connected inside/across capacitor bank units?",
                "کیپیسٹر بینک میں ڈسچارج ریزسٹر کیوں لگائے جاتے ہیں؟",
                listOf("To increase MVAR", "To drain stored charge safely after switching OFF", "To raise frequency", "To block DC relay"),
                1,
                "Discharge resistors bleed residual trapped DC voltage to safe limits after the capacitor bank is switched OFF (typically ≤50V within 5 min per IEC 60871).",
                "یہ بینک بند ہونے کے بعد کیپیسٹر میں پھنسے ہوئے خطرناک چارج کو محفوظ طریقے سے ختم کرتے ہیں۔"
            )
        ),
        // BATTERY BANK & CHARGER
        Lesson(
            id = "dc_01", code = "L6-BAT", level = 6, category = AcademyCategory.BATTERY_CHARGER,
            titleEn = "110V & 220V DC Battery Bank & Charger",
            titleUr = "110V اور 220V ڈی سی بیٹری بینک اور چارجر",
            subtitleEn = "Station Lifeline, Lead-Acid Cells, Float/Boost/Equalizing & Ventilation",
            definitionEn = "The substation DC Battery Bank supplies uninterrupted power for protection relays, circuit breaker trip/close coils, SCADA, annunciators, and emergency lighting even during total AC blackout.",
            definitionUr = "بیٹری بینک پورے گرڈ اسٹیشن کا محافظ دل ہے جو مکمل اے سی بلیک آؤٹ میں بھی پروٹیکشن ریلے، ٹرپ کوائل، اسکاڈا اور ایمرجنسی لائٹس کو مسلسل ڈی سی سپلائی دیتا ہے۔",
            workingPrincipleEn = "Series-connected 2V lead-acid cells build station voltage (~55 cells for 110V DC, ~108–110 cells for 220V DC nominal; exact cell count depends on battery chemistry & design!). Charger operates in Float Mode (constant trickle maintaining charge + DC load), Boost Mode (faster recharge after discharge), or Equalizing Mode (balances weak cells).",
            workingPrincipleUr = "سیریز میں جڑے 2 وولٹ لیڈ ایسڈ سیلز سے 110V (تقریباً 55 سیل) یا 220V (تقریباً 110 سیل) بنتے ہیں۔ چارجر فلوٹ، بوسٹ اور ایکولائزنگ موڈز میں کام کرتا ہے۔",
            realLifeAppEn = "132kV stations normally use 110V DC (e.g., 150–300 Ah); 220kV/500kV stations use dual 220V DC or 110V DC systems.",
            realLifeAppUr = "132kV اسٹیشن میں عموماً 110V ڈی سی اور 220kV/500kV میں اکثر 220V ڈی سی سسٹم لگایا جاتا ہے۔",
            formula = "V_total = N_cells × V_cell  |  T_backup (h) ≈ (Ah × η_d) / I_load  |  I_charge ≈ 0.10 × Ah (C10 rate)",
            exampleEn = "For 55 cells at 2.25V/cell float = 123.75V DC bus. At 200 Ah capacity, typical C10 charging current ≈ 20 A.",
            exampleUr = "55 سیلز کا فلوٹ وولٹیج 2.25V فی سیل کے حساب سے 123.75V ہوگا اور 200Ah کا C10 چارجنگ کرنٹ 20A ہے۔",
            practicalNotesEn = "Use the interactive Battery SG Table & Calculator in this app to log electrolyte levels, hydrometer readings, and temperature-corrected SG! Always check manufacturer limits.",
            practicalNotesUr = "اس ایپ کا بیٹری ایس جی ٹیبل اور کیلکولیٹر استعمال کریں۔ تیزاب میں پانی شامل کرنے کے لیے صرف ڈسٹلڈ/ڈی منرلائزڈ پانی استعمال کریں۔",
            safetyNoteEn = "Lead-acid batteries emit explosive Hydrogen (H₂) gas during boost charging! Maintain exhaust fans ON, NO smoking/sparks, wear goggles, rubber gloves, and acid-resistant apron. Keep eyewash station ready.",
            safetyNoteUr = "بیٹری چارجنگ کے دوران دھماکہ خیز ہائیڈروجن گیس نکلتی ہے! ایگزاسٹ فین چالو رکھیں، آگ/چنگاری سے دور رکھیں اور حفاظتی چشمہ و دستانے پہنیں۔",
            keySpecs = listOf("110V Bank" to "~55 × 2V cells", "220V Bank" to "~108–110 × 2V cells", "SG Rule" to "OEM limits govern!"),
            diagramType = DiagramType.BATTERY_CHARGER
        ),
        // RECTIFIER & DC CHARGER
        Lesson(
            id = "dc_02", code = "L6-RECT", level = 6, category = AcademyCategory.RECTIFIER_DC,
            titleEn = "Rectifier & Thyristor DC Charger",
            titleUr = "ریکٹیفائر اور تھائیرسٹر ڈی سی چارجر",
            subtitleEn = "Single/Three-Phase Diode Bridge, SCR Control, Float/Boost & Trip Circuits",
            definitionEn = "A Rectifier converts incoming 400V 3-phase (or 230V 1-phase) AC auxiliary power into regulated smooth DC power to charge the station battery bank and continuously feed DC distribution panels.",
            definitionUr = "ریکٹیفائر اے سی سپلائی کو منظم ڈی سی سپلائی میں تبدیل کر کے بیٹری بینک کو چارج کرتا ہے اور مسلسل ڈی سی لوڈ چلاتا ہے۔",
            workingPrincipleEn = "Single-phase bridges use 4 diodes/SCRs; industrial 3-phase 6-pulse bridges use 6 thyristors (SCRs) whose firing angle (α) regulates DC output precisely. LC filter chokes and smoothing capacitors reduce AC ripple (<1–2% typical) before reaching protection relays and trip/close coils.",
            workingPrincipleUr = "تھری فیز ریکٹیفائر میں 6 ڈائیوڈ یا تھائیرسٹر لگتے ہیں جن کے فائرنگ اینگل سے ڈی سی وولٹیج کو کنٹرول کیا جاتا ہے۔ ایل سی فلٹر ریپل کو ختم کرتا ہے۔",
            realLifeAppEn = "DC Distribution Board splits into independent MCB branches: Trip Coil 1, Trip Coil 2, Closing Coil, Relay Supply, SCADA, and Emergency Lighting.",
            realLifeAppUr = "ڈی سی ڈسٹری بیوشن پینل الگ الگ ایم سی بیز کے ذریعے ٹرپ کوائل، کلوزنگ کوائل، ریلے اور اسکاڈا کو سپلائی دیتا ہے۔",
            formula = "3-Ph Rectifier V_dc ≈ 1.35 × V_LL × cos(α)  |  1-Ph Bridge V_dc ≈ 0.90 × V_rms × cos(α)",
            exampleEn = "For 3-phase 400V AC at α=0°: ideal uncontrolled Vdc ≈ 1.35 × 400 = 540V (stepped down first via charger input transformer).",
            exampleUr = "چارجر کے اندر پہلے اسٹیپ ڈاؤن ٹرانسفارمر وولٹیج کم کرتا ہے پھر ریکٹیفائر اسے 110V یا 220V ڈی سی میں بدلتا ہے۔",
            practicalNotesEn = "Monitor DC Earth Fault alarm continuously! A single DC earth fault won't trip immediately, but a second fault can cause unwanted CB tripping or bypassed trip coils.",
            practicalNotesUr = "ڈی سی ارتھ فالٹ الارم کو فوری سنجیدہ لیں کیونکہ دوسرا فالٹ آنے سے بریکر غلط ٹرپ یا بند ہونے سے انکار کر سکتا ہے۔",
            safetyNoteEn = "Verify DC polarity (+ and -) strictly before connecting charger to battery bank.",
            safetyNoteUr = "چارجر کو بیٹری بینک سے جوڑنے سے پہلے پازیٹیو اور نیگیٹیو پولیرٹی ضرور چیک کریں۔",
            keySpecs = listOf("3-Ph Bridge" to "6-pulse SCR/Diode", "Modes" to "Float / Boost / Manual", "Monitoring" to "DC Earth Fault / Ripple"),
            diagramType = DiagramType.RECTIFIER_BRIDGE
        ),
        // EARTHING & LIGHTNING ARRESTER
        Lesson(
            id = "gnd_01", code = "L5-GND", level = 5, category = AcademyCategory.EARTHING_LA,
            titleEn = "Lightning Arrester, Earth Grid & Step/Touch Potential",
            titleUr = "لائٹننگ اریسٹر، ارتھ گرڈ، اسٹیپ اور ٹچ پوٹینشل",
            subtitleEn = "IEEE 80 Substation Grounding, Soil Resistivity & Earth Resistance",
            definitionEn = "Substation earthing connects all equipment structures, neutrals, shields, and lightning arresters via a buried low-impedance mesh (earth mat/grid) and vertical earth electrodes to safely dissipate fault and surge currents.",
            definitionUr = "ارتھنگ گرڈ زمین کے نیچے بچھایا گیا تانبے یا جی آئی پٹیوں کا جال ہوتا ہے جو فالٹ کرنٹ اور آسمانی بجلی کے کرنٹ کو محفوظ طریقے سے زمین میں اتارتا ہے۔",
            workingPrincipleEn = "Earth fault current entering soil raises ground potential locally (GPR). Tight mesh spacing plus crushed surface gravel limits Step Potential (voltage between a worker's two feet 1m apart) and Touch Potential (voltage between hand touching steel frame and feet) below hazardous body limits.",
            workingPrincipleUr = "ارتھ فالٹ پر زمین کا وولٹیج بڑھ جاتا ہے۔ ارتھ میٹ اور اوپر بچھائی گئی بجری انسان کے دونوں قدموں (اسٹیپ پوٹینشل) اور ہاتھ و پاؤں (ٹچ پوٹینشل) کے درمیانی خطرناک فرق کو کم رکھتی ہے۔",
            realLifeAppEn = "Lower target earth resistance (e.g., 0.1–0.5 Ω illustrative learning targets, or project-specific IEEE 80 target) improves relay sensitivity and reduces GPR.",
            realLifeAppUr = "کم ارتھ ریزسٹنس سے ریلے کی کارکردگی بہتر ہوتی ہے اور جانی تحفظ یقینی بنتا ہے۔",
            formula = "ρ = 2π × a × R  (Wenner 4-Pin Soil Resistivity)  |  V_step = I_fault × R_step",
            practicalNotesEn = "Use the dedicated Earthing Resistance Calculator in the Tools tab (configurable 0.1 Ω to 0.5 Ω learning target, NOT a universal limit—always apply project spec!).",
            practicalNotesUr = "ٹولز ٹیب میں موجود ارتھنگ ریزسٹنس کیلکولیٹر میں 0.1 سے 0.5 اوہم ٹارگٹ منتخب کر کے ٹیسٹ رزلٹ چیک کریں۔",
            safetyNoteEn = "Never disconnect active earth strips while equipment is energized. Re-wet earth pits or treat soil only with approved methods.",
            safetyNoteUr = "چلتے ہوئے آلات کی ارتھنگ پٹی ہرگز نہ اتاریں اور خشک موسم میں ارتھ پٹ کی مزاحمت چیک کریں۔",
            keySpecs = listOf("Earth Mat" to "Buried Cu / GI Mesh", "Electrodes" to "Driven rods / chemical pits", "Surface" to "100–150mm gravel"),
            diagramType = DiagramType.EARTHING_GRID
        ),
        // SF6 CIRCUIT BREAKER COMPLETE COURSE
        Lesson(
            id = "sf6_01", code = "L4-SF6", level = 4, category = AcademyCategory.SF6_BREAKER,
            titleEn = "SF6 Circuit Breaker Complete Engineering",
            titleUr = "ایس ایف 6 سرکٹ بریکر مکمل کورس",
            subtitleEn = "Arc Extinction, Density Monitor, Coils, Spring Motor & Pole Discrepancy",
            definitionEn = "SF6 (Sulfur Hexafluoride) circuit breakers dominate 66kV–550kV substations due to SF6's dielectric strength (~2.5–3× air at atmospheric pressure) and rapid thermal arc recovery.",
            definitionUr = "ایس ایف 6 گیس کی انسولیشن طاقت ہوا سے تقریباً 2.5 سے 3 گنا زیادہ ہوتی ہے، اسی لیے 66kV تا 550kV گرڈ اسٹیشنوں میں SF6 بریکر سب سے زیادہ استعمال ہوتے ہیں۔",
            workingPrincipleEn = "A temperature-compensated Density Monitor tracks true SF6 gas mass (not just raw pressure which rises/falls with weather!). Stage-1 Low Gas triggers ALARM; Stage-2 Critical Low triggers LOCKOUT blocking trip/close so breaker won't fail mid-arc. Pole Discrepancy relay (typically 60/PD) trips all 3 phases if one pole fails to match within ~2–3 s.",
            workingPrincipleUr = "ڈینسٹی مانیٹر درجہ حرارت کے اثر کے بغیر گیس کی اصل مقدار چیک کرتا ہے۔ اسٹیج-1 پر الارم اور اسٹیج-2 پر لاک آؤٹ ہو جاتا ہے تاکہ کم گیس میں بریکر نہ پھٹے۔",
            realLifeAppEn = "Powered by a motor-wound spring operating mechanism with dual trip coils (TC1 + TC2) for redundant protection reliability.",
            realLifeAppUr = "اس میں اسپرنگ چارجنگ موٹر اور دو الگ ٹرپ کوائلز (TC1 اور TC2) لگائے جاتے ہیں۔",
            formula = "Pole Discrepancy Timer ≈ 2.0–3.0 s  |  Gas Purity Target ≥ 97% (in-service IEC)",
            practicalNotesEn = "Check the 8 SF6 Breaker Tests inside the Switchyard / SF6 tab: CRM, Timing, IR, Dew Point Moisture, Purity, Leakage, Op Test, and Coil Supervision.",
            practicalNotesUr = "بریکر کے آٹھوں اہم ٹیسٹ سوئچ یارڈ/SF6 سیکشن میں پڑھیں: سی آر ایم، ٹائمنگ، آئی آر، نمی، پیورٹی، لیکیج اور آپریشن ٹیسٹ۔",
            safetyNoteEn = "Never top up or vent SF6 carelessly; SF6 is a potent greenhouse gas. Recover gas with certified cart and wear PPE near arced chambers.",
            safetyNoteUr = "SF6 گیس کو فضا میں نہ چھوڑیں کیونکہ یہ شدید گرین ہاؤس گیس ہے۔ مرمت کے دوران حفاظتی آلات پہنیں۔",
            keySpecs = listOf("Arc Medium" to "Pressurized SF6", "Stage 1" to "Low Gas Alarm", "Stage 2" to "Trip/Close Lockout"),
            diagramType = DiagramType.SF6_BREAKER
        ),
        // PROTECTION & RELAYS
        Lesson(
            id = "pro_01", code = "L5-PRO", level = 5, category = AcademyCategory.PROTECTION_RELAY,
            titleEn = "Overcurrent (50/51), Earth Fault (50N/51N) & TCS",
            titleUr = "اوور کرنٹ، ارتھ فالٹ اور ٹرپ سرکٹ سپرویژن",
            subtitleEn = "Feeder Primary & Backup Time-Current Coordination",
            definitionEn = "Instantaneous (50) and IDMT time-overcurrent (51) relays protect feeders against phase-to-phase short circuits and overloads. Earth fault relays (50N/51N) detect residual ground leakage current (Ir = Ia+Ib+Ic). Trip Circuit Supervision (TCS/95) continuously monitors trip coil wiring health in both OPEN and CLOSED breaker states.",
            definitionUr = "اوور کرنٹ ریلے (50/51) فیز شارٹ سرکٹ اور اوور لوڈ سے بچاتی ہے جبکہ ارتھ فالٹ ریلے (50N/51N) زمین کی طرف جانے والے فالٹ کرنٹ کو پکڑتی ہے۔ ٹرپ سرکٹ سپرویژن (TCS) ہر وقت ٹرپ کوائل اور وائرنگ کی صحت چیک کرتی ہے۔",
            workingPrincipleEn = "IDMT curves trip faster at higher fault multiples (PSM = If / Iset), giving downstream relays time to clear local faults before upstream relays trip (Selectivity!).",
            workingPrincipleUr = "آئی ڈی ایم ٹی (IDMT) ریلے زیادہ فالٹ کرنٹ پر تیزی سے اور کم فالٹ کرنٹ پر دیر سے ٹرپ کرتی ہے تاکہ صرف متاثرہ فیڈر بند ہو۔",
            realLifeAppEn = "IEC Standard Inverse curve formula implemented in modern numerical feeder relays.",
            realLifeAppUr = "جدید ڈیجیٹل فیڈر ریلے میں IEC اسٹینڈرڈ انورس کرو استعمال ہوتا ہے۔",
            formula = "t = TMS × (0.14 / (PSM^0.02 − 1))   [IEC Standard Inverse]",
            exampleEn = "At PSM = 5 and TMS = 0.2: t = 0.2 × (0.14 / (5^0.02 − 1)) ≈ 0.86 seconds.",
            exampleUr = "اگر PSM پانچ اور TMS 0.2 ہو تو ٹرپنگ ٹائم تقریباً 0.86 سیکنڈ ہوگا۔",
            practicalNotesEn = "Healthy TCS lamps / relay healthy status prove Trip Coil 1 & 2, DC MCB, and auxiliary contacts are intact.",
            practicalNotesUr = "ٹی سی ایس الارم آتے ہی فوراً ٹرپ کوائل، ڈی سی ایم سی بی اور آگزلیری کانٹیکٹس چیک کریں۔",
            safetyNoteEn = "Never defeat or leave TCS alarms uninvestigated—a dead trip circuit leaves a live substation unprotected!",
            safetyNoteUr = "ٹی سی ایس الارم کو کبھی نظرانداز نہ کریں ورنہ فالٹ آنے پر بریکر ٹرپ نہیں ہوگا۔",
            keySpecs = listOf("50 / 51" to "Inst / IDMT OC", "50N / 51N" to "Earth Fault", "TCS" to "Monitors Trip Circuit"),
            diagramType = DiagramType.PROTECTION_SCHEME
        ),
        Lesson(
            id = "pro_02", code = "L5-DIFF", level = 5, category = AcademyCategory.PROTECTION_RELAY,
            titleEn = "Differential (87), REF (64), Distance (21) & Lockout (86)",
            titleUr = "ڈیفرینشل (87)، آر ای ایف (64)، ڈسٹینس (21) اور لاک آؤٹ (86)",
            subtitleEn = "High-Speed Unit Protection for Transformers, Lines & Busbars",
            definitionEn = "Differential (87T/87B) compares current entering vs leaving a protected zone—if the difference exceeds bias threshold, an internal fault exists and trips instantly. REF (64) detects low-impedance ground faults inside star windings. Distance (21) measures impedance (Z = V/I) along transmission lines across Zones 1, 2, 3. Lockout (86) latches open tripping all associated breakers until manually reset.",
            definitionUr = "ڈیفرینشل ریلے اندر آنے اور باہر جانے والے کرنٹ کا موازنہ کر کے اندرونی فالٹ فوراً ٹرپ کرتی ہے۔ آر ای ایف اسٹار وائنڈنگ میں ارتھ فالٹ پکڑتی ہے۔ ڈسٹینس ریلے (21) لائن کا امپیڈینس ناپ کر فالٹ کا فاصلہ معلوم کرتی ہے۔ لاک آؤٹ ریلے (86) فالٹ کے بعد دوبارہ آن ہونے سے روکتی ہے۔",
            workingPrincipleEn = "87T applies harmonic restraint (2nd harmonic for magnetizing inrush, 5th for over-excitation) to avoid nuisance trips on energization. Distance Zone-1 typically covers ~80% of line length instantaneously; Zone-2 covers ~120% with ~0.3–0.4s delay.",
            workingPrincipleUr = "87T ریلے ان رش کرنٹ سے بچنے کے لیے ہارمونک ریسٹرینٹ استعمال کرتی ہے۔ ڈسٹینس زون-1 فوراً اور زون-2 معمولی وقفے کے بعد ٹرپ کرتا ہے۔",
            realLifeAppEn = "Core protection suite on every 132kV, 220kV, and 500kV transformer, busbar, and transmission corridor.",
            realLifeAppUr = "یہ تمام 132kV تا 500kV ٹرانسفارمرز، بس بارز اور ٹرانسمیشن لائنوں کی مرکزی حفاظت ہے۔",
            formula = "I_diff = |I_1 − I_2|  |  Z_fault = V_fault / I_fault",
            practicalNotesEn = "Other critical ANSI functions: Overvoltage (59), Undervoltage (27), Overfrequency (81O), Underfrequency (81U), Breaker Failure (50BF — trips adjacent bus breakers if faulty CB sticks!).",
            practicalNotesUr = "دیگر اہم ریلے: اوور وولٹیج (59)، انڈر وولٹیج (27)، اوور فریکوئنسی (81O)، انڈر فریکوئنسی (81U) اور بریکر فیلئر (50BF)۔",
            safetyNoteEn = "Verify CT ratios, vector-group phase compensation, and star-point polarity before commissioning 87/64 schemes!",
            safetyNoteUr = "87 یا 64 ریلے چالو کرنے سے پہلے سی ٹی ریشو اور ویکٹر کمپنسیشن کی مکمل تصدیق کریں۔",
            keySpecs = listOf("87T / 87B" to "Tx / Bus Differential", "21" to "Line Distance Z", "50BF / 86" to "Breaker Fail / Lockout"),
            diagramType = DiagramType.PROTECTION_SCHEME,
            quickQuiz = QuickQuestion(
                "What does ANSI code 86 signify in a grid station protection panel?",
                "گرڈ اسٹیشن پروٹیکشن پینل میں ANSI کوڈ 86 کس ریلے کو ظاہر کرتا ہے؟",
                listOf("Buchholz Alarm", "Master Trip Lockout Relay", "Overfrequency Relay", "Voltage Regulator"),
                1,
                "Relay 86 is a hand-reset latching Lockout Relay that trips associated breakers and blocks reclosing until fault is investigated and manually reset.",
                "کوڈ 86 لاک آؤٹ ریلے ہے جو فالٹ پر بریکر ٹرپ کر کے دستی ری سیٹ تک دوبارہ بند ہونے سے روکتی ہے۔"
            )
        ),
        // CURRICULUM LEVELS 7-10 CAPSTONES
        Lesson(
            id = "adv_07", code = "L7-TEST", level = 7, category = AcademyCategory.TRANSFORMER_TESTING,
            titleEn = "Commissioning & Testing Philosophy",
            titleUr = "ٹیسٹنگ اور کمیشننگ کے اصول",
            subtitleEn = "FAT vs SAT Baseline Fingerprinting & Safe Isolation Protocol",
            definitionEn = "Testing & Commissioning verifies every transformer, breaker, CT/PT, relay, and earth mat against IEC/IEEE standards and factory acceptance baselines (FAT) prior to first energization.",
            definitionUr = "ٹیسٹنگ اور کمیشننگ کا مقصد نئے یا مرمت شدہ آلات کو چالو کرنے سے پہلے IEC/IEEE معیارات اور فیکٹری رپورٹ کے مطابق محفوظ ثابت کرنا ہے۔",
            workingPrincipleEn = "Follow sequence: Visual/Mechanical → Isolation & Earthing → IR/PI/Tanδ/SFRA/TTR/WR → Secondary Injection Relay Tests → Interlock & Trip Matrix → Soak Energization.",
            workingPrincipleUr = "ترتیب: ظاہری معائنہ ← آئسولیشن و ارتھنگ ← الیکٹریکل ٹیسٹس ← ریلے انجیکشن ٹیسٹ ← انٹرلاک اور ٹرپ میٹرکس ← چارجنگ۔",
            realLifeAppEn = "Site Acceptance Test (SAT) reports become the permanent lifetime fingerprint for predictive maintenance.",
            realLifeAppUr = "کمیشننگ رپورٹ مستقبل میں کسی بھی خرابی کے موازنے کے لیے مستقل حوالہ بنتی ہے۔",
            practicalNotesEn = "Explore all 16 Transformer Tests inside the Transformer Testing tab!",
            practicalNotesUr = "تمام 16 ٹرانسفارمر ٹیسٹس کے لیے ٹرانسفارمر ٹیسٹنگ ٹیب دیکھیں۔",
            safetyNoteEn = "High-voltage test leads must be barricaded, verbally cleared, and discharged completely after every test.",
            safetyNoteUr = "ٹیسٹنگ ایریا میں بیریکیڈ لگائیں اور ہر ٹیسٹ کے بعد آلے کو مکمل ڈسچارج کریں۔",
            keySpecs = listOf("FAT" to "Factory Acceptance", "SAT" to "Site Acceptance", "Relay Test" to "Secondary Injection"),
            diagramType = DiagramType.TRANSFORMER_TESTING_SET
        ),
        Lesson(
            id = "adv_08", code = "L8-CALC", level = 8, category = AcademyCategory.GRID_STATION,
            titleEn = "Essential Grid Station Calculation Standards",
            titleUr = "گرڈ اسٹیشن کے اہم انجینئرنگ حسابات",
            subtitleEn = "MVA, MW, MVAR, Full-Load Amps, Fault MVA & CT/PT Scaling",
            definitionEn = "Accurate power system calculations rely on consistent units (kV, A, kW/MW, kVA/MVA, PF) and exact three-phase √3 relationships—never mix phase and line-to-line voltages.",
            definitionUr = "درست حسابات کے لیے اکائیوں (kV, A, MW, MVA, PF) کی مطابقت اور √3 کا صحیح استعمال لازمی ہے۔",
            workingPrincipleEn = "Three-phase relationships: S = √3·V·I/1000 (kVA), P = S·PF (kW), Q = √(S²−P²) (kVAR), I_FL = MVA·1000 / (√3·kV).",
            workingPrincipleUr = "تھری فیز میں پاور اور کرنٹ معلوم کرنے کے لیے ہمیشہ وولٹیج (لائن ٹو لائن) اور پاور فیکٹر درج کریں۔",
            realLifeAppEn = "Used daily for transformer loading %, breaker rating verification, CT sizing, and capacitor compensation.",
            realLifeAppUr = "ٹرانسفارمر لوڈ فیصد، سی ٹی سائزنگ اور کیپیسٹر بینک کے انتخاب میں روزانہ استعمال ہوتے ہیں۔",
            formula = "I_sc ≈ MVA_base / (%Z / 100) / (√3 × kV)  [Approx Fault Current]",
            practicalNotesEn = "Open the Tools tab to launch all interactive step-by-step calculators.",
            practicalNotesUr = "ٹولز ٹیب میں تمام کیلکولیٹرز مرحلہ وار فارمولے کے ساتھ استعمال کریں۔",
            safetyNoteEn = "Never select breakers or fuses from rough mental estimates—verify full fault-level studies.",
            safetyNoteUr = "بریکر یا فیوز کا انتخاب ہمیشہ درست شارٹ سرکٹ اسٹڈی کے مطابق کریں۔",
            keySpecs = listOf("√3" to "1.73205", "1 MVA" to "1000 kVA", "1 MW" to "1000 kW"),
            diagramType = DiagramType.GRID_FLOW_500KV
        ),
        Lesson(
            id = "adv_09", code = "L9-MNT", level = 9, category = AcademyCategory.GRID_STATION,
            titleEn = "Maintenance Strategy & Troubleshooting",
            titleUr = "دیکھ بھال اور فالٹ ٹربل شوٹنگ",
            subtitleEn = "Preventive Schedules, Condition Monitoring & LOTO Discipline",
            definitionEn = "World-class substations combine Daily/Monthly/Quarterly/Annual Preventive Maintenance (PM) with Condition-Based Monitoring (DGA, IR thermography, SF6 dew point, online PD) to stop failures before outages happen.",
            definitionUr = "بہترین گرڈ اسٹیشن روزانہ، ماہانہ، سہ ماہی اور سالانہ چیک لسٹس کے ساتھ تھرموگرافی اور ڈی جی اے مانیٹرنگ استعمال کر کے بڑے فالٹ سے پہلے ہی بچاؤ کرتے ہیں۔",
            workingPrincipleEn = "Systematic troubleshooting: Secure safety → Read annunciator & relay flags → Inspect disturbance recorder (DR) → Field visual patrol → Isolate faulty element → Test before re-energizing.",
            workingPrincipleUr = "خرابی تلاش کرنے کی ترتیب: حفاظت ← ریلے فلیگ و الارم ← فالٹ ریکارڈر ← فیلڈ معائنہ ← آئسولیشن ← ٹیسٹنگ ← بحالی۔",
            realLifeAppEn = "Use the Maintenance Checklists in the Tools tab to save real inspection records locally on your device.",
            realLifeAppUr = "ٹولز ٹیب کی چیک لسٹس میں اپنی انسپیکشن کی تاریخ اور نوٹس محفوظ کریں۔",
            practicalNotesEn = "Always attach clear Lockout/Tagout (LOTO) tags before opening marshalling kiosks or breaker compartments.",
            practicalNotesUr = "مرمت شروع کرنے سے پہلے لاک آؤٹ ٹیگ آؤٹ (LOTO) ضرور لگائیں۔",
            safetyNoteEn = "Safety rule: De-energize → Lockout → Verify Dead → Ground/Earth → Barricade.",
            safetyNoteUr = "حفاظتی اصول: بند کریں ← لاک لگائیں ← وولٹیج صفر چیک کریں ← ارتھ کریں ← بیریکیڈ لگائیں۔",
            keySpecs = listOf("TBM" to "Time-Based PM", "CBM" to "DGA / Thermography", "LOTO" to "Mandatory Permit"),
            diagramType = DiagramType.PROTECTION_SCHEME
        ),
        Lesson(
            id = "adv_10", code = "L10-ADV", level = 10, category = AcademyCategory.GRID_STATION,
            titleEn = "Advanced Grid Engineering: GIS, IEC 61850 & Smart Grids",
            titleUr = "ایڈوانسڈ گرڈ انجینئرنگ: جی آئی ایس اور اسمارٹ گرڈ",
            subtitleEn = "Digital Substations, GOOSE Messaging, Renewable Integration & Arc-Flash Safety",
            definitionEn = "Modern advanced substations replace copper hard-wiring with IEC 61850 fiber-optic Ethernet networks (GOOSE peer-to-peer tripping & Sampled Values), Gas-Insulated Switchgear (GIS) for compact urban sites, and wide-area synchrophasors (PMU).",
            definitionUr = "جدید ڈیجیٹل گرڈ اسٹیشنوں میں تانبے کی وائرنگ کی جگہ IEC 61850 فائبر آپٹک نیٹ ورک، کمپیکٹ جی آئی ایس (GIS) اور اسمارٹ پی ایم یو استعمال کیے جاتے ہیں۔",
            workingPrincipleEn = "GIS encloses busbars, CBs, CTs, and isolators inside grounded SF6/clean-air metal chambers cutting footprint by ~70–85%. Merging units digitize CT/PT signals right in the yard.",
            workingPrincipleUr = "جی آئی ایس میں تمام آلات بند میٹل چیمبرز کے اندر ہوتے ہیں جس سے جگہ 70 تا 85 فیصد کم لگتی ہے۔",
            realLifeAppEn = "Essential for dense metro areas, underground hydro plants, wind/solar pooling stations, and automated grid restoration.",
            realLifeAppUr = "بڑے شہروں، ونڈ اور سولر پارکس کے لیے یہ ٹیکنالوجی مستقبل کی بنیاد ہے۔",
            practicalNotesEn = "Synchronized GPS/PTP timing enables sub-millisecond wide-area fault analysis across hundreds of kilometers.",
            practicalNotesUr = "جی پی ایس ٹائم سنک کی بدولت پورے ملک کے فالٹ ریکارڈز ملی سیکنڈ کی درستگی سے ملائے جا سکتے ہیں۔",
            safetyNoteEn = "Follow cybersecurity access controls on digital relay ports and strict arc-flash PPE boundaries.",
            safetyNoteUr = "ڈیجیٹل ریلے پورٹس کی سائبر سیکیورٹی اور آرک فلیش حفاظتی حدود پر سختی سے عمل کریں۔",
            keySpecs = listOf("Protocol" to "IEC 61850 GOOSE/SV", "GIS Space" to "~75% smaller", "Grid Sync" to "PMU / PTP"),
            diagramType = DiagramType.GRID_FLOW_500KV
        )
    )
}
