package com.example.data.content

import com.example.data.model.McqQuestion
import com.example.data.model.McqTopic
import kotlin.math.acos
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.math.tan

object McqBankCatalog {

    val allQuestions: List<McqQuestion> by lazy {
        val list = mutableListOf<McqQuestion>()
        var nextId = 1

        fun add(
            topic: McqTopic,
            tag: String,
            qEn: String,
            qUr: String,
            optEn: List<String>,
            optUr: List<String>,
            correct: Int,
            expEn: String,
            expUr: String
        ) {
            list += McqQuestion(nextId++, topic, tag, qEn, qUr, optEn, optUr, correct, expEn, expUr)
        }

        // ---- HANDCRAFTED CORE CONCEPTUAL BANK (Bilingual EN + UR) ----
        val core = listOf(
            // TRANSFORMERS
            arrayOf(McqTopic.TRANSFORMER, "WAPDA / PPSC",
                "Which device protects an oil-immersed power transformer from incipient internal gas accumulation and sudden oil surge?",
                "آئل ٹرانسفارمر کو اندرونی گیس اور اچانک تیل کے بہاؤ کے فالٹ سے کون سا آلہ بچاتا ہے؟",
                listOf("Silica Gel Breather", "Buchholz Relay", "Lightning Arrester", "Wave Trap"),
                listOf("سلیکا جیل بریتھر", "بیکولز ریلے", "لائٹننگ اریسٹر", "ویو ٹریپ"), 1,
                "Buchholz relay sits in the sloped pipe between main tank and conservator: upper float gives gas alarm, lower flap trips on oil surge.",
                "بیکولز ریلے مین ٹینک اور کنزرویٹر کے درمیان پائپ پر لگتی ہے؛ اوپر والا فلوٹ الارم اور نچلا فلوٹ ٹرپ دیتا ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "NTS / OTS",
                "Why is a transformer core made of thin laminated CRGO silicon steel sheets?",
                "ٹرانسفارمر کا کور باریک لیمینیٹڈ سلیکون اسٹیل کی پتریوں سے کیوں بنایا جاتا ہے؟",
                listOf("To increase weight", "To reduce eddy current and hysteresis losses", "To raise winding resistance", "To eliminate oil"),
                listOf("وزن بڑھانے کے لیے", "ایڈی کرنٹ اور ہیسٹیرسس لاس کم کرنے کے لیے", "وائنڈنگ مزاحمت بڑھانے کے لیے", "تیل ختم کرنے کے لیے"), 1,
                "Laminations break eddy-current paths while silicon steel/CRGO reduces hysteresis loss.",
                "لیمیشن ایڈی کرنٹ لاس کم کرتی ہے اور سلیکون اسٹیل ہیسٹیرسس لاس کم کرتا ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "PPSC",
                "In a concentric core-type power transformer, why is the LV winding placed closer to the core than the HV winding?",
                "پاور ٹرانسفارمر میں ایل وی (LV) وائنڈنگ کور کے قریب اور ایچ وی (HV) باہر کیوں رکھی جاتی ہے؟",
                listOf("Higher cooling fan noise", "Easier and cheaper insulation against the grounded core", "To increase flux leakage", "For heavier tap changer"),
                listOf("پنکھے کی آواز کے لیے", "کور سے انسولیشن آسان اور سستی پڑتی ہے", "فلکس لیکیج بڑھانے کے لیے", "ٹیپ چینجر بھاری کرنے کے لیے"), 1,
                "Placing LV next to the grounded core reduces required insulation clearance and thickness.",
                "کم وولٹیج وائنڈنگ کور کے قریب رکھنے سے انسولیشن کا خرچ اور فاصلہ کم ہوتا ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "WAPDA",
                "What does ONAN mean in transformer cooling classification?",
                "ٹرانسفارمر کولنگ میں ONAN کا کیا مطلب ہے؟",
                listOf("Oil Natural Air Natural", "Oil Neutral Air Null", "Oil Normal Air Normal", "Outer Node Air Natural"),
                listOf("آئل نیچرل ایئر نیچرل", "آئل نیوٹرل ایئر نل", "آئل نارمل ایئر نارمل", "آؤٹر نوڈ ایئر نیچرل"), 0,
                "ONAN uses natural thermosyphon oil circulation and natural ambient air convection across radiators.",
                "ONAN میں تیل اور ہوا دونوں قدرتی طریقے سے گرمی خارج کرتے ہیں۔"),
            arrayOf(McqTopic.TRANSFORMER, "NTS",
                "Which component prevents moisture in ambient air from entering the transformer conservator tank?",
                "کنزرویٹر ٹینک میں باہر کی ہوا سے نمی جانے سے کون سا حصہ روکتا ہے؟",
                listOf("Buchholz Relay", "Silica Gel Breather", "PRD", "Radiator"),
                listOf("بیکولز ریلے", "سلیکا جیل بریتھر", "پی آر ڈی", "ریڈی ایٹر"), 1,
                "Dry silica gel crystals adsorb moisture from air drawn in as cooling oil contracts.",
                "سلیکا جیل بریتھر اندر جانے والی ہوا کی نمی جذب کر لیتا ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "PPSC",
                "What is the phase displacement between HV and LV line voltages in a YNd11 transformer?",
                "YNd11 ٹرانسفارمر میں HV اور LV لائن وولٹیج کے درمیان فیز اینگل کتنا ہوتا ہے؟",
                listOf("0°", "180°", "30° leading (330° lagging)", "90°"),
                listOf("0 ڈگری", "180 ڈگری", "30 ڈگری لیڈنگ (330 ڈگری لیگنگ)", "90 ڈگری"), 2,
                "Clock number 11 corresponds to 11 × 30° = 330° lagging (i.e., LV leads HV by 30°).",
                "کلاک نمبر 11 کا مطلب LV وولٹیج، HV سے 30 ڈگری لیڈ (330 ڈگری لیگ) کرتا ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "WAPDA",
                "What is the purpose of transition resistors inside an On-Load Tap Changer (OLTC)?",
                "او ایل ٹی سی میں ٹرانزیشن ریزسٹرز کا کیا کام ہے؟",
                listOf("Heat the oil", "Limit circulating current while bridging adjacent taps without interruption", "Replace silica gel", "Measure winding temp"),
                listOf("تیل گرم کرنا", "بغیر سپلائی کاٹے دو ٹیپس کے درمیان کرنٹ محدود رکھنا", "سلیکا جیل بدلنا", "درجہ حرارت ناپنا"), 1,
                "Transition resistors briefly bridge adjacent taps to maintain load continuity without dead shorting turns.",
                "یہ لوڈ بند کیے بغیر ٹیپ بدلتے وقت دو ٹیپس کے درمیانی کرنٹ کو محدود رکھتے ہیں۔"),
            arrayOf(McqTopic.TRANSFORMER, "OTS",
                "Which transformer test directly detects mechanical winding deformation or axial displacement after a fault?",
                "بڑے شارٹ سرکٹ کے بعد وائنڈنگ کے ٹیڑھا یا کھسکنے کا پتا کون سا ٹیسٹ لگاتا ہے؟",
                listOf("Oil Acidity", "SFRA (Sweep Frequency Response Analysis)", "Silica Gel Check", "MOG Test"),
                listOf("آئل ایسیڈیٹی", "ایس ایف آر اے (SFRA)", "سلیکا جیل چیک", "ایم او جی ٹیسٹ"), 1,
                "SFRA sweeps 20 Hz–2 MHz and compares the frequency fingerprint against factory baseline.",
                "SFRA ٹیسٹ 20Hz سے 2MHz گراف کے ذریعے وائنڈنگ کی مکینیکل ساخت چیک کرتا ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "IEEE",
                "What is the Polarization Index (PI) formula used in insulation diagnostics?",
                "انسولیشن ٹیسٹنگ میں پولرائزیشن انڈیکس (PI) کا صحیح فارمولا کیا ہے؟",
                listOf("IR_1min / IR_10min", "IR_10min / IR_1min", "IR_60s / IR_10s", "IR_30s × IR_60s"),
                listOf("IR_1min / IR_10min", "IR_10min / IR_1min", "IR_60s / IR_10s", "IR_30s × IR_60s"), 1,
                "PI compares 10-minute insulation resistance divided by 1-minute insulation resistance.",
                "PI برابر ہے 10 منٹ کی ریڈنگ تقسیم 1 منٹ کی ریڈنگ۔"),
            arrayOf(McqTopic.TRANSFORMER, "IEC",
                "Which oil test measures dissolved water content in parts per million (ppm)?",
                "ٹرانسفارمر آئل میں پانی کی مقدار (ppm) کس ٹیسٹ سے ناپی جاتی ہے؟",
                listOf("Karl Fischer Moisture Test", "TTR Test", "Vector Group", "Magnetic Balance"),
                listOf("کارل فشر نمی ٹیسٹ", "ٹی ٹی آر ٹیسٹ", "ویکٹر گروپ", "میگنیٹک بیلنس"), 0,
                "Karl Fischer coulometric titration quantifies trace water in insulating oil accurately in mg/kg (ppm).",
                "کارل فشر ٹیسٹ سے تیل میں حل شدہ پانی کی مقدار درست ppm میں معلوم ہوتی ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "NTS",
                "What does WTI measure using a CT-fed thermal image heater?",
                "ڈبلیو ٹی آئی (WTI) سی ٹی ہیٹر کی مدد سے کیا ناپتا ہے؟",
                listOf("Ambient air humidity", "Simulated hottest winding spot temperature", "Oil acidity", "Gas pressure"),
                listOf("ہوا کی نمی", "وائنڈنگ کے سب سے گرم حصے کا درجہ حرارت", "تیل کی تیزابیت", "گیس کا دباؤ"), 1,
                "WTI combines top-oil temperature with a heater proportional to load current to replicate winding hotspot heat.",
                "WTI تیل کی گرمی اور لوڈ کرنٹ کے تناسب سے وائنڈنگ کی اصل گرمی کا اندازہ لگاتا ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "WAPDA",
                "According to IEC 60076-1, what is the standard tolerance for Transformer Turns Ratio (TTR) deviation?",
                "IEC 60076-1 کے مطابق ٹرانسفارمر ٹرنز ریشو (TTR) میں زیادہ سے زیادہ کتنی چھوٹ قبول ہے؟",
                listOf("±5.0%", "±2.5%", "±0.5%", "±10.0%"),
                listOf("±5.0%", "±2.5%", "±0.5%", "±10.0%"), 2,
                "IEC 60076-1 specifies ±0.5% tolerance on the voltage ratio relative to nameplate.",
                "معیار کے مطابق ٹرنز ریشو میں ±0.5% سے زیادہ فرق نہیں ہونا چاہیے۔"),
            arrayOf(McqTopic.TRANSFORMER, "PPSC",
                "Why is a Pressure Relief Device (PRD) installed on top of a power transformer main tank?",
                "پاور ٹرانسفارمر کے مین ٹینک پر پی آر ڈی (PRD) کیوں لگایا جاتا ہے؟",
                listOf("To add oil", "To vent sudden internal overpressure and prevent tank rupture", "To step up voltage", "To measure PF"),
                listOf("تیل ڈالنے کے لیے", "اچانک اندرونی دباؤ نکال کر ٹینک کو پھٹنے سے بچانے کے لیے", "وولٹیج بڑھانے کے لیے", "پاور فیکٹر ناپنے کے لیے"), 1,
                "PRD pops open within milliseconds on extreme internal pressure spikes and triggers lockout tripping.",
                "PRD خطرناک دباؤ پر فوراً کھل کر ٹینک کو پھٹنے سے بچاتی ہے اور ٹرپنگ کروا دیتی ہے۔"),
            arrayOf(McqTopic.TRANSFORMER, "WAPDA",
                "What happens if two transformers with DIFFERENT vector groups (e.g., YNd11 and YNd1) are paralleled?",
                "اگر مختلف ویکٹر گروپ کے دو ٹرانسفارمر متوازی چلائے جائیں تو کیا ہوگا؟",
                listOf("Efficiency doubles", "Severe circulating short-circuit current flows", "Noise stops", "PF becomes 1.0"),
                listOf("کارکردگی دگنی ہوگی", "شدید سرکولیٹنگ شارٹ سرکٹ کرنٹ بہے گا", "آواز بند ہوگی", "پاور فیکٹر 1.0 ہوگا"), 1,
                "Mismatched vector phase displacement produces huge voltage difference across secondary terminals causing catastrophic faults.",
                "مختلف ویکٹر گروپ کی وجہ سے شدید فیز فرق اور خطرناک شارٹ سرکٹ پیدا ہوتا ہے۔"),
            // SWITCHYARD & EQUIPMENT
            arrayOf(McqTopic.SWITCHYARD, "WAPDA / PPSC",
                "Which switchyard device provides a visible air break and must NEVER be operated under load?",
                "کون سا سوئچ یارڈ آلہ صرف آف لوڈ کھولی اور بند کی جا سکتی ہے اور واضح گیپ دکھاتا ہے؟",
                listOf("SF6 Circuit Breaker", "Isolator (Disconnector)", "VCB", "Wave Trap"),
                listOf("ایس ایف 6 بریکر", "آئسولیٹر (ڈسکنیکٹر)", "وی سی بی", "ویو ٹریپ"), 1,
                "Isolators have no arc-extinction chamber; opening under load creates lethal open-air arcs.",
                "آئسولیٹر میں آرک بجھانے کا انتظام نہیں ہوتا، اسے صرف بریکر کھلنے کے بعد ہی چلائیں۔"),
            arrayOf(McqTopic.SWITCHYARD, "NTS",
                "Why is crushed stone gravel spread 100–150 mm thick across an outdoor switchyard floor?",
                "آؤٹ ڈور سوئچ یارڈ میں بجری (گریول) کی تہہ کیوں بچھائی جاتی ہے؟",
                listOf("For decoration only", "Increases surface resistivity to reduce step & touch potentials", "To lower ground conductivity to zero", "To reflect sunlight"),
                listOf("صرف خوبصورتی کے لیے", "اسٹیپ اور ٹچ پوٹینشل کم کرنے کے لیے", "ارتھنگ روکنے کے لیے", "دھوپ کم کرنے کے لیے"), 1,
                "Dry crushed rock adds high-resistance surface insulation under workers' feet and helps drain oil/rain.",
                "بجری قدموں تلے مزاحمت بڑھا کر ارتھ فالٹ کے خطرے کو کم کرتی ہے اور بارش کا پانی نکالتی ہے۔"),
            arrayOf(McqTopic.SWITCHYARD, "OTS",
                "What is the primary purpose of a Wave Trap (Line Trap) on a 132kV/220kV incoming line?",
                "132kV/220kV ان کمنگ لائن پر ویو ٹریپ کا بنیادی کام کیا ہے؟",
                listOf("Block 50 Hz current", "Block kHz PLCC carrier signals from entering the busbar", "Step down voltage", "Cool transformer oil"),
                listOf("50 ہرٹز بجلی روکنا", "کمیونیکیشن سگنلز کو بس بار میں جانے سے روکنا", "وولٹیج کم کرنا", "تیل ٹھنڈا کرنا"), 1,
                "Tuned LC coil passes 50 Hz freely while blocking 50–500 kHz PLCC carrier signals into CVT coupling path.",
                "یہ 50Hz بجلی کو گزرنے دیتا ہے اور ہائی فریکوئنسی پی ایل سی سی سگنل کو روک کر سی وی ٹی کی طرف موڑتا ہے۔"),
            arrayOf(McqTopic.SWITCHYARD, "PPSC",
                "Which material is used inside modern gapless station-class Lightning Arresters?",
                "جدید لائٹننگ اریسٹر میں کون سا نان لینیئر میٹریل استعمال ہوتا ہے؟",
                listOf("Carbon steel", "Zinc Oxide (ZnO)", "Pure copper", "Aluminum foil"),
                listOf("کاربن اسٹیل", "زنک آکسائیڈ (ZnO)", "خالص تانبہ", "ایلومینیم فوائل"), 1,
                "ZnO varistor discs block normal power voltage yet conduct lightning surges safely to ground immediately.",
                "ZnO ڈسکس عام وولٹیج پر انسولیٹر اور سرج کے وقت فوراً کنڈکٹر بن جاتی ہیں۔"),
            arrayOf(McqTopic.SWITCHYARD, "WAPDA",
                "Which busbar scheme allows maintenance on any circuit breaker without shutting down its feeder on a 132kV station?",
                "132kV گرڈ اسٹیشن پر سپلائی بند کیے بغیر بریکر کی مرمت کس بس بار اسکیم میں ممکن ہے؟",
                listOf("Single Bus only", "Main & Transfer Bus", "No busbar", "Radial Fuse"),
                listOf("صرف سنگل بس", "مین اینڈ ٹرانسفر بس", "بغیر بس بار", "ریڈیل فیوز"), 1,
                "The Bus Coupler energizes the Transfer Bus so the feeder shifts onto the coupler CB while its own CB is isolated.",
                "بس کپلر کے ذریعے ٹرانسفر بس پر لوڈ منتقل کر کے متعلقہ بریکر کو بغیر بندش کے مرمت پر لیا جا سکتا ہے۔"),
            arrayOf(McqTopic.SWITCHYARD, "EHV",
                "Why are quad bundled conductors used on 500kV transmission lines and busbars?",
                "500kV ٹرانسمیشن لائنوں پر بنڈل کنڈکٹرز کیوں استعمال کیے جاتے ہیں؟",
                listOf("To lower mechanical strength", "To reduce corona discharge, radio interference & line reactance", "To raise resistance", "For decoration"),
                listOf("طاقت کم کرنے کے لیے", "کورونا لاس، ریڈیو شور اور ری ایکٹنس کم کرنے کے لیے", "مزاحمت بڑھانے کے لیے", "صرف شکل کے لیے"), 1,
                "Bundling increases effective geometric mean radius (GMR), reducing surface electric field gradient and corona.",
                "بنڈل کنڈکٹر سے کورونا نقصان اور لائن کی ری ایکٹنس کم ہوتی ہے۔"),
            arrayOf(McqTopic.SWITCHYARD, "500kV",
                "What busbar arrangement is standard in 500kV extra-high-voltage grid stations?",
                "500 کے وی ای ایچ وی گرڈ اسٹیشنوں میں عام طور پر کون سی اسکیم استعمال ہوتی ہے؟",
                listOf("Single Bus", "One-and-a-Half Breaker Scheme", "Fuse Switch", "No Switchgear"),
                listOf("سنگل بس", "ڈیڑھ بریکر اسکیم (1.5 Breaker)", "فیوز سوئچ", "بغیر سوئچ گیئر"), 1,
                "The 1.5 breaker scheme uses 3 breakers per 2 circuits, offering extreme reliability and uninterrupted maintenance.",
                "ڈیڑھ بریکر اسکیم میں ہر دو لائنوں پر تین بریکر لگائے جاتے ہیں جو زیادہ سے زیادہ بھروسہ دیتے ہیں۔"),
            // CT / PT / CVT
            arrayOf(McqTopic.CT_PT, "CRITICAL / WAPDA",
                "Why must the secondary winding of an energized Current Transformer (CT) NEVER be left open-circuited?",
                "چلتے ہوئے سی ٹی (CT) کی سیکنڈری کبھی کھلی (اوپن) کیوں نہیں چھوڑنی چاہیے؟",
                listOf("It discharges the battery", "Induces dangerously high voltage & core overheating risking explosion", "Lowers grid frequency", "Nothing happens"),
                listOf("بیٹری ختم ہوتی ہے", "انتہائی خطرناک ہائی وولٹیج بننے اور سی ٹی پھٹنے کا خطرہ ہوتا ہے", "فریکوئنسی گرتی ہے", "کچھ نہیں ہوتا"), 1,
                "With no secondary demagnetizing flux, full primary current magnetizes the core deeply creating lethal kV peaks.",
                "سیکنڈری کھلنے پر کور انتہائی سیچوریٹ ہو کر ہزاروں وولٹ پیدا کر دیتا ہے جو جان لیوا اور تباہ کن ہے۔"),
            arrayOf(McqTopic.CT_PT, "NTS",
                "What is the standard rated secondary line-to-line voltage of a substation PT / CVT?",
                "گرڈ اسٹیشن کے پی ٹی یا سی وی ٹی کی معیاری سیکنڈری لائن ٹو لائن وولٹیج کیا ہوتی ہے؟",
                listOf("24 V", "110 V", "400 V", "1100 V"),
                listOf("24 وولٹ", "110 وولٹ", "400 وولٹ", "1100 وولٹ"), 1,
                "Standard metering/protection secondary voltage is 110 V line-to-line (63.5 V line-to-neutral).",
                "پی ٹی اور سی وی ٹی کا معیاری سیکنڈری وولٹیج 110V لائن ٹو لائن (63.5V فیز ٹو نیوٹرل) ہے۔"),
            arrayOf(McqTopic.CT_PT, "PPSC",
                "What happens if the secondary terminals of a Potential Transformer (PT) are accidentally short-circuited?",
                "اگر پی ٹی (PT) کی سیکنڈری غلطی سے شارٹ ہو جائے تو کیا ہوگا؟",
                listOf("Voltage drops cleanly", "Heavy fault current burns PT winding / trips fuse or MCB", "Improves PF", "Reduces core loss"),
                listOf("وولٹیج محفوظ رہتا ہے", "شدید کرنٹ سے وائنڈنگ جل جاتی ہے یا فیوز اڑ جاتا ہے", "پاور فیکٹر بڑھتا ہے", "لاس کم ہوتا ہے"), 1,
                "Never short a PT secondary; protect PT secondary with fast MCB/fuses.",
                "پی ٹی کی سیکنڈری کو کبھی شارٹ نہ کریں ورنہ شدید کرنٹ سے وائنڈنگ جل سکتی ہے۔"),
            arrayOf(McqTopic.CT_PT, "WAPDA",
                "How is a Current Transformer (CT) connected to the high-voltage power line?",
                "کرنٹ ٹرانسفارمر (سی ٹی) کو ہائی وولٹیج لائن کے ساتھ کیسے جوڑا جاتا ہے؟",
                listOf("In parallel", "In series", "Across earth mat only", "Not connected"),
                listOf("متوازی (پیرالل)", "سیریز میں", "صرف ارتھ پر", "کوئی تعلق نہیں"), 1,
                "CTs carry line current in series; PTs measure line voltage in parallel.",
                "سی ٹی لائن کے سیریز میں اور پی ٹی متوازی (پیرالل) جوڑا جاتا ہے۔"),
            arrayOf(McqTopic.CT_PT, "OTS",
                "Which CT accuracy class is commonly specified for high-precision energy billing metering?",
                "درست انرجی میٹرنگ بلنگ کے لیے عموماً کون سی سی ٹی کلاس استعمال ہوتی ہے؟",
                listOf("5P20", "0.2 or 0.2S", "10P10", "IP65"),
                listOf("5P20", "0.2 یا 0.2S", "10P10", "IP65"), 1,
                "0.2 / 0.2S classes ensure tight metering accuracy, while 5P20 / PX classes are built for protection relays.",
                "میٹرنگ کے لیے 0.2 یا 0.2S اور پروٹیکشن ریلے کے لیے 5P20 یا PX کلاس استعمال ہوتی ہے۔"),
            arrayOf(McqTopic.CT_PT, "EHV",
                "At how many points should a CT secondary star point normally be grounded?",
                "سی ٹی سیکنڈری سرکٹ کو عام طور پر کتنے مقامات پر ارتھ کرنا چاہیے؟",
                listOf("Never grounded", "At ONE single point only", "At every panel and yard box", "Five points"),
                listOf("کبھی نہیں", "صرف ایک ہی مقام پر", "ہر پینل میں", "پانچ مقامات پر"), 1,
                "Single-point earthing prevents circulating earth-loop currents and maloperation of differential/EF relays.",
                "ایک سے زیادہ ارتھنگ کرنے سے غلط کرنٹ بہہ کر ریلے کو بے وقت ٹرپ کرا سکتا ہے۔"),
            // SF6 & CIRCUIT BREAKERS
            arrayOf(McqTopic.CIRCUIT_BREAKER, "WAPDA",
                "What happens when SF6 gas pressure in a 132kV circuit breaker drops to Stage-2 (Critical Low)?",
                "SF6 بریکر میں گیس کا دباؤ اسٹیج-2 (انتہائی کم) ہونے پر کیا ہوتا ہے؟",
                listOf("Fans speed up", "Trip and close circuits lock out to prevent failed arc interruption", "Auto-reclose activates", "OLTC steps up"),
                listOf("پنکھے تیز چلتے ہیں", "بریکر کا ٹرپ اور کلوز سرکٹ لاک آؤٹ ہو جاتا ہے", "آٹو ری کلوز چلتا ہے", "او ایل ٹی سی چلتا ہے"), 1,
                "Stage-1 gives Low Gas Alarm; Stage-2 inhibits operation because low SF6 density cannot extinguish full fault arcs safely.",
                "اسٹیج-1 پر الارم اور اسٹیج-2 پر لاک آؤٹ ہو جاتا ہے کیونکہ کم گیس میں بریکر پھٹ سکتا ہے۔"),
            arrayOf(McqTopic.CIRCUIT_BREAKER, "NTS",
                "Which circuit breaker type is standard for indoor 11kV substation switchgear panels?",
                "11kV انڈور گرڈ اسٹیشن پینلز میں عام طور پر کون سا بریکر استعمال ہوتا ہے؟",
                listOf("Air Blast", "Vacuum Circuit Breaker (VCB)", "Bulk Oil CB", "Knife Switch"),
                listOf("ایئر بلاسٹ", "ویکیوم سرکٹ بریکر (VCB)", "بلک آئل بریکر", "نائف سوئچ"), 1,
                "VCBs offer compact size, minimal fire hazard, and long electrical life at 11kV–33kV.",
                "11kV سے 33kV انڈور پینلز میں VCB سب سے زیادہ محفوظ اور پائیدار ہے۔"),
            arrayOf(McqTopic.CIRCUIT_BREAKER, "PPSC",
                "Which test measures micro-ohm drop across closed circuit breaker main contacts?",
                "سرکٹ بریکر کے بند کانٹیکٹس کی مزاحمت کس ٹیسٹ سے ناپی جاتی ہے؟",
                listOf("Contact Resistance Test (CRM)", "BDV Test", "Hydrometer Test", "Vector Group"),
                listOf("کانٹیکٹ ریزسٹنس ٹیسٹ (CRM)", "بی ڈی وی ٹیسٹ", "ہائیڈرو میٹر", "ویکٹر گروپ"), 0,
                "CRM injects typically 100 A DC across closed poles to identify pitted, oxidized, or loose contacts.",
                "CRM ٹیسٹ میں 100A ڈی سی دے کر مائیکرو اوہم میں کانٹیکٹس کی صحت جانچی جاتی ہے۔"),
            arrayOf(McqTopic.CIRCUIT_BREAKER, "IEC",
                "Why is an SF6 density monitor used instead of a simple Bourdon pressure gauge for alarm/lockout?",
                "SF6 بریکر میں عام پریشر گیج کے بجائے ڈینسٹی مانیٹر کیوں استعمال کیا جاتا ہے؟",
                listOf("Lower cost", "Gas pressure varies with temperature, whereas dielectric strength tracks true mass density", "Color coding", "Measures DC volts"),
                listOf("سستا ہوتا ہے", "درجہ حرارت سے پریشر بدلتا ہے لیکن اصل انسولیشن گیس ڈینسٹی پر منحصر ہے", "رنگ کی وجہ سے", "ڈی سی ناپنے کے لیے"), 1,
                "Temperature-compensated density switches avoid false low-gas trips on cold winter nights.",
                "ڈینسٹی مانیٹر سردی یا گرمی کے اثر کے بغیر گیس کے اصل وزن اور مقدار کو مانیٹر کرتا ہے۔"),
            arrayOf(McqTopic.CIRCUIT_BREAKER, "WAPDA",
                "What does the Pole Discrepancy relay guard against in independent-pole EHV circuit breakers?",
                "پول ڈسکریپینسی ریلے کس خرابی سے بچاتی ہے؟",
                listOf("Transformer oil leak", "One or two phases remaining stuck closed/open while others switched", "High battery SG", "Low ambient air"),
                listOf("تیل لیک", "ایک یا دو فیز کے باقی فیزز کے خلاف اٹک جانے سے", "زیادہ ایس جی", "کم ہوا"), 1,
                "If poles disagree beyond ~2–3 seconds, Pole Discrepancy trips all three poles simultaneously.",
                "اگر ایک پول کھلا اور دوسرا بند رہ جائے تو یہ ریلے تینوں پولز کو ٹرپ کر دیتی ہے۔"),
            // BATTERY & DC
            arrayOf(McqTopic.BATTERY_DC, "WAPDA",
                "Which explosive gas is released from lead-acid station batteries during boost/equalizing charging?",
                "بیٹری چارجنگ کے دوران کون سی دھماکہ خیز گیس خارج ہوتی ہے؟",
                listOf("SF6", "Hydrogen (H₂)", "Nitrogen (N₂)", "Helium"),
                listOf("ایس ایف 6", "ہائیڈروجن (H₂)", "نائٹروجن", "ہیلیم"), 1,
                "Always keep battery room exhaust fans ON and eliminate sparks, flames, and smoking.",
                "بیٹری روم میں ایگزاسٹ فین چالو رکھنا اور چنگاری/آگ سے دور رکھنا لازمی ہے۔"),
            arrayOf(McqTopic.BATTERY_DC, "NTS",
                "Which instrument measures electrolyte Specific Gravity of flooded lead-acid battery cells?",
                "لیڈ ایسڈ بیٹری کے تیزاب کی اسپیسیفک گریویٹی کس آلے سے ناپی جاتی ہے؟",
                listOf("Megger", "Hydrometer", "Tachometer", "Pyrometer"),
                listOf("میگر", "ہائیڈرو میٹر", "ٹیکومیٹر", "پائرومیٹر"), 1,
                "A hydrometer measures density relative to pure water; always apply temperature correction and check OEM limits.",
                "ہائیڈرو میٹر سے تیزاب کا گاڑھاپن ناپا جاتا ہے اور درجہ حرارت کے مطابق درستگی کی جاتی ہے۔"),
            arrayOf(McqTopic.BATTERY_DC, "OTS",
                "What liquid should be used to top up low electrolyte level in a healthy lead-acid battery cell?",
                "بیٹری سیل میں پانی کم ہونے پر کیا شامل کرنا چاہیے؟",
                listOf("Tap water", "Distilled / Demineralized water", "Salt water", "Transformer oil"),
                listOf("نل کا پانی", "ڈسٹلڈ / ڈی منرلائزڈ پانی", "نمکین پانی", "ٹرانسفارمر آئل"), 1,
                "Only pure distilled/demineralized water replaces evaporation loss; tap minerals poison battery plates.",
                "صرف صاف ڈسٹلڈ یا ڈی منرلائزڈ پانی ڈالیں؛ عام پانی سے پلیٹیں خراب ہو جاتی ہیں۔"),
            arrayOf(McqTopic.BATTERY_DC, "PPSC",
                "Which charging mode keeps a station battery bank continuously topped up while powering steady DC loads?",
                "بیٹری بینک کو عام حالت میں مسلسل چارج رکھنے کے لیے کون سا موڈ استعمال ہوتا ہے؟",
                listOf("Float Charging", "Short Circuit Mode", "AC Bypass", "Deep Discharge"),
                listOf("فلوٹ چارجنگ", "شارٹ سرکٹ موڈ", "اے سی بائی پاس", "ڈیپ ڈسچارج"), 0,
                "Float charging supplies standing DC load plus tiny trickle compensating self-discharge.",
                "فلوٹ موڈ بیٹری کی چارجنگ برقرار رکھتا ہے اور اسٹیشن کا مستقل ڈی سی لوڈ بھی چلاتا ہے۔"),
            arrayOf(McqTopic.BATTERY_DC, "IEEE",
                "Why is a single DC Earth Fault alarm in a substation considered urgent even though nothing trips immediately?",
                "ڈی سی ارتھ فالٹ الارم کو فوری سنجیدہ کیوں لیا جاتا ہے؟",
                listOf("It reduces solar input", "A SECOND DC earth fault can cause unwanted CB tripping or prevent tripping", "It overcharges silica gel", "It boosts PF"),
                listOf("سولر کم ہوتا ہے", "دوسرا ارتھ فالٹ آنے پر بریکر غلط ٹرپ یا ناکام ہو سکتا ہے", "سلیکا جیل بھرتی ہے", "پی ایف بڑھتا ہے"), 1,
                "Substations run ungrounded DC buses so one ground warns operators before a second ground completes a trip loop.",
                "ڈی سی سسٹم ان گراؤنڈ ہوتا ہے اس لیے دوسرا ارتھ فالٹ ٹرپ کوائل کو شارٹ یا بائی پاس کر سکتا ہے۔"),
            arrayOf(McqTopic.BATTERY_DC, "WAPDA",
                "Which device inside a Battery Charger converts 3-phase AC supply into controlled DC?",
                "بیٹری چارجر کے اندر اے سی کو ڈی سی میں کون تبدیل کرتا ہے؟",
                listOf("Wave Trap", "Rectifier (Diode / Thyristor SCR Bridge)", "Capacitor Bank", "PT"),
                listOf("ویو ٹریپ", "ریکٹیفائر (ڈائیوڈ / تھائیرسٹر برج)", "کیپیسٹر بینک", "پی ٹی"), 1,
                "Six-pulse SCR thyristor bridges provide smooth regulated DC output for float/boost modes.",
                "ریکٹیفائر برج اے سی سپلائی کو منظم ڈی سی وولٹیج میں تبدیل کرتا ہے۔"),
            // PROTECTION RELAYS
            arrayOf(McqTopic.PROTECTION, "ANSI / WAPDA",
                "What protection function is represented by ANSI device code 87?",
                "ANSI کوڈ 87 کس پروٹیکشن ریلے کو ظاہر کرتا ہے؟",
                listOf("Overfrequency", "Differential Protection", "Undervoltage", "Auto-Reclose"),
                listOf("اوور فریکوئنسی", "ڈیفرینشل پروٹیکشن", "انڈر وولٹیج", "آٹو ری کلوز"), 1,
                "87T = Transformer Differential, 87B = Busbar Differential, 87L = Line Differential.",
                "87 ڈیفرینشل پروٹیکشن ہے جو اندر آنے اور باہر جانے والے کرنٹ کا موازنہ کرتی ہے۔"),
            arrayOf(McqTopic.PROTECTION, "ANSI",
                "What ANSI device number denotes Distance (Impedance) protection on HV transmission lines?",
                "ٹرانسمیشن لائن کی ڈسٹینس پروٹیکشن کے لیے ANSI کوڈ کیا ہے؟",
                listOf("21", "51", "27", "86"),
                listOf("21", "51", "27", "86"), 0,
                "ANSI 21 measures fault impedance (Z = V/I) proportional to distance along the line.",
                "کوڈ 21 ڈسٹینس ریلے ہے جو وولٹیج اور کرنٹ سے فالٹ کا فاصلہ معلوم کرتی ہے۔"),
            arrayOf(McqTopic.PROTECTION, "ANSI",
                "What does ANSI code 50BF represent in a substation?",
                "گرڈ اسٹیشن میں ANSI کوڈ 50BF کا کیا مطلب ہے؟",
                listOf("Buchholz Fault", "Breaker Failure Protection (LBB)", "Battery Fuse", "Bus Frequency"),
                listOf("بیکولز فالٹ", "بریکر فیلئر پروٹیکشن (LBB)", "بیٹری فیوز", "بس فریکوئنسی"), 1,
                "If a faulty feeder CB fails to open after a trip command, 50BF trips adjacent busbar breakers to clear the fault.",
                "اگر فالٹ پر متعلقہ بریکر نہ کھلے تو 50BF ساتھ والے دیگر بریکر ٹرپ کر کے فالٹ ختم کرتی ہے۔"),
            arrayOf(McqTopic.PROTECTION, "ANSI",
                "What do ANSI codes 59 and 27 stand for respectively?",
                "ANSI کوڈ 59 اور 27 بالترتیب کس چیز کی نمائندگی کرتے ہیں؟",
                listOf("Overvoltage and Undervoltage", "Overcurrent and Earth Fault", "Overfreq and Underfreq", "Oil Temp and Winding Temp"),
                listOf("اوور وولٹیج اور انڈر وولٹیج", "اوور کرنٹ اور ارتھ فالٹ", "اوور اور انڈر فریکوئنسی", "آئل اور وائنڈنگ ٹمپریچر"), 0,
                "59 = Overvoltage, 27 = Undervoltage; 81O = Overfrequency, 81U = Underfrequency.",
                "59 اوور وولٹیج اور 27 انڈر وولٹیج ریلے کے لیے استعمال ہوتا ہے۔"),
            arrayOf(McqTopic.PROTECTION, "ANSI",
                "What is the role of Trip Circuit Supervision (TCS / 95) relay?",
                "ٹرپ سرکٹ سپرویژن (TCS) ریلے کا کیا کام ہے؟",
                listOf("Measure MVAR", "Continuously verify health of CB trip coil, DC supply & wiring", "Step down voltage", "Monitor SF6 purity"),
                listOf("MVAR ناپنا", "ٹرپ کوائل، ڈی سی سپلائی اور وائرنگ کی مسلسل نگرانی", "وولٹیج کم کرنا", "گیس پیورٹی ناپنا"), 1,
                "TCS raises an immediate alarm if a trip fuse blows, wire breaks, or coil opens.",
                "اگر ٹرپ کوائل خراب ہو یا ڈی سی فیوز اڑ جائے تو TCS فوراً الارم دے دیتی ہے۔"),
            arrayOf(McqTopic.PROTECTION, "WAPDA",
                "Which relay latches after tripping and requires manual reset before a transformer or bus can be re-energized?",
                "فالٹ پر ٹرپ کر کے دستی ری سیٹ تک دوبارہ بند ہونے سے کون سی ریلے روکتی ہے؟",
                listOf("Auto-Reclose (79)", "Master Trip Lockout Relay (86)", "Voltage Relay (27)", "Buchholz Alarm"),
                listOf("آٹو ری کلوز (79)", "لاک آؤٹ ریلے (86)", "وولٹیج ریلے (27)", "بیکولز الارم"), 1,
                "86 lockout ensures operators inspect the root fault cause prior to re-energizing critical equipment.",
                "لاک آؤٹ ریلے (86) فالٹ کی تحقیق مکمل ہونے تک دوبارہ سپلائی آن ہونے سے روکتی ہے۔"),
            arrayOf(McqTopic.PROTECTION, "NTS",
                "Which harmonic is commonly restrained inside transformer differential relays (87T) to prevent tripping during energization inrush?",
                "ٹرانسفارمر چارجنگ ان رش کرنٹ سے بچنے کے لیے 87T ریلے کون سا ہارمونک روکتی ہے؟",
                listOf("2nd harmonic", "11th harmonic", "0.5th harmonic", "DC only"),
                listOf("دوسرا ہارمونک", "گیارھواں ہارمونک", "0.5 ہارمونک", "صرف ڈی سی"), 0,
                "Magnetizing inrush waveforms contain high 2nd-harmonic content, which locks out false 87T trips.",
                "ان رش کرنٹ میں دوسرا ہارمونک زیادہ ہوتا ہے جس سے ریلے غلط ٹرپ نہیں ہوتی۔"),
            // EXAM PREP / GENERAL
            arrayOf(McqTopic.EXAM_PREP, "NTS / WAPDA",
                "What happens to power line I²R losses if power factor drops from 1.0 down to 0.5 at constant kW load and voltage?",
                "اگر مستقل kW لوڈ اور وولٹیج پر پاور فیکٹر 1.0 سے گر کر 0.5 ہو جائے تو لائن لاسز کا کیا ہوگا؟",
                listOf("Halves", "Doubles", "Becomes 4 times higher", "No change"),
                listOf("آدھے ہوں گے", "دگنے ہوں گے", "چار گنا بڑھ جائیں گے", "کوئی فرق نہیں"), 2,
                "Current doubles when PF halves (I ∝ 1/PF), so I²R losses increase by 2² = 4×.",
                "پاور فیکٹر آدھا ہونے سے کرنٹ دگنا اور لاسز (I²R) چار گنا بڑھ جاتے ہیں۔"),
            arrayOf(McqTopic.EXAM_PREP, "PPSC",
                "What is the power factor of a purely resistive load?",
                "خالص ریزسٹیو لوڈ کا پاور فیکٹر کتنا ہوتا ہے؟",
                listOf("0", "0.5 lagging", "1.0 (Unity)", "0.8 leading"),
                listOf("صفر", "0.5 لیگنگ", "1.0 (یونٹی)", "0.8 لیڈنگ"), 2,
                "Voltage and current are completely in phase (φ = 0°), so cos(0°) = 1.0.",
                "ریزسٹیو لوڈ میں وولٹیج اور کرنٹ ہم فیز ہوتے ہیں اس لیے cos(0°) = 1.0 ہوتا ہے۔"),
            arrayOf(McqTopic.EXAM_PREP, "WAPDA",
                "Which component in a 11kV substation capacitor bank protects against single-unit internal short-circuit imbalance?",
                "کیپیسٹر بینک میں کسی ایک یونٹ کی خرابی پر کون سی پروٹیکشن کام کرتی ہے؟",
                listOf("Neutral Unbalance Relay (60 / 59N)", "Buchholz", "WTI", "Wave Trap"),
                listOf("نیوٹرل ان بیلنس ریلے", "بیکولز", "ڈبلیو ٹی آئی", "ویو ٹریپ"), 0,
                "Failed capacitor elements unbalance bridge/star neutral voltage/current detected by relay 60/59N.",
                "کسی کیپیسٹر کین کے خراب ہونے پر نیوٹرل ان بیلنس ریلے بینک کو ٹرپ کرا دیتی ہے۔"),
            arrayOf(McqTopic.EXAM_PREP, "IEEE 80",
                "What is the voltage difference between a person's two feet (1 m apart) during an earth fault called?",
                "ارتھ فالٹ کے دوران انسان کے دونوں قدموں کے درمیانی وولٹیج فرق کو کیا کہتے ہیں؟",
                listOf("Line Voltage", "Step Potential", "Ripple Voltage", "Induced EM"),
                listOf("لائن وولٹیج", "اسٹیپ پوٹینشل", "رپل وولٹیج", "انڈیوسڈ"), 1,
                "Step potential acts foot-to-foot; Touch potential acts hand-to-foot against grounded steel frames.",
                "دونوں قدموں کے درمیان فرق کو اسٹیپ پوٹینشل اور ہاتھ و پاؤں کے درمیان فرق کو ٹچ پوٹینشل کہتے ہیں۔"),
            arrayOf(McqTopic.EXAM_PREP, "NTS",
                "Which standard defines the Digital Substation Ethernet GOOSE messaging protocol?",
                "جدید ڈیجیٹل گرڈ اسٹیشن میں GOOSE میسجنگ کس معیار کے تحت آتی ہے؟",
                listOf("IEC 61850", "IEC 60156", "ISO 9001", "IEEE 43"),
                listOf("IEC 61850", "IEC 60156", "ISO 9001", "IEEE 43"), 0,
                "IEC 61850 enables fiber-optic peer-to-peer GOOSE tripping and Sampled Values.",
                "IEC 61850 ڈیجیٹل سب اسٹیشن اور فائبر آپٹک کمیونیکیشن کا عالمی معیار ہے۔"),
            arrayOf(McqTopic.EXAM_PREP, "WAPDA",
                "What does Ferranti effect cause on a long lightly-loaded 500kV transmission line?",
                "لمبی اور کم لوڈ والی 500kV لائن پر فیرانٹی ایفیکٹ سے کیا ہوتا ہے؟",
                listOf("Receiving-end voltage rises above sending-end voltage", "Frequency hits zero", "Current drops to zero", "Transformer cools"),
                listOf("وصولی سرے پر وولٹیج بھیجنے والے سرے سے زیادہ ہو جاتا ہے", "فریکوئنسی صفر ہوتی ہے", "کرنٹ صفر ہوتا ہے", "ٹرانسفارمر ٹھنڈا ہوتا ہے"), 0,
                "Shunt line capacitance injects leading charging MVAR, lifted by Shunt Reactors.",
                "لائن کی کیپیسٹنس کی وجہ سے آخر میں وولٹیج بڑھ جاتا ہے جسے شنٹ ری ایکٹر سے کنٹرول کیا جاتا ہے۔"),
            arrayOf(McqTopic.EXAM_PREP, "PPSC",
                "Why is a neutral grounding resistor (NGR) often installed on 11kV/33kV transformer neutrals?",
                "11kV یا 33kV ٹرانسفارمر کے نیوٹرل پر این جی آر (NGR) کیوں لگایا جاتا ہے؟",
                listOf("To increase fault current", "To limit single-phase-to-earth fault current and reduce arc damage", "To boost frequency", "To eliminate CTs"),
                listOf("فالٹ کرنٹ بڑھانے کے لیے", "ارتھ فالٹ کرنٹ کو محدود رکھ کر نقصان کم کرنے کے لیے", "فریکوئنسی بڑھانے کے لیے", "سی ٹی ختم کرنے کے لیے"), 1,
                "NGR caps ground fault amps while keeping enough current for sensitive earth-fault relay pickup.",
                "این جی آر زمین پر جانے والے فالٹ کرنٹ کو محفوظ حد میں رکھتا ہے۔")
        )

        @Suppress("UNCHECKED_CAST")
        for (item in core) {
            add(
                topic = item[0] as McqTopic,
                tag = item[1] as String,
                qEn = item[2] as String,
                qUr = item[3] as String,
                optEn = item[4] as List<String>,
                optUr = item[5] as List<String>,
                correct = item[6] as Int,
                expEn = item[7] as String,
                expUr = item[8] as String
            )
        }

        // ---- 1. TRANSFORMER FULL-LOAD CURRENT (72 unique) ----
        val txPairs = listOf(
            11 to 10, 11 to 13, 11 to 20, 11 to 26, 11 to 31, 11 to 40,
            33 to 10, 33 to 16, 33 to 20, 33 to 31, 33 to 40, 33 to 50,
            66 to 20, 66 to 31, 66 to 40, 66 to 50, 66 to 63, 66 to 80,
            132 to 10, 132 to 13, 132 to 20, 132 to 26, 132 to 31, 132 to 40,
            132 to 50, 132 to 63, 132 to 80, 132 to 100, 132 to 160, 132 to 250,
            220 to 63, 220 to 80, 220 to 100, 220 to 160, 220 to 200, 220 to 250,
            220 to 315, 220 to 400, 220 to 450, 220 to 500, 220 to 600, 220 to 750,
            500 to 160, 500 to 200, 500 to 250, 500 to 315, 500 to 450, 500 to 500,
            500 to 600, 500 to 750, 500 to 900, 500 to 1000,
            132 to 15, 132 to 25, 132 to 35, 132 to 45, 132 to 75, 132 to 120,
            11 to 5, 11 to 8, 11 to 15, 11 to 25, 11 to 35, 11 to 50,
            33 to 5, 33 to 8, 33 to 15, 33 to 25, 33 to 35, 33 to 63, 33 to 80, 33 to 100
        )
        txPairs.forEachIndexed { idx, (kv, mva) ->
            val fl = (mva * 1000.0) / (sqrt(3.0) * kv)
            val ans = String.format("%.1f A", fl)
            val opts = listOf(
                ans,
                String.format("%.1f A", fl * 1.732),
                String.format("%.1f A", fl / 1.732),
                String.format("%.1f A", fl * 1.28)
            )
            val shift = idx % 4
            val rot = rotateOpts(opts, shift)
            add(
                McqTopic.TRANSFORMER, "CALC / WAPDA",
                "Calculate the approximate 3-phase full-load current of a $mva MVA transformer on its $kv kV winding.",
                "$mva ایم وی اے ٹرانسفارمر کا $kv کے وی سائیڈ پر فل لوڈ کرنٹ کیا ہوگا؟",
                rot.first, rot.first, rot.second,
                "I_FL = ($mva × 1000) ÷ (√3 × $kv) = $ans.",
                "فارمولا: I_FL = ($mva × 1000) ÷ (1.732 × $kv) = $ans۔"
            )
        }

        // ---- 2. CT RATIO & SECONDARY CURRENT (64 unique) ----
        val ctRatios = listOf(200 to 5, 400 to 5, 600 to 5, 800 to 5, 1200 to 5, 1600 to 5, 800 to 1, 1200 to 1)
        val ctLoadsPct = listOf(25, 40, 50, 60, 75, 80, 90, 100)
        var ctIdx = 0
        for ((pri, sec) in ctRatios) {
            for (pct in ctLoadsPct) {
                val ip = pri * pct / 100
                val isec = ip.toDouble() * sec / pri
                val ans = String.format("%.2f A", isec)
                val opts = listOf(
                    ans,
                    String.format("%.2f A", isec * 2.0),
                    String.format("%.2f A", isec * 0.5),
                    String.format("%.2f A", isec + 1.25)
                )
                val rot = rotateOpts(opts, ctIdx++ % 4)
                add(
                    McqTopic.CT_PT, "CT CALC / NTS",
                    "A $pri/$sec A CT carries a primary line current of $ip A. What is the ideal secondary current?",
                    "اگر $pri/$sec سی ٹی میں پرائمری کرنٹ $ip ایمپیئر ہو تو سیکنڈری کرنٹ کتنا ہوگا؟",
                    rot.first, rot.first, rot.second,
                    "I_sec = $ip × ($sec / $pri) = $ans. Never open an energized CT secondary!",
                    "فارمولا: I_sec = $ip × ($sec / $pri) = $ans۔ چلتے ہوئے سی ٹی کی سیکنڈری کبھی اوپن نہ کریں۔"
                )
            }
        }

        // ---- 3. PT / CVT SECONDARY VOLTAGE (36 unique) ----
        val ptSpecs = listOf(
            11 to listOf(10.0, 10.5, 10.8, 11.0, 11.2, 11.5),
            33 to listOf(30.0, 31.5, 32.0, 33.0, 34.0, 35.0),
            66 to listOf(60.0, 63.0, 65.0, 66.0, 68.0, 70.0),
            132 to listOf(120.0, 125.0, 128.0, 132.0, 135.0, 138.0),
            220 to listOf(205.0, 210.0, 215.0, 220.0, 225.0, 230.0),
            500 to listOf(475.0, 485.0, 495.0, 500.0, 510.0, 520.0)
        )
        var ptIdx = 0
        for ((nomKv, measuredList) in ptSpecs) {
            for (measKv in measuredList) {
                val vs = (measKv / nomKv) * 110.0
                val ans = String.format("%.1f V", vs)
                val opts = listOf(
                    ans,
                    String.format("%.1f V", vs / sqrt(3.0)),
                    String.format("%.1f V", vs + 14.5),
                    String.format("%.1f V", vs * 0.85)
                )
                val rot = rotateOpts(opts, ptIdx++ % 4)
                add(
                    McqTopic.CT_PT, "PT CALC / PPSC",
                    "A $nomKv kV / 110 V PT measures a system voltage of $measKv kV (L-L). What is the secondary L-L voltage?",
                    "$nomKv kV / 110 V پی ٹی پر اگر وولٹیج $measKv kV ہو تو سیکنڈری وولٹیج کیا ہوگا؟",
                    rot.first, rot.first, rot.second,
                    "V_sec = ($measKv ÷ $nomKv) × 110 = $ans.",
                    "فارمولا: V_sec = ($measKv ÷ $nomKv) × 110 = $ans۔"
                )
            }
        }

        // ---- 4. THREE-PHASE POWER S, P, Q, PF (80 unique) ----
        val pVoltages = listOf(400, 11000, 33000, 132000)
        val pCurrents = listOf(100, 150, 200, 250, 300)
        val pFactors = listOf(0.75, 0.80, 0.85, 0.90)
        var pwIdx = 0
        for (v in pVoltages) {
            for (i in pCurrents) {
                for (pf in pFactors) {
                    val sKva = sqrt(3.0) * v * i / 1000.0
                    val pKw = sKva * pf
                    val askKw = pwIdx % 2 == 0
                    val ansStr = if (askKw) {
                        if (pKw >= 1000) String.format("%.2f MW", pKw / 1000.0) else String.format("%.1f kW", pKw)
                    } else {
                        if (sKva >= 1000) String.format("%.2f MVA", sKva / 1000.0) else String.format("%.1f kVA", sKva)
                    }
                    val opts = if (askKw) {
                        val base = if (pKw >= 1000) pKw / 1000.0 else pKw
                        val unit = if (pKw >= 1000) "MW" else "kW"
                        val fmt = if (pKw >= 1000) "%.2f" else "%.1f"
                        listOf(
                            String.format("$fmt $unit", base),
                            String.format("$fmt $unit", base / pf),
                            String.format("$fmt $unit", base / sqrt(3.0)),
                            String.format("$fmt $unit", base * 1.32)
                        )
                    } else {
                        val base = if (sKva >= 1000) sKva / 1000.0 else sKva
                        val unit = if (sKva >= 1000) "MVA" else "kVA"
                        val fmt = if (sKva >= 1000) "%.2f" else "%.1f"
                        listOf(
                            String.format("$fmt $unit", base),
                            String.format("$fmt $unit", base * pf),
                            String.format("$fmt $unit", base / sqrt(3.0)),
                            String.format("$fmt $unit", base * 1.414)
                        )
                    }
                    val vLabel = if (v >= 1000) "${v / 1000} kV" else "$v V"
                    val rot = rotateOpts(opts, pwIdx % 4)
                    if (askKw) {
                        add(
                            McqTopic.CALCULATIONS, "3-PH POWER / NTS",
                            "A balanced 3-phase load operates at $vLabel (L-L), $i A, PF = $pf. Find the Active Power P.",
                            "تھری فیز لوڈ $vLabel، $i ایمپیئر اور پاور فیکٹر $pf پر ایکٹیو پاور (P) کتنی ہوگی؟",
                            rot.first, rot.first, rot.second,
                            "P = √3 × V × I × PF / 1000 = $ansStr.",
                            "فارمولا: P = 1.732 × V × I × PF ÷ 1000 = $ansStr۔"
                        )
                    } else {
                        add(
                            McqTopic.CALCULATIONS, "3-PH POWER / WAPDA",
                            "A balanced 3-phase system runs at $vLabel (L-L) and $i A. Find the Apparent Power S.",
                            "$vLabel (لائن ٹو لائن) اور $i ایمپیئر پر تھری فیز اپیرنٹ پاور (S) معلوم کریں۔",
                            rot.first, rot.first, rot.second,
                            "S = √3 × V × I / 1000 = $ansStr.",
                            "فارمولا: S = 1.732 × V × I ÷ 1000 = $ansStr۔"
                        )
                    }
                    pwIdx++
                }
            }
        }

        // ---- 5. CAPACITOR BANK PF CORRECTION (60 unique) ----
        val capPowers = listOf(2, 4, 6, 8, 10, 12, 15, 18, 20, 25)
        val pfPairs = listOf(0.70 to 0.90, 0.72 to 0.92, 0.75 to 0.95, 0.78 to 0.95, 0.80 to 0.95, 0.80 to 0.98)
        var capIdx = 0
        for (mw in capPowers) {
            for ((pf1, pf2) in pfPairs) {
                val qc = mw * (tan(acos(pf1)) - tan(acos(pf2)))
                val ans = String.format("%.2f MVAR", qc)
                val opts = listOf(
                    ans,
                    String.format("%.2f MVAR", qc * 1.45),
                    String.format("%.2f MVAR", qc * 0.62),
                    String.format("%.2f MVAR", mw * (pf2 - pf1))
                )
                val rot = rotateOpts(opts, capIdx++ % 4)
                add(
                    McqTopic.CALCULATIONS, "CAPACITOR / PPSC",
                    "Find capacitor bank MVAR needed to improve a $mw MW load from PF $pf1 lagging to PF $pf2 lagging.",
                    "$mw میگا واٹ لوڈ کا پاور فیکٹر $pf1 سے بہتر کر کے $pf2 کرنے کے لیے کتنے MVAR کیپیسٹر درکار ہیں؟",
                    rot.first, rot.first, rot.second,
                    "Qc = P × (tan φ₁ − tan φ₂) = $mw × (${String.format("%.3f", tan(acos(pf1)))} − ${String.format("%.3f", tan(acos(pf2)))}) = $ans.",
                    "فارمولا: Qc = P × (tan φ₁ − tan φ₂) = $ans۔"
                )
            }
        }

        // ---- 6. BATTERY BANK & SG CALCULATIONS (60 unique) ----
        val cellCounts = listOf(24, 52, 54, 55, 56, 104, 108, 110, 112, 115)
        val floatVs = listOf(2.20, 2.23, 2.25)
        var batIdx = 0
        for (n in cellCounts) {
            for (vf in floatVs) {
                val totalV = n * vf
                val ans = String.format("%.1f V DC", totalV)
                val opts = listOf(
                    ans,
                    String.format("%.1f V DC", n * 2.0),
                    String.format("%.1f V DC", totalV + 12.5),
                    String.format("%.1f V DC", totalV - 10.0)
                )
                val rot = rotateOpts(opts, batIdx++ % 4)
                add(
                    McqTopic.BATTERY_DC, "BATTERY / WAPDA",
                    "A substation battery bank has $n lead-acid cells floated at $vf V/cell. What is the DC bus float voltage?",
                    "$n سیلز پر مشتمل بیٹری بینک کا $vf وولٹ فی سیل پر کل فلوٹ وولٹیج کتنا ہوگا؟",
                    rot.first, rot.first, rot.second,
                    "V_DC = $n × $vf = $ans. Verify exact float setting against battery OEM manual.",
                    "فارمولا: V_DC = $n × $vf = $ans۔ درست حد مینوفیکچرر مینوئل سے چیک کریں۔"
                )
            }
        }
        val ahList = listOf(100, 150, 200, 250, 300, 400)
        val loadAs = listOf(10, 15, 20, 25, 40)
        for (ah in ahList) {
            for (iLoad in loadAs) {
                val tHrs = (ah * 0.85) / iLoad
                val ans = String.format("%.1f hours", tHrs)
                val opts = listOf(
                    ans,
                    String.format("%.1f hours", ah.toDouble() / iLoad),
                    String.format("%.1f hours", tHrs * 1.5),
                    String.format("%.1f hours", tHrs * 0.6)
                )
                val rot = rotateOpts(opts, batIdx++ % 4)
                add(
                    McqTopic.BATTERY_DC, "BACKUP / OTS",
                    "Using an 85% usable capacity factor, estimate backup time of a $ah Ah battery bank supplying $iLoad A DC load.",
                    "$ah ایمپیئر آور بیٹری بینک (85% گنجائش) $iLoad ایمپیئر لوڈ پر کتنے گھنٹے بیک اپ دے گا؟",
                    rot.first, rot.first, rot.second,
                    "T = ($ah × 0.85) ÷ $iLoad = $ans (actual runtime depends on cell age, temp & cutoff V).",
                    "فارمولا: T = ($ah × 0.85) ÷ $iLoad = $ans۔ اصل بیک اپ درجہ حرارت اور بیٹری کی حالت پر منحصر ہے۔"
                )
            }
        }

        // ---- 7. UNIT CONVERSIONS & ENERGY COST (56 unique) ----
        val mwVals = listOf(5, 8, 10, 12, 16, 20, 25, 30, 40, 50, 63, 75, 100, 125)
        val pfs = listOf(0.80, 0.85, 0.90, 0.95)
        var convIdx = 0
        for (mva in mwVals) {
            for (pf in pfs) {
                val mw = mva * pf
                val ans = String.format("%.2f MW", mw)
                val opts = listOf(
                    ans,
                    String.format("%.2f MW", mva / pf),
                    String.format("%.2f MW", mva * (1.0 - pf) + 1.5),
                    String.format("%.2f MW", mw * 0.72)
                )
                val rot = rotateOpts(opts, convIdx++ % 4)
                add(
                    McqTopic.EXAM_PREP, "MVA→MW / NTS",
                    "Convert $mva MVA apparent power to Active Power (MW) at a power factor of $pf.",
                    "$mva ایم وی اے اپیرنٹ پاور کو $pf پاور فیکٹر پر میگا واٹ (MW) میں تبدیل کریں۔",
                    rot.first, rot.first, rot.second,
                    "MW = MVA × PF = $mva × $pf = $ans.",
                    "فارمولا: MW = MVA × PF = $ans۔"
                )
            }
        }

        // ---- 8. SF6 / SWITCHYARD / EARTHING PRACTICE ITEMS (40 unique) ----
        val earthTargets = listOf(0.1, 0.2, 0.3, 0.4, 0.5)
        val earthMeas = listOf(0.08, 0.16, 0.28, 0.38, 0.46, 0.54, 0.65, 0.82)
        var eIdx = 0
        for (target in earthTargets) {
            for (meas in earthMeas) {
                val pass = meas <= target
                val diff = meas - target
                val label = if (pass) "Meets target (PASS)" else "Exceeds target (REVIEW)"
                val ans = label
                val opts = listOf(
                    "Meets target (PASS)",
                    "Exceeds target (REVIEW)",
                    "Cannot compare Ω",
                    "Voltage doubled"
                )
                val rot = rotateOpts(opts, eIdx++ % 4)
                add(
                    McqTopic.SWITCHYARD, "EARTHING CHECK",
                    "In a learning check with selected earth target ${target} Ω, measured resistance is ${meas} Ω (diff ${String.format("%+.2f", diff)} Ω). Result?",
                    "اگر ارتھنگ ٹارگٹ $target اوہم ہو اور پیمائش $meas اوہم آئے تو سیکھنے کے معیار کے مطابق نتیجہ کیا ہوگا؟",
                    rot.first,
                    rot.first.map {
                        when (it) {
                            "Meets target (PASS)" -> "ہدف پورا (PASS)"
                            "Exceeds target (REVIEW)" -> "ہدف سے زیادہ (REVIEW)"
                            "Cannot compare Ω" -> "موازنہ ممکن نہیں"
                            else -> "وولٹیج دگنا"
                        }
                    },
                    rot.first.indexOf(ans),
                    "Since $meas Ω ${if (pass) "≤" else ">"} selected target $target Ω, result is $label. Always apply approved project design limits in real plants.",
                    "کیونکہ $meas اوہم مقررہ ٹارگٹ $target اوہم سے ${if (pass) "کم یا برابر ہے" else "زیادہ ہے"}۔ حقیقی گرڈ میں منظور شدہ ڈیزائن حد لاگو کریں۔"
                )
            }
        }

        // ---- 9. BREAKER & RELAY FAULT CURRENT / %Z (24 unique) ----
        val cbMvas = listOf(20, 26, 40, 50)
        val cbZs = listOf(8, 10, 12, 14, 15, 16)
        var zIdx = 0
        for (mva in cbMvas) {
            for (z in cbZs) {
                val ifl = (mva * 1000.0) / (sqrt(3.0) * 11.0)
                val iscKa = (ifl / (z / 100.0)) / 1000.0
                val ans = String.format("%.2f kA", iscKa)
                val opts = listOf(
                    ans,
                    String.format("%.2f kA", iscKa * 0.5),
                    String.format("%.2f kA", iscKa * 1.45),
                    String.format("%.2f kA", (ifl / 1000.0) * z)
                )
                val rot = rotateOpts(opts, zIdx++ % 4)
                add(
                    McqTopic.PROTECTION, "FAULT / PPSC",
                    "Estimate approximate 11kV fault current on the LV bus of a $mva MVA transformer with %Z = $z% (infinite HV source).",
                    "$mva MVA ٹرانسفارمر (%Z = $z%) کی 11kV سائیڈ پر تخمینہ شارٹ سرکٹ کرنٹ کتنا ہوگا؟",
                    rot.first, rot.first, rot.second,
                    "I_FL = ${ifl.roundToInt()} A; I_sc = I_FL ÷ (${z}/100) ≈ $ans.",
                    "فارمولا: I_sc = I_FL ÷ (%Z/100) ≈ $ans۔"
                )
            }
        }

        // ---- 10. SG TEMPERATURE CORRECTION (20 unique) ----
        val sgBaseList = listOf(1.180, 1.200, 1.220, 1.240, 1.250)
        val temps = listOf(15, 20, 30, 35)
        var sgIdx = 0
        for (sg in sgBaseList) {
            for (temp in temps) {
                val corr = sg + 0.0007 * (temp - 25)
                val ans = String.format("%.4f", corr)
                val opts = listOf(
                    ans,
                    String.format("%.4f", sg - 0.0007 * (temp - 25)),
                    String.format("%.4f", sg + 0.007 * (temp - 25)),
                    String.format("%.4f", sg)
                )
                val rot = rotateOpts(opts, sgIdx++ % 4)
                add(
                    McqTopic.BATTERY_DC, "SG TEMP / IEEE",
                    "A lead-acid cell reads SG = ${String.format("%.3f", sg)} at $temp°C. Estimate SG corrected to 25°C (0.0007/°C rule).",
                    "اگر $temp°C پر اسپیسیفک گریویٹی ${String.format("%.3f", sg)} ہو تو 25°C پر درست کردہ ویلیو کیا ہوگی؟",
                    rot.first, rot.first, rot.second,
                    "SG_25 = $sg + 0.0007 × ($temp − 25) = $ans (verify OEM temp reference).",
                    "فارمولا: SG_25 = SG + 0.0007 × (T − 25) = $ans۔"
                )
            }
        }

        // ---- 11. ADVANCED MODULES 1–8 PARAMETRIC BANK (5,000+ UNIQUE EN+UR) ----
        AdvancedMcqGenerators.appendAdvancedQuestions(nextId, ::add)

        // Ensure unique prompts, 4 distinct options, and bilingual explanations
        list.filter {
            it.optionsEn.size == 4 &&
                it.optionsEn.toSet().size == 4 &&
                it.explanationUr.isNotBlank() &&
                it.explanationEn.isNotBlank()
        }.distinctBy { it.questionEn }
    }

    private fun rotateOpts(options: List<String>, correctPos: Int): Pair<List<String>, Int> {
        val unique = options.toMutableList()
        val correctVal = unique[0]
        // Rotate right by correctPos
        val result = MutableList(unique.size) { "" }
        for (i in unique.indices) {
            result[(i + correctPos) % unique.size] = unique[i]
        }
        return result to result.indexOf(correctVal)
    }

    fun buildExamQuestions(topic: McqTopic?, count: Int): List<McqQuestion> {
        val pool = if (topic == null) allQuestions else allQuestions.filter { it.topic == topic }
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }
}
