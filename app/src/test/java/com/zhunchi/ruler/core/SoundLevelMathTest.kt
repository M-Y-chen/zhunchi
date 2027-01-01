package com.zhunchi.ruler.core

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundLevelMathTest {
    private fun sineWave(
        amplitude: Double = 32767.0,
        frequencyHz: Double = 1000.0,
        sampleRateHz: Int = 48_000,
        sampleCount: Int = 4_800,
    ): ShortArray = ShortArray(sampleCount) { index ->
        (amplitude * sin(2.0 * PI * frequencyHz * index / sampleRateHz)).toInt().toShort()
    }

    @Test
    fun silenceIsRecognisedAndHasZeroRms() {
        val samples = ShortArray(2048)
        val rms = SoundLevelMath.rms(samples)
        assertEquals(0.0, rms, 0.0)
        assertTrue(SoundLevelMath.isSilent(rms))
        assertEquals(0.0, SoundLevelMath.peakAbs(samples), 0.0)
    }

    @Test
    fun onlyTheFirstCountSamplesAreMeasured() {
        val samples = shortArrayOf(1000, 1000, 0, 0, 0)
        val rms = SoundLevelMath.rms(samples, count = 2)
        assertEquals(1000.0, rms, 0.0001)
        assertEquals(1000.0, SoundLevelMath.peakAbs(samples, count = 2), 0.0)
        assertFalse(SoundLevelMath.isSilent(rms))
    }

    @Test
    fun fullScaleSquareWaveIsAboutZeroDbfsAndOneHundredSpl() {
        val samples = ShortArray(4_800) { Short.MAX_VALUE }
        val rms = SoundLevelMath.rms(samples)
        assertEquals(32767.0, rms, 0.001)
        val dbfs = SoundLevelMath.dbfsFromRms(rms)
        assertEquals(-0.000265, dbfs, 0.001)
        assertEquals(99.9997, SoundLevelMath.splFromDbfs(dbfs, 100.0), 0.01)
    }

    @Test
    fun sineWaveRmsIsThreeDecibelsBelowPeak() {
        val samples = sineWave()
        val rms = SoundLevelMath.rms(samples)
        assertEquals(23_170.0, rms, 5.0)
        val dbfs = SoundLevelMath.dbfsFromRms(rms)
        assertEquals(-3.01, dbfs, 0.02)
        assertEquals(32_767.0, SoundLevelMath.peakAbs(samples), 1.0)
        assertEquals(96.99, SoundLevelMath.splFromDbfs(dbfs, 100.0), 0.03)
    }

    @Test
    fun negativePeakDoesNotBecomeNegativeAmplitude() {
        val samples = shortArrayOf(0, -32768, 100)
        assertEquals(32768.0, SoundLevelMath.peakAbs(samples), 0.0)
    }

    @Test
    fun calibrationOffsetIsClampedToTheAllowedReferenceRange() {
        assertEquals(100.0, SoundLevelMath.splFromDbfs(-20.0, 200.0), 0.0001)
        assertEquals(60.0, SoundLevelMath.splFromDbfs(-20.0, 0.0), 0.0001)
        assertEquals(80.0, SoundLevelMath.clampOffset(0.0), 0.0)
        assertEquals(120.0, SoundLevelMath.clampOffset(200.0), 0.0)
    }

    @Test
    fun displayedSplNeverDropsBelowTheFloorOrAboveTheCeiling() {
        assertEquals(SoundLevelMath.MIN_DISPLAY_DB, SoundLevelMath.splFromDbfs(-200.0, 100.0), 0.0)
        assertEquals(SoundLevelMath.MAX_DISPLAY_DB, SoundLevelMath.splFromDbfs(20.0, 120.0), 0.0)
    }

    @Test
    fun bandsMatchTheReferenceThresholds() {
        assertEquals("很安静", SoundLevelMath.band(34.9).label)
        assertEquals("安静", SoundLevelMath.band(35.0).label)
        assertEquals("日常环境", SoundLevelMath.band(50.0).label)
        assertEquals("较嘈杂", SoundLevelMath.band(65.0).label)
        assertEquals("吵闹", SoundLevelMath.band(80.0).label)
        assertEquals("很强噪声", SoundLevelMath.band(95.0).label)
    }

    @Test
    fun smoothingAndRunningAverageBehaveAsExpected() {
        assertEquals(50.0, SoundLevelMath.smooth(null, 50.0), 0.0)
        assertEquals(50.0, SoundLevelMath.smooth(40.0, 60.0, 0.5), 0.0)
        assertEquals(60.0, SoundLevelMath.runningAverage(null, 0, 60.0), 0.0)
        assertEquals(65.0, SoundLevelMath.runningAverage(60.0, 1, 70.0), 0.0)
    }
}
