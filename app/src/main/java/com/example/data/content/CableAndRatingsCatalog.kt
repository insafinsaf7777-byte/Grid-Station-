package com.example.data.content

import com.example.data.model.AcademyCategory
import com.example.data.model.BreakerRatingRow
import com.example.data.model.CableSpec
import com.example.data.model.DiagramType
import com.example.data.model.Lesson
import com.example.data.model.QuickQuestion

object CableAndRatingsCatalog {

    /**
     * Illustrative reference values for 11kV XLPE (6.35/11 kV, 90°C conductor) per typical
     * manufacturer catalogues aligned with IEC 60502-2 / IEC 60287.
     * NOTE: Always verify final ampacity, soil thermal resistivity, grouping/depth derating,
     * and sheath bonding against the exact cable manufacturer datasheet and project design.
     */
    val cable11kVSpecs: List<CableSpec> = listOf(
        CableSpec(185, 365, 395, 445, 305, 345, 0.128, 0.211, 0.108),
        CableSpec(240, 474, 460, 520, 355, 405, 0.098, 0.162, 0.104),
        CableSpec(300, 592, 520, 595, 400, 460, 0.079, 0.130, 0.100),
        CableSpec(400, 789, 590, 685, 455, 535, 0.063, 0.102, 0.097),
        CableSpec(500, 987, 665, 780, 515, 610, 0.050, 0.081, 0.094),
        CableSpec(630, 1243, 745, 895, 580, 700, 0.041, 0.064, 0.091)
    )

    /**
     * Typical IEC 62271-100 circuit breaker reference ratings across substation voltage classes.
     * Exact values depend on utility fault level and OEM nameplate.
     */
    val breakerRatingsTable: List<BreakerRatingRow> = listOf(
        BreakerRatingRow(
            voltageClass = "11 kV", maxUm = "12 kV",
            normalCurrentA = "630 / 1250 / 2000 / 3150 A",
            breakingIscKa = "25 / 31.5 / 40 kA",
            makingPeakKa = "62.5 / 79 / 100 kA (2.5×Isc)",
            withstandIcw = "25–40 kA (3 s)",
            sequence = "O – 0.3 s – CO – 3 min – CO",
            timingMs = "Open ~35–55 ms | Close ~50–80 ms",
            medium = "Vacuum (VCB)", tripCloseCoil = "110V DC / 220V DC"
        ),
        BreakerRatingRow(
            voltageClass = "33 kV", maxUm = "36 kV",
            normalCurrentA = "1250 / 2000 / 2500 A",
            breakingIscKa = "25 / 31.5 kA",
            makingPeakKa = "62.5 / 79 kA",
            withstandIcw = "25–31.5 kA (3 s)",
            sequence = "O – 0.3 s – CO – 3 min – CO",
            timingMs = "Open ~35–50 ms | Close ~55–85 ms",
            medium = "VCB / SF6", tripCloseCoil = "110V DC"
        ),
        BreakerRatingRow(
            voltageClass = "132 kV", maxUm = "145 kV",
            normalCurrentA = "1600 / 2000 / 3150 A",
            breakingIscKa = "31.5 / 40 kA",
            makingPeakKa = "79 / 100 kA",
            withstandIcw = "31.5–40 kA (3 s)",
            sequence = "O – 0.3 s – CO – 3 min – CO",
            timingMs = "Open ~20–40 ms | Close ~50–80 ms",
            medium = "SF6 (~5–7 bar OEM)", tripCloseCoil = "110V / 220V DC (Dual TC)"
        ),
        BreakerRatingRow(
            voltageClass = "220 kV", maxUm = "245 kV / 252 kV",
            normalCurrentA = "2000 / 3150 / 4000 A",
            breakingIscKa = "40 / 50 kA",
            makingPeakKa = "100 / 125 kA",
            withstandIcw = "40–50 kA (1–3 s)",
            sequence = "O – 0.3 s – CO – 3 min – CO",
            timingMs = "Open ~18–35 ms | Close ~45–75 ms",
            medium = "SF6 (~6–7.5 bar OEM)", tripCloseCoil = "220V / 110V DC (Dual TC)"
        )
    )

    val advancedLessons: List<Lesson> = listOf(
        // MODULE 1: 11kV FEEDER CABLE ENGINEERING
        Lesson(
            id = "cbl_01", code = "CBL-01", level = 8, category = AcademyCategory.CABLE_ENGINEERING,
            titleEn = "11kV XLPE Cable Construction, Cu vs Al & Sizes (mm² / MCM)",
            titleUr = "11 کے وی ایکس ایل پی ای کیبل کی ساخت، تانبہ بمقابلہ ایلومینیم اور سائز",
            subtitleEn = "Single-Core vs Three-Core • 185 to 630 mm² & kcmil/MCM Conversion",
            definitionEn = "11kV feeder cables use Cross-Linked Polyethylene (XLPE) insulation rated 90°C continuous (250°C short-circuit) with conductor screen, XLPE dielectric, insulation screen, copper tape/wire metallic screen, armouring, and PVC/HDPE outer sheath per IEC 60502-2.",
            definitionUr = "11kV فیڈر کیبلز میں ایکس ایل پی ای (XLPE) انسولیشن ہوتی ہے جو عام حالت میں 90 ڈگری اور شارٹ سرکٹ پر 250 ڈگری سینٹی گریڈ برداشت کرتی ہے۔ اس کے گرد اسکرین، تانبے کی شیلڈ، آرمر اور مضبوط جیکٹ ہوتی ہے۔",
            workingPrincipleEn = "Single-core cables are preferred for high ampacity (300–630 mm²) using non-magnetic aluminium wire armour (AWA) in trefoil/flat formation to prevent eddy-current heating. Three-core cables (often 185–300 mm²) use steel wire/tape armour (SWA/STA). Conversion: 1 kcmil (MCM) = 0.5067 mm² (e.g., 500 mm² ≈ 987 kcmil, 630 mm² ≈ 1243 kcmil). Copper offers ~1.6× lower resistance than Aluminium for equal cross-section.",
            workingPrincipleUr = "بڑے لوڈ (300 تا 630 mm²) کے لیے سنگل کور کیبل نان میگنیٹک ایلومینیم آرمر کے ساتھ لگائی جاتی ہے تاکہ ایڈی کرنٹ گرمی نہ بنے۔ فارمولا: 1 kcmil/MCM برابر ہے 0.5067 mm²۔ تانبے کی مزاحمت ایلومینیم سے کم ہوتی ہے اس لیے وہ زیادہ کرنٹ اٹھاتا ہے۔",
            realLifeAppEn = "Connects 132/11kV Power Transformer LV bushings to 11kV indoor switchgear panels, capacitor banks, and underground city outgoing feeders.",
            realLifeAppUr = "یہ پاور ٹرانسفارمر کی 11kV سائیڈ کو انڈور سوئچ گیئر پینل، کیپیسٹر بینک اور زیر زمین فیڈرز سے جوڑتی ہے۔",
            formula = "kcmil (MCM) = mm² ÷ 0.5067   |   I_sc(kA, 1s) ≈ (k × A) ÷ (1000 × √t)   [Cu k=143, Al k=94]",
            exampleEn = "500 mm² Cu XLPE for 1 s fault: I_sc ≈ (143 × 500) / 1000 = 71.5 kA withstand. Equivalent size ≈ 987 kcmil (MCM).",
            exampleUr = "500 mm² تانبے کی XLPE کیبل 1 سیکنڈ میں تقریباً 71.5 kA شارٹ سرکٹ کرنٹ برداشت کر سکتی ہے اور اس کا MCM سائز تقریباً 987 kcmil ہے۔",
            practicalNotesEn = "IMPORTANT: Cable failure does NOT occur at one universal current value! Safe ampacity depends on conductor metal, soil thermal resistivity, burial depth, grouping/spacing, ambient air/ground temperature, sheath bonding, and manufacturer IEC 60287 datasheets.",
            practicalNotesUr = "اہم نوٹ: کیبل کسی ایک ہی مقررہ کرنٹ پر فیل نہیں ہوتی؛ اصل گنجائش زمین کی حرارتی مزاحمت، گہرائی، اردگرد درجہ حرارت، گروپنگ اور کمپنی کی ڈیٹا شیٹ پر منحصر ہوتی ہے۔",
            safetyNoteEn = "Verify sheath earthing design (solid vs single-point bonding), de-energize, spike/verify dead, and discharge cable capacitance before cutting or jointing.",
            safetyNoteUr = "کیبل جوائنٹنگ یا کٹنگ سے پہلے مکمل بندش، وولٹیج صفر اور کیبل کی چارجنگ ڈسچارج کرنے کی تصدیق کریں۔",
            keySpecs = listOf("Sizes Covered" to "185, 240, 300, 400, 500, 630 mm²", "XLPE Temp" to "90°C Cont. / 250°C SC", "Standard" to "IEC 60502-2 / IEC 60287"),
            diagramType = DiagramType.CABLE_XLPE,
            quickQuiz = QuickQuestion(
                "Why do 11kV single-core cables normally use Aluminium Wire Armour (AWA) instead of Steel Wire Armour (SWA)?",
                "11kV سنگل کور کیبلز میں اسٹیل (SWA) کے بجائے ایلومینیم آرمر (AWA) کیوں استعمال کیا جاتا ہے؟",
                listOf("AWA is heavier", "Non-magnetic AWA prevents destructive eddy-current heating", "To raise resistance", "Steel melts at 50°C"),
                1,
                "Magnetic steel armour wrapping a single AC phase creates intense induced eddy-current/hysteresis losses and overheating.",
                "سنگل کور میں اسٹیل آرمر میگنیٹک ہونے کی وجہ سے شدید ایڈی کرنٹ گرمی پیدا کرتا ہے، اس لیے ایلومینیم آرمر لگاتے ہیں۔"
            )
        ),
        Lesson(
            id = "cbl_02", code = "CBL-02", level = 8, category = AcademyCategory.CABLE_ENGINEERING,
            titleEn = "Cable Installation, Voltage Drop, Termination & Fault Testing",
            titleUr = "کیبل بچھانے کے طریقے، وولٹیج ڈراپ، ٹرمینیشن اور فالٹ ٹیسٹنگ",
            subtitleEn = "Underground Trench, Cable Tray, Stress Cones, VLF/IR & Fault Locating",
            definitionEn = "Reliable 11kV feeder operation depends on proper trench sand bedding/backfill or ventilated tray spacing, controlled voltage drop (typically ≤3–5% target per project), clean heat-shrink/cold-shrink stress-control terminations, and periodic diagnostic testing.",
            definitionUr = "محفوظ 11kV کیبل آپریشن کے لیے ریت کی تہہ والے ٹرنچ یا کھلی کیبل ٹرے، محدود وولٹیج ڈراپ، معیاری اسٹریس کون ٹرمینیشن اور باقاعدہ ٹیسٹنگ ضروری ہے۔",
            workingPrincipleEn = "Terminations shape high electric field stress where the metallic screen ends using semi-conducting stress-control tubes/mastics. Voltage drop: ΔV = √3 × I × L(km) × (R cosφ + X sinφ) ÷ parallel_runs. Field tests include Insulation Resistance (5kV Megger), VLF Hi-Pot (0.1 Hz), Tan Delta diagnostic, Partial Discharge (PD), and Surge Wave Reflection (TDR + Thumper) to pinpoint buried faults.",
            workingPrincipleUr = "ٹرمینیشن کے دوران شیلڈ ختم ہونے کے مقام پر الیکٹرک فیلڈ دباؤ کم کرنے کے لیے اسٹریس کون لگائی جاتی ہے۔ خرابی ڈھونڈنے کے لیے میگر، وی ایل ایف (VLF)، ٹین ڈیلٹا اور ٹی ڈی آر (TDR) ٹیسٹ کیے جاتے ہیں۔",
            realLifeAppEn = "Always derate grouped cables in concrete ducts or congested basements and use the interactive Cable Sizing Calculator in the Tools tab.",
            realLifeAppUr = "بند ڈکٹ یا اکٹھی رکھی کیبلز پر ڈیریٹنگ فیکٹر لگائیں اور ٹولز ٹیب کا کیبل سائزنگ کیلکولیٹر استعمال کریں۔",
            formula = "ΔV = √3 × I_L × L(km) × (R·cos φ + X·sin φ) ÷ n   |   %VD = (ΔV ÷ V_LL) × 100",
            practicalNotesEn = "Respect minimum bending radius (typically 12–15 × OD for 11kV single-core / 10–12 × OD three-core—verify manufacturer spec) to avoid cracking XLPE insulation.",
            practicalNotesUr = "کیبل کو مقررہ کم از کم بینڈنگ ریڈیس سے زیادہ نہ موڑیں ورنہ اندرونی انسولیشن متاثر ہو سکتی ہے۔",
            safetyNoteEn = "High-voltage VLF/DC Hi-Pot testing stores charge inside XLPE; discharge for full duration with grounded rod before touching terminals.",
            safetyNoteUr = "ٹیسٹنگ کے بعد کیبل کو گراؤنڈڈ ڈسچارج راڈ سے مکمل طور پر ڈسچارج کریں۔",
            keySpecs = listOf("VLF Test" to "0.1 Hz AC diagnostic", "PD / TDR" to "Pinpoint underground faults", "Stress Control" to "Heat/Cold-shrink cones"),
            diagramType = DiagramType.CABLE_XLPE
        ),
        // MODULE 2: CIRCUIT BREAKER ENGINEERING RATINGS
        Lesson(
            id = "rtg_cb", code = "RTG-CB", level = 4, category = AcademyCategory.EQUIPMENT_RATINGS,
            titleEn = "Circuit Breaker Ratings: Continuous vs Breaking Capacity",
            titleUr = "سرکٹ بریکر ریٹنگز: نارمل کرنٹ بمقابلہ بریکنگ کیپیسٹی",
            subtitleEn = "11kV, 33kV, 132kV & 220kV • Ir, Isc (kA), Making Peak, Icw & Timing",
            definitionEn = "A circuit breaker is defined by distinct ratings per IEC 62271-100: Rated Max Voltage (Um), Continuous Normal Current (Ir in A), Short-Circuit Breaking Capacity (Isc in kA rms), Peak Making Current (Ip = 2.5×Isc @ 50Hz), Short-Time Withstand (Icw for 1–3s), Operating Sequence (O-0.3s-CO-3min-CO), Opening/Closing Times, SF6 Pressure, and Trip/Close Coil DC voltages.",
            definitionUr = "سرکٹ بریکر کی ریٹنگز دو الگ حصوں میں ہوتی ہیں: نارمل مسلسل کرنٹ (Ir ایمپیئر میں) اور فالٹ کاٹنے کی طاقت (Isc کلو ایمپیئر kA میں)۔ اس کے علاوہ میکنگ کرنٹ، شارٹ ٹائم وِداسٹینڈ، آپریٹنگ سیکوئنس اور اوپننگ/کلوزنگ ٹائم اہم ہیں۔",
            workingPrincipleEn = "CRITICAL DISTINCTION: A breaker rated 2000 A / 40 kA carries 2000 A continuously without overheating, yet can safely interrupt a massive 40,000 A (40 kA) short-circuit fault arc when commanded by a protection relay via its DC trip coil. It does NOT automatically trip at 2000 A—the relay measures CT current and decides when to trip!",
            workingPrincipleUr = "انتہائی اہم فرق: 2000A / 40kA کا بریکر عام حالت میں 2000 ایمپیئر مسلسل چلا سکتا ہے جبکہ فالٹ پر 40,000 ایمپیئر (40kA) تک شارٹ سرکٹ کاٹ سکتا ہے۔ بریکر خود 2000A پر ٹرپ نہیں ہوتا بلکہ ریلے کے حکم پر کھلتا ہے۔",
            realLifeAppEn = "Always verify available bus fault kA against Isc and continuous load amps against Ir separately when replacing or upgrading a bay.",
            realLifeAppUr = "نیا بریکر منتخب کرتے وقت لوڈ کرنٹ (Ir) اور اسٹیشن فالٹ لیول (Isc) الگ الگ چیک کریں۔",
            formula = "I_making_peak = 2.5 × I_sc (50 Hz IEC)  |  2.6 × I_sc (60 Hz)",
            practicalNotesEn = "Check the Breaker Ratings Comparison Table right inside the Academy → Breaker & 252kV tab for 11kV, 33kV, 132kV & 220kV examples.",
            practicalNotesUr = "اکیڈمی میں 11kV، 33kV، 132kV اور 220kV بریکرز کا مکمل موازنہ ٹیبل دیکھیں۔",
            safetyNoteEn = "Never close a breaker whose SF6 gas is in Stage-2 Lockout or whose Isc rating is below actual system short-circuit fault level.",
            safetyNoteUr = "اگر SF6 گیس لاک آؤٹ ہو یا فالٹ لیول بریکر کی بریکنگ کیپیسٹی سے زیادہ ہو تو بریکر آپریٹ نہ کریں۔",
            keySpecs = listOf("Continuous Ir" to "630–4000 A typical", "Breaking Isc" to "25–50 kA rms", "Sequence" to "O-0.3s-CO-3min-CO"),
            diagramType = DiagramType.BREAKER_RATINGS_252KV
        ),
        // MODULE 3: ISOLATOR ENGINEERING (2000A + INTERLOCKING)
        Lesson(
            id = "rtg_iso", code = "RTG-ISO", level = 4, category = AcademyCategory.EQUIPMENT_RATINGS,
            titleEn = "Isolator Engineering: 2000A Continuous & Interlocking",
            titleUr = "آئسولیٹر انجینئرنگ: 2000A ریٹنگ اور انٹرلاکنگ",
            subtitleEn = "Off-Load Isolation, Short-Time/Peak Withstand, Earth Switch & Safety",
            definitionEn = "An Isolator (Disconnector) rated e.g. 2000 A continuous carries normal rated load indefinitely without excessive contact temperature rise, withstands fault currents mechanically/thermally (Icw e.g. 40 kA 3 s; peak Ip e.g. 100 kAp), and creates a visible air-gap safety break.",
            definitionUr = "2000A ریٹنگ والا آئسولیٹر بغیر گرم ہوئے مسلسل 2000 ایمپیئر لوڈ چلا سکتا ہے اور فالٹ کے دوران مقررہ شارٹ ٹائم (Icw) و پیک کرنٹ برداشت کر سکتا ہے تاکہ مرمت کے لیے واضح کھلا فاصلہ مل سکے۔",
            workingPrincipleEn = "CRITICAL: An isolator is NOT an overcurrent tripping device and has NO arc-extinction chamber. It MUST NOT interrupt load current unless specifically designed and rated as a load-break switch! Electrical and mechanical interlocking prevents opening an isolator while its paired CB is closed, or closing an earth switch onto a live line.",
            workingPrincipleUr = "انتہائی اہم: آئسولیٹر اوور کرنٹ ٹرپنگ آلہ نہیں ہے اور نہ ہی لوڈ کرنٹ کاٹ سکتا ہے (سوائے خاص لوڈ بریک سوئچ کے)۔ مکینیکل اور الیکٹریکل انٹرلاک بریکر بند ہونے کی صورت میں آئسولیٹر کھلنے سے روکتے ہیں۔",
            realLifeAppEn = "Silver-plated contact jaws are checked for micro-ohm contact resistance and IR thermography hot-spots during preventive maintenance.",
            realLifeAppUr = "دیکھ بھال کے دوران کانٹیکٹ ریزسٹنس (مائیکرو اوہم) اور تھرموگرافی سے گرم مقامات چیک کیے جاتے ہیں۔",
            formula = "P_contact_loss = I² × R_contact   (2000² × 20 μΩ = 80 W heating per pole!)",
            practicalNotesEn = "Inspect motorized gear drive limit switches, padlocking pins, auxiliary contacts, and earth-switch braids regularly.",
            practicalNotesUr = "موٹر ڈرائیو، لمٹ سوئچ، پیڈ لاک اور ارتھ سوئچ کی حالت باقاعدگی سے چیک کریں۔",
            safetyNoteEn = "NEVER bypass electrical/mechanical interlocks! Operating an off-load isolator under load causes fatal open-air arc flash.",
            safetyNoteUr = "انٹرلاک کو کبھی بائی پاس نہ کریں۔ لوڈ پر آئسولیٹر کھولنے سے جان لیوا آرک فلیش ہو سکتا ہے۔",
            keySpecs = listOf("Continuous Ir" to "e.g. 2000 A", "Icw / Peak Ip" to "40 kA (3s) / 100 kAp", "Interruption" to "OFF-LOAD ONLY"),
            diagramType = DiagramType.BREAKER_RATINGS_252KV
        ),
        // MODULE 4: CT, PT & CVT ENGINEERING
        Lesson(
            id = "rtg_ctpt", code = "RTG-CTPT", level = 4, category = AcademyCategory.EQUIPMENT_RATINGS,
            titleEn = "CT, PT & CVT Deep Engineering (1200/5, 800/5, 600/5 & Burden)",
            titleUr = "سی ٹی، پی ٹی اور سی وی ٹی کی گہری انجینئرنگ",
            subtitleEn = "1A vs 5A, Metering vs Protection Cores, Saturation, Polarity & Relay Role",
            definitionEn = "Instrument transformers scale lethal HV signals down safely for relays and meters. Practical CT ratios include 1200/5A, 800/5A, and 600/5A (or /1A secondary to lower I²R cable burden over long switchyard runs). Cores separate Metering (0.2/0.2S/0.5 class) from Protection (5P20/PX class) with rated Burden in VA.",
            definitionUr = "سی ٹی بڑے کرنٹ کو 5A یا 1A میں تبدیل کرتا ہے (مثلاً 1200/5، 800/5، 600/5)۔ میٹرنگ کور (0.2/0.5) درست بلنگ کے لیے اور پروٹیکشن کور (5P20/PX) فالٹ ریلے کے لیے ہوتی ہے جبکہ لوڈ گنجائش VA برڈن میں بتائی جاتی ہے۔",
            workingPrincipleEn = "CRITICAL CLARIFICATION: A CT does NOT independently trip at a specific primary current! It faithfully steps current down; numerical/EM PROTECTION RELAYS analyze CT signals and command the Circuit Breaker trip coil. Likewise, PT and CVT step voltage down to 110V L-L (63.5V L-N) for metering/distance/synchro-check and do NOT act as overcurrent protection devices. Core saturation limits accuracy during massive faults; polarity marks (P1→P2, S1→S2) must match differential (87) & directional (67) schemes.",
            workingPrincipleUr = "انتہائی اہم وضاحت: سی ٹی خود کسی کرنٹ پر ٹرپ نہیں ہوتا بلکہ سگنل پروٹیکشن ریلے کو دیتا ہے جو بریکر کو ٹرپ کرواتی ہے۔ اسی طرح پی ٹی اور سی وی ٹی صرف وولٹیج ناپتے ہیں اور اوور کرنٹ پروٹیکشن کے آلات نہیں ہیں۔",
            realLifeAppEn = "1A secondaries save huge cable losses in large 220kV/500kV switchyards (I²R drops by 25× compared to 5A!).",
            realLifeAppUr = "بڑے 220kV/500kV سوئچ یارڈ میں 1A سیکنڈری کیبل لاس کو 5A کے مقابلے میں 25 گنا کم کرتی ہے۔",
            formula = "VA_burden = I_sec² × Z_lead+relay   |   ALF(5P20) = 20 × I_rated without >5% error",
            practicalNotesEn = "Always verify knee-point voltage (Vk) for PX-class differential CTs and check that only one secondary earthing point exists.",
            practicalNotesUr = "ڈیفرینشل سی ٹی کی نی پوائنٹ وولٹیج (Vk) اور سنگل پوائنٹ ارتھنگ ضرور چیک کریں۔",
            safetyNoteEn = "NEVER open-circuit an energized CT secondary (lethal kV spike!), and NEVER short-circuit an energized PT/CVT secondary!",
            safetyNoteUr = "چلتے ہوئے سی ٹی کی سیکنڈری کبھی اوپن نہ چھوڑیں اور پی ٹی کی سیکنڈری کبھی شارٹ نہ کریں۔",
            keySpecs = listOf("CT Ratios" to "1200/5, 800/5, 600/5, /1A", "PT/CVT Sec" to "110V L-L / 63.5V L-N", "Classes" to "0.2/0.5 | 5P20/PX"),
            diagramType = DiagramType.CT_PT_CIRCUIT
        ),
        // MODULE 5: 252kV MAXIMUM EQUIPMENT VOLTAGE CLASS
        Lesson(
            id = "rtg_252", code = "RTG-252", level = 10, category = AcademyCategory.EQUIPMENT_RATINGS,
            titleEn = "252kV Equipment Voltage Class (Um vs Nominal Un)",
            titleUr = "252 کے وی میکسیمم ایکوئپمنٹ وولٹیج کلاس (Um بمقابلہ Un)",
            subtitleEn = "Nominal 220/230kV vs Um 245/252kV, BIL Impulse & Switching Ratings",
            definitionEn = "IEC 60071 / IEC 62271 strictly distinguishes System Nominal Voltage (Un, e.g., 220 kV or 230 kV) from Highest Voltage for Equipment (Um, e.g., 245 kV or 252 kV). Designing equipment for Um ensures safe continuous insulation tolerance above nominal voltage during light loads and tap swings.",
            definitionUr = "IEC معیار سسٹم کے نارمل وولٹیج (Un مثلاً 220kV یا 230kV) اور آلات کے زیادہ سے زیادہ برداشت کے وولٹیج (Um مثلاً 245kV یا 252kV) میں فرق کرتا ہے تاکہ وولٹیج بڑھنے پر بھی انسولیشن محفوظ رہے۔",
            workingPrincipleEn = "Typical 252kV class equipment (breakers, isolators, CTs, CVTs, GIS) carries Basic Lightning Impulse Withstand Level (BIL) of 950–1050 kVp (1.2/50 μs), 1-minute power-frequency withstand of 460 kV rms, rated continuous currents of 2000–4000 A, and short-circuit ratings of 40–50 kA (1–3 s).",
            workingPrincipleUr = "252kV کلاس آلات عام طور پر 950 سے 1050 kVp لائٹننگ امپلس (BIL)، 460kV پاور فریکوئنسی ٹیسٹ، 2000 تا 4000A مسلسل کرنٹ اور 40 تا 50kA شارٹ سرکٹ برداشت رکھتے ہیں۔",
            realLifeAppEn = "Used globally on 220kV/230kV regional transmission corridors requiring extra insulation margin (altitude, pollution, or voltage swell).",
            realLifeAppUr = "یہ 220/230kV ٹرانسمیشن نیٹ ورکس میں اضافی حفاظتی گنجائش کے لیے استعمال ہوتی ہے۔",
            formula = "Un = 220/230 kV (Nominal)  <  Um = 245/252 kV (Highest Equipment Voltage)",
            practicalNotesEn = "Compare other IEC Um pairs: 11kV → 12kV, 33kV → 36kV, 66kV → 72.5kV, 132kV → 145kV, 220kV → 245kV, 230kV → 252kV, 500kV → 550kV.",
            practicalNotesUr = "دیگر جوڑے: 11kV→12kV، 33kV→36kV، 132kV→145kV، 220kV→245kV، 230kV→252kV، 500kV→550kV۔",
            safetyNoteEn = "Never install lower-Um apparatus (e.g., 145kV Um) on a higher nominal/Um network!",
            safetyNoteUr = "کبھی کم Um کلاس کا آلہ زیادہ وولٹیج والے سسٹم پر نصب نہ کریں۔",
            keySpecs = listOf("Um / Un" to "252 kV max / 230 kV nom", "BIL Impulse" to "950–1050 kVp", "PF Withstand" to "460 kV (1 min)"),
            diagramType = DiagramType.BREAKER_RATINGS_252KV
        ),
        // MODULE 6: TRANSFORMER RATINGS (10, 20, 31.5, 40, 50, 63 MVA+)
        Lesson(
            id = "rtg_tx", code = "RTG-TX", level = 3, category = AcademyCategory.EQUIPMENT_RATINGS,
            titleEn = "Transformer Rating Classes: 10, 20, 31.5, 40, 50 & 63+ MVA",
            titleUr = "ٹرانسفارمر ریٹنگز: 10، 20، 31.5، 40، 50 اور 63+ ایم وی اے",
            subtitleEn = "HV/LV Currents, MW/MVAR, % Loading, Voltage Regulation & Cooling",
            definitionEn = "Standard utility power transformers follow IEC preferred ratings: 10/13, 20/26, 31.5/40, 40/50, 50/63, 100, 160, and 250+ MVA (ONAN / ONAF dual-cooled). Nameplate MVA governs thermal life together with cooling fans/oil pumps, ambient temperature, and impedance (%Z).",
            definitionUr = "معیاری پاور ٹرانسفارمر 10، 20، 31.5، 40، 50، 63، 100، 160 اور 250+ MVA ریٹنگ میں آتے ہیں۔ پنکھے (ONAF) چلنے سے گنجائش عموماً 25 تا 30 فیصد بڑھ جاتی ہے۔",
            workingPrincipleEn = "Percentage Voltage Regulation quantifies secondary droop under lagging inductive load: %VR ≈ %R·cosφ + %X·sinφ (at full load). Total Loss = P_core (fixed) + k²·P_copper_FL (scales with square of loading k = Load/Rating!). Use the upgraded Transformer Calculator in the Tools tab with one-tap 10/20/31.5/40/50/63/100/160/250 MVA presets.",
            workingPrincipleUr = "وولٹیج ریگولیشن لوڈ بڑھنے پر وولٹیج کی کمی ظاہر کرتی ہے جبکہ کاپر لاس لوڈ کے مربع (k²) کے ساتھ بڑھتے ہیں۔ ٹولز ٹیب میں 10 سے 250 MVA پری سیٹ والا کیلکولیٹر استعمال کریں۔",
            realLifeAppEn = "132/11kV units commonly run 20/26 or 31.5/40 MVA; 220/132kV units run 160/250 MVA.",
            realLifeAppUr = "132/11kV گرڈ پر 20/26 یا 31.5/40 MVA اور 220/132kV پر 160 یا 250 MVA عام ہیں۔",
            formula = "%VR ≈ %R·cos φ + %X·sin φ   |   I_FL = (MVA × 1000) / (√3 × kV)   |   P_loss = P_core + k²·P_cu",
            practicalNotesEn = "High ambient temperatures (>40°C) reduce allowable continuous overload margin—always follow IEEE C57.91 / IEC 60076-7 loading guides.",
            practicalNotesUr = "زیادہ گرمی کے موسم (40°C سے اوپر) میں ٹرانسفارمر کی اوور لوڈ گنجائش کم ہو جاتی ہے۔",
            safetyNoteEn = "Verify OLTC tap range, cooling bank auto-start, and oil/winding temperatures before pushing transformers above 85% loading.",
            safetyNoteUr = "85% لوڈ سے اوپر چلانے سے پہلے کولنگ فین اور او ٹی آئی / ڈبلیو ٹی آئی درجہ حرارت ضرور مانیٹر کریں۔",
            keySpecs = listOf("Preferred MVA" to "10, 20, 31.5, 40, 50, 63+", "132kV @ 40MVA" to "175.0 A HV / 2099 A LV (11kV)", "Cooling" to "ONAN / ONAF / OFAF"),
            diagramType = DiagramType.POWER_TRANSFORMER
        )
    )
}
