package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MarkerMathTest {

    @Test
    fun distanceIsNullUntilEndMarkerIsAdded() {
        assertNull(MarkerMath.distanceMm(0f, null))
    }

    @Test
    fun distanceIsAbsoluteAndUnitIndependent() {
        assertEquals(30f, MarkerMath.distanceMm(0f, 30f)!!, 0f)
        assertEquals(30f, MarkerMath.distanceMm(30f, 0f)!!, 0f)
        assertEquals(0f, MarkerMath.distanceMm(12.5f, 12.5f)!!, 0f)
    }

    @Test
    fun addEndPlacesBThirtyMillimetresAway() {
        val (a, b) = MarkerMath.addEnd(0f, 140f)
        assertEquals(0f, a, 0f)
        assertEquals(30f, b, 0f)
    }

    @Test
    fun addEndClampsBToTheEndOfTheScale() {
        val (a, b) = MarkerMath.addEnd(20f, 35f)
        assertEquals(20f, a, 0f)
        assertEquals(35f, b, 0f)
    }

    @Test
    fun addEndMovesAOutOfTheWayWhenThereIsNoRoomAfterIt() {
        val (a, b) = MarkerMath.addEnd(39.8f, 40f)
        assertEquals(10f, a, 0f)
        assertEquals(40f, b, 0f)
        assertEquals(30f, b - a, 0f)
    }

    @Test
    fun addEndKeepsAWhenThereIsStillAUsableSpanAtTheEnd() {
        val (a, b) = MarkerMath.addEnd(38f, 40f)
        assertEquals(38f, a, 0f)
        assertEquals(40f, b, 0f)
        assertEquals(2f, b - a, 0f)
    }

    @Test
    fun addEndIsSafeForAZeroLengthWorkspace() {
        val (a, b) = MarkerMath.addEnd(5f, 0f)
        assertEquals(0f, a, 0f)
        assertEquals(0f, b, 0f)
    }

    @Test
    fun startMarkerCannotPassTheEndMarkerOrLeaveTheScale() {
        assertEquals(0f, MarkerMath.clampStart(-4f, 20f, 100f), 0f)
        assertEquals(20f, MarkerMath.clampStart(80f, 20f, 100f), 0f)
        assertEquals(100f, MarkerMath.clampStart(140f, null, 100f), 0f)
    }

    @Test
    fun endMarkerCannotPassTheStartMarkerOrLeaveTheScale() {
        assertEquals(20f, MarkerMath.clampEnd(4f, 20f, 100f), 0f)
        assertEquals(100f, MarkerMath.clampEnd(240f, 20f, 100f), 0f)
    }

    @Test
    fun clampingIsSafeForNonFiniteInputs() {
        assertEquals(0f, MarkerMath.clampStart(Float.NaN, 20f, 100f), 0f)
        assertEquals(20f, MarkerMath.clampEnd(Float.POSITIVE_INFINITY, 20f, 100f), 0f)
        assertEquals(0f, MarkerMath.clampStart(50f, 40f, Float.NaN), 0f)
    }

    @Test
    fun cmReadoutUsesTwoDecimalsAndOffersMillimetres() {
        assertEquals("3.00 cm", MarkerMath.formatDistance(30f, RulerUnit.CENTIMETER))
        assertEquals("8.56 cm", MarkerMath.formatDistance(85.6f, RulerUnit.CENTIMETER))
        assertEquals("30.0 mm", MarkerMath.secondaryMillimeters(30f, RulerUnit.CENTIMETER))
    }

    @Test
    fun mmReadoutUsesOneDecimalAndHasNoSecondaryEquivalent() {
        assertEquals("30.0 mm", MarkerMath.formatDistance(30f, RulerUnit.MILLIMETER))
        assertEquals("0.0 mm", MarkerMath.formatDistance(0f, RulerUnit.MILLIMETER))
        assertNull(MarkerMath.secondaryMillimeters(30f, RulerUnit.MILLIMETER))
    }

    @Test
    fun inchReadoutUsesThousandths() {
        assertEquals("1.000 in", MarkerMath.formatDistance(25.4f, RulerUnit.INCH))
        assertEquals("0.500 in", MarkerMath.formatDistance(12.7f, RulerUnit.INCH))
        assertEquals("25.4 mm", MarkerMath.secondaryMillimeters(25.4f, RulerUnit.INCH))
    }

    @Test
    fun footReadoutIsDecimalFeet() {
        assertEquals("1.000 ft", MarkerMath.formatDistance(304.8f, RulerUnit.FOOT))
        assertEquals("0.098 ft", MarkerMath.formatDistance(30f, RulerUnit.FOOT))
    }

    @Test
    fun milReadoutRoundsToWholeMil() {
        assertEquals("1000 mil", MarkerMath.formatDistance(25.4f, RulerUnit.MIL))
        assertEquals("1181 mil", MarkerMath.formatDistance(30f, RulerUnit.MIL))
        assertEquals("0 mil", MarkerMath.formatDistance(0f, RulerUnit.MIL))
    }

    @Test
    fun readoutFormattingIsLocaleIndependent() {
        val previous = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.GERMANY)
            assertEquals("3.00 cm", MarkerMath.formatDistance(30f, RulerUnit.CENTIMETER))
            assertEquals("30.0 mm", MarkerMath.formatDistance(30f, RulerUnit.MILLIMETER))
        } finally {
            java.util.Locale.setDefault(previous)
        }
    }
}
