package com.zhunchi.ruler.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalibrationReferenceTest {

    @Test
    fun referencesUseExactPhysicalDimensions() {
        val byId = CalibrationReferences.associateBy { it.id }
        assertEquals(4, byId.size)
        assertEquals(85.60, byId.getValue("card_long").referenceMm, 0.0)
        assertEquals(53.98, byId.getValue("card_short").referenceMm, 0.0)
        assertEquals(50.00, byId.getValue("ruler_5cm").referenceMm, 0.0)
        assertEquals(100.00, byId.getValue("ruler_10cm").referenceMm, 0.0)
    }

    @Test
    fun everyPreferredIdExists() {
        val ids = CalibrationReferences.map { it.id }.toSet()
        assertTrue(CalibrationReferencePreference.isNotEmpty())
        assertTrue(CalibrationReferencePreference.all { it in ids })
        assertEquals(ids, CalibrationReferencePreference.toSet())
    }

    @Test
    fun shortCardEdgeDoesNotFitOnAShortStageAtEmulatorDensity() {
        // 1080 x 2400 @ 420 dpi => 16.535 px/mm. A stage with 880 px usable space
        // cannot hold the 53.98 mm card edge (893 px) but can hold a 5 cm ruler span.
        val pxPerMm = 16.535f
        val startPad = 40f
        val endPad = 60f
        val shortStage = 980f
        val cardShort = CalibrationReferences.first { it.id == "card_short" }
        val ruler5 = CalibrationReferences.first { it.id == "ruler_5cm" }
        assertFalse(cardShort.fitsStage(pxPerMm, shortStage, startPad, endPad))
        assertTrue(ruler5.fitsStage(pxPerMm, shortStage, startPad, endPad))
    }

    @Test
    fun landscapeStageFitsEveryReference() {
        // 2400 px wide landscape stage with comfortable margins.
        val pxPerMm = 16.535f
        CalibrationReferences.forEach { reference ->
            assertTrue(
                "${reference.id} should fit a 2300 px stage",
                reference.fitsStage(pxPerMm, 2300f, 60f, 70f),
            )
        }
    }

    @Test
    fun unusableStageRejectsEveryReference() {
        CalibrationReferences.forEach { reference ->
            assertFalse(reference.fitsStage(16.535f, 80f, 40f, 40f))
            assertFalse(reference.fitsStage(16.535f, 0f, 0f, 0f))
        }
    }

    @Test
    fun halfOfAnExactlyFittingStageStillFits() {
        val pxPerMm = 16f
        val reference = CalibrationReferences.first { it.id == "card_long" }
        val startPad = 10f
        val endPad = 20f
        val exactSpan = reference.referenceMm.toFloat() * pxPerMm + startPad + endPad
        assertTrue(reference.fitsStage(pxPerMm, exactSpan, startPad, endPad))
        assertFalse(reference.fitsStage(pxPerMm, exactSpan - 0.01f, startPad, endPad))
    }
}
