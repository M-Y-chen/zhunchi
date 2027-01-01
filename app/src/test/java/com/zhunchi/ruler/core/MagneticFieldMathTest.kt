package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Test

class MagneticFieldMathTest {

    @Test
    fun magnitudeUsesAllThreeAxes() {
        assertEquals(13f, MagneticFieldMath.magnitudeUt(3f, 4f, 12f), 0.0001f)
        val sample = MagneticFieldMath.sample(3f, 4f, 12f)
        assertEquals(3f, sample.x, 0f)
        assertEquals(4f, sample.y, 0f)
        assertEquals(12f, sample.z, 0f)
        assertEquals(13f, sample.magnitudeUt, 0.0001f)
    }

    @Test
    fun magnitudeIsIndependentOfAxisSigns() {
        assertEquals(
            MagneticFieldMath.magnitudeUt(20f, 30f, 40f),
            MagneticFieldMath.magnitudeUt(-20f, 30f, -40f),
            0.0001f,
        )
    }

    @Test
    fun peakNeverDecreases() {
        assertEquals(42f, MagneticFieldMath.trackPeak(42f, 30f), 0f)
        assertEquals(42f, MagneticFieldMath.trackPeak(20f, 42f), 0f)
    }

    @Test
    fun meterFractionIsClampedToZeroAndOne() {
        assertEquals(0f, MagneticFieldMath.meterFraction(-5f), 0f)
        assertEquals(0.5f, MagneticFieldMath.meterFraction(150f), 0.0001f)
        assertEquals(1f, MagneticFieldMath.meterFraction(900f), 0f)
    }

    @Test
    fun bandsFollowReferenceThresholds() {
        assertEquals("很弱", MagneticFieldMath.band(24.9f).label)
        assertEquals("接近地磁场", MagneticFieldMath.band(25f).label)
        assertEquals("偏强", MagneticFieldMath.band(60f).label)
        assertEquals("较强磁场", MagneticFieldMath.band(100f).label)
        assertEquals("强磁场", MagneticFieldMath.band(250f).label)
    }
}
