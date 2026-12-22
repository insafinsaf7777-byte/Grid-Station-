package com.example.data.model

enum class LanguageMode(val labelEn: String, val labelUr: String) {
    BILINGUAL("EN + اردو", "دونوں"),
    ENGLISH("English", "انگریزی"),
    URDU("اردو", "اردو")
}

enum class AcademyCategory(
    val titleEn: String,
    val titleUr: String,
    val shortCode: String
) {
    GRID_STATION("Grid Station Academy", "گرڈ اسٹیشن اکیڈمی", "GRID"),
    TRANSFORMER("Power Transformer", "پاور ٹرانسفارمر", "TX"),
    TRANSFORMER_TESTING("Transformer Testing", "ٹرانسفارمر ٹیسٹنگ", "TEST"),
    CAPACITOR_BANK("Capacitor Bank", "کیپیسٹر بینک", "CAP"),
    BATTERY_CHARGER("Battery Bank & Charger", "بیٹری بینک و چارجر", "DC"),
    RECTIFIER_DC("Rectifier & DC System", "ریکٹیفائر اور ڈی سی", "RECT"),
    SWITCHYARD("Switchyard Equipment", "سوئچ یارڈ آلات", "YARD"),
    EARTHING_LA("Lightning & Earthing", "ارتھنگ و لائٹننگ اریسٹر", "GND"),
    SF6_BREAKER("SF6 Breaker Course", "ایس ایف 6 بریکر", "SF6"),
    PROTECTION_RELAY("Protection & Relays", "پروٹیکشن و ریلے", "PRO"),
    CABLE_ENGINEERING("11kV Cable Engineering", "11kV کیبل انجینئرنگ", "CBL"),
    EQUIPMENT_RATINGS("Breaker, ISO & 252kV", "بریکر، آئسولیٹر و 252kV", "RTG")
}

enum class DiagramType {
    SLD_132KV,
    GRID_FLOW_500KV,
    BUSBAR_DOUBLE,
    POWER_TRANSFORMER,
    OLTC_BUCHHOLZ,
    TRANSFORMER_TESTING_SET,
    CAPACITOR_BANK,
    BATTERY_CHARGER,
    RECTIFIER_BRIDGE,
    CT_PT_CIRCUIT,
    SF6_BREAKER,
    EARTHING_GRID,
    PROTECTION_SCHEME,
    WAVE_TRAP_CVT,
    CABLE_XLPE,
    BREAKER_RATINGS_252KV
}

data class QuickQuestion(
    val questionEn: String,
    val questionUr: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationUr: String
)

data class Lesson(
    val id: String,
    val code: String,
    val level: Int,
    val category: AcademyCategory,
    val titleEn: String,
    val titleUr: String,
    val subtitleEn: String,
    val definitionEn: String,
    val definitionUr: String,
    val workingPrincipleEn: String,
    val workingPrincipleUr: String,
    val realLifeAppEn: String,
    val realLifeAppUr: String,
    val formula: String? = null,
    val exampleEn: String? = null,
    val exampleUr: String? = null,
    val practicalNotesEn: String,
    val practicalNotesUr: String,
    val safetyNoteEn: String,
    val safetyNoteUr: String,
    val keySpecs: List<Pair<String, String>> = emptyList(),
    val diagramType: DiagramType = DiagramType.SLD_132KV,
    val quickQuiz: QuickQuestion? = null
)

data class TransformerTestItem(
    val id: String,
    val code: String,
    val nameEn: String,
    val nameUr: String,
    val purposeEn: String,
    val purposeUr: String,
    val instruments: String,
    val procedureEn: String,
    val procedureUr: String,
    val formula: String,
    val interpretationEn: String,
    val interpretationUr: String,
    val passFailCriteriaEn: String,
    val standardRef: String,
    val diagramType: DiagramType = DiagramType.TRANSFORMER_TESTING_SET
)

data class EquipmentChapter(
    val id: String,
    val tag: String,
    val nameEn: String,
    val nameUr: String,
    val category: String,
    val isSwitchyard: Boolean,
    val definitionEn: String,
    val definitionUr: String,
    val purposeEn: String,
    val purposeUr: String,
    val constructionEn: String,
    val constructionUr: String,
    val workingEn: String,
    val workingUr: String,
    val typesEn: String,
    val ratings: List<Pair<String, String>>,
    val maintenanceEn: String,
    val faultsEn: String,
    val safetyEn: String,
    val safetyUr: String,
    val diagramType: DiagramType
)

data class SpecificGravityRow(
    val sg: String,
    val stateEn: String,
    val stateUr: String,
    val approxSoc: String,
    val cellVoltageNote: String,
    val actionEn: String,
    val actionUr: String,
    val tone: String // "good", "warn", "low"
)

data class FormulaRef(
    val id: String,
    val category: String,
    val titleEn: String,
    val titleUr: String,
    val expression: String,
    val unitsNote: String,
    val example: String
)

data class MaintenanceChecklistItem(
    val id: String,
    val system: String,
    val frequency: String, // Daily, Monthly, Quarterly, Annual
    val taskEn: String,
    val taskUr: String,
    val inspectionNote: String,
    val isCritical: Boolean = false
)

enum class McqTopic(val labelEn: String, val labelUr: String) {
    TRANSFORMER("Transformers", "ٹرانسفارمر"),
    SWITCHYARD("Switchyard", "سوئچ یارڈ"),
    CT_PT("CT / PT / CVT", "سی ٹی / پی ٹی"),
    CIRCUIT_BREAKER("SF6 / CB", "سرکٹ بریکر"),
    BATTERY_DC("Battery & DC", "بیٹری و ڈی سی"),
    PROTECTION("Protection", "پروٹیکشن ریلے"),
    CALCULATIONS("Calculations", "حسابات"),
    EXAM_PREP("NTS / WAPDA", "امتحانی تیاری"),
    CABLES("11kV Cables", "11kV کیبلز"),
    RATINGS_252KV("252kV / ISO", "252kV و آئسولیٹر")
}

data class CableSpec(
    val sizeMm2: Int,
    val approxKcmil: Int,
    val ampacityCuBuried: Int,
    val ampacityCuTray: Int,
    val ampacityAlBuried: Int,
    val ampacityAlTray: Int,
    val rCuOhmPerKm: Double, // AC @ 90°C approx
    val rAlOhmPerKm: Double, // AC @ 90°C approx
    val xOhmPerKm: Double    // Inductive reactance ~50Hz
)

data class BreakerRatingRow(
    val voltageClass: String,
    val maxUm: String,
    val normalCurrentA: String,
    val breakingIscKa: String,
    val makingPeakKa: String,
    val withstandIcw: String,
    val sequence: String,
    val timingMs: String,
    val medium: String,
    val tripCloseCoil: String
)

data class McqQuestion(
    val id: Int,
    val topic: McqTopic,
    val examTag: String,
    val questionEn: String,
    val questionUr: String,
    val optionsEn: List<String>,
    val optionsUr: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationUr: String
)

data class SimulatorEquipmentInfo(
    val id: String,
    val shortTag: String,
    val nameEn: String,
    val nameUr: String,
    val rating: String,
    val descriptionEn: String,
    val descriptionUr: String,
    val diagramType: DiagramType,
    val linkedLessonId: String? = null
)

sealed interface UiSearchResult {
    val key: String
    val titleEn: String
    val titleUr: String
    val badge: String

    data class LessonMatch(val lesson: Lesson) : UiSearchResult {
        override val key = "lesson_${lesson.id}"
        override val titleEn = lesson.titleEn
        override val titleUr = lesson.titleUr
        override val badge = "L${lesson.level} • ${lesson.category.shortCode}"
    }

    data class EquipmentMatch(val item: EquipmentChapter) : UiSearchResult {
        override val key = "equip_${item.id}"
        override val titleEn = item.nameEn
        override val titleUr = item.nameUr
        override val badge = item.tag
    }

    data class TestMatch(val test: TransformerTestItem) : UiSearchResult {
        override val key = "test_${test.id}"
        override val titleEn = test.nameEn
        override val titleUr = test.nameUr
        override val badge = "TEST • ${test.code}"
    }

    data class FormulaMatch(val formula: FormulaRef) : UiSearchResult {
        override val key = "formula_${formula.id}"
        override val titleEn = formula.titleEn
        override val titleUr = formula.titleUr
        override val badge = "FORMULA"
    }
}
