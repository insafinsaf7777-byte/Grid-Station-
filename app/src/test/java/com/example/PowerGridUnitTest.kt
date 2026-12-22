package com.example

import com.example.data.content.McqBankCatalog
import com.example.domain.ElectricalCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PowerGridUnitTest {

    @Test
    fun mcqBankHasOver5000UniqueBilingualQuestions() {
        val all = McqBankCatalog.allQuestions
        assertTrue("Expected 5000+ unique MCQs, got ${all.size}", all.size >= 5000)
        assertEquals("Duplicate MCQ prompts detected", all.size, all.map { it.questionEn }.toSet().size)
        all.forEach { q ->
            assertEquals("MCQ ${q.id} must have 4 options", 4, q.optionsEn.size)
            assertEquals("MCQ ${q.id} must have 4 distinct options", 4, q.optionsEn.toSet().size)
            assertTrue("MCQ ${q.id} correctIndex out of range", q.correctIndex in 0..3)
            assertTrue("MCQ ${q.id} Urdu explanation missing", q.explanationUr.isNotBlank())
            assertTrue("MCQ ${q.id} English explanation missing", q.explanationEn.isNotBlank())
        }
    }

    @Test
    fun cableSizingCalculatorWorksWith11kVSpecs() {
        val out = ElectricalCalculators.calculateCableSizing(
            voltageKv = 11.0,
            loadValue = 10.0,
            isMw = true,
            powerFactor = 0.90,
            isCopper = true,
            lengthMeters = 250.0,
            installationMethod = "Buried",
            parallelRuns = 2,
            faultKa = 25.0,
            faultDurationSec = 1.0,
            specs = com.example.data.content.CableAndRatingsCatalog.cable11kVSpecs
        )
        assertNotNull(out)
        assertTrue("Expected recommended 2 × run cable size", out!!.primaryValue.startsWith("2 ×"))
        assertTrue("Expected Urdu explanation", out.urduNote.isNotBlank())
    }

    @Test
    fun enhancedTransformerCalculatorIncludesMwMvarAndVr() {
        val out = ElectricalCalculators.calculateTransformer(
            mvaRating = 40.0,
            hvKv = 132.0,
            lvKv = 11.0,
            impedancePct = 10.5,
            loadMva = 32.0,
            coreLossKw = 30.0,
            copperLossKw = 155.0,
            powerFactor = 0.90,
            percentR = 0.65,
            ambientTempC = 38.0,
            coolingStage = "ONAF"
        )
        assertNotNull(out)
        assertTrue("Expected MW in secondary line", out!!.secondaryLine.contains("MW"))
        assertTrue("Expected MVAR in secondary line", out.secondaryLine.contains("MVAR"))
        assertTrue("Expected %VR in secondary line", out.secondaryLine.contains("%VR:"))
    }

    @Test
    fun threePhasePowerFormulaMatchesStandard() {
        val out = ElectricalCalculators.calculatePower(
            isThreePhase = true,
            voltageVolts = 132000.0,
            currentAmps = 200.0,
            powerFactor = 0.90
        )
        assertNotNull(out)
        assertTrue("Expected ~41.153 MW, got ${out!!.primaryValue}", out.primaryValue.startsWith("41.15"))
    }

    @Test
    fun earthingResistanceTargetAssessmentWorks() {
        val pass = ElectricalCalculators.calculateEarthingAssessment(0.38, 0.50)
        assertNotNull(pass)
        assertTrue(pass!!.isPass == true)

        val fail = ElectricalCalculators.calculateEarthingAssessment(0.62, 0.50)
        assertNotNull(fail)
        assertFalse(fail!!.isPass == true)

        val strictFail = ElectricalCalculators.calculateEarthingAssessment(0.25, 0.20)
        assertNotNull(strictFail)
        assertFalse(strictFail!!.isPass == true)
    }

    @Test
    fun ctSecondaryCurrentMatchesRatio() {
        val out = ElectricalCalculators.calculateCtPt(
            isCt = true,
            primaryRated = 1200.0,
            secondaryRated = 5.0,
            measuredPrimary = 600.0
        )
        assertNotNull(out)
        assertTrue("Expected 2.500 A, got ${out!!.primaryValue}", out.primaryValue.startsWith("2.500"))
    }

    @Test
    fun batterySgTempCorrectionMatchesFormula() {
        val out = ElectricalCalculators.calculateBatteryBank(
            cellCount = 55,
            cellFloatVoltage = 2.25,
            capacityAh = 200.0,
            dcLoadAmps = 20.0,
            usableFactor = 0.85,
            measuredSg = 1.220,
            tempCelsius = 35.0
        )
        assertNotNull(out)
        assertTrue("Expected 123.8 V DC in primary", out!!.primaryValue.contains("123.8 V DC"))
        assertTrue("Expected 1.2270 corrected SG", out.secondaryLine.contains("1.2270"))
    }
}
