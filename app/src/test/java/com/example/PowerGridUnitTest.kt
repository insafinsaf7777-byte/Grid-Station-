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
    fun mcqBankHasOver500UniqueQuestions() {
        val all = McqBankCatalog.allQuestions
        assertTrue("Expected 500+ unique MCQs, got ${all.size}", all.size >= 500)
        assertEquals("Duplicate MCQ prompts detected", all.size, all.map { it.questionEn }.toSet().size)
        all.forEach { q ->
            assertEquals("MCQ ${q.id} must have 4 options", 4, q.optionsEn.size)
            assertTrue("MCQ ${q.id} correctIndex out of range", q.correctIndex in 0..3)
        }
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
