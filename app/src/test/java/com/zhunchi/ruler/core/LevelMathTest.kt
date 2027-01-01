package com.zhunchi.ruler.core

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelMathTest {

    @Test
    fun phoneFaceUpIsLevel() {
        val raw = LevelMath.rawAngles(0f, 0f, 9.80665f)
        assertEquals(0.0, raw.xDeg, 0.0001)
        assertEquals(0.0, raw.yDeg, 0.0001)
        assertEquals(0.0, raw.totalDeg, 0.0001)
    }

    @Test
    fun sidewaysTiltProducesAnXAngle() {
        val raw = LevelMath.rawAngles(9.80665f, 0f, 0f)
        assertEquals(90.0, raw.xDeg, 0.0001)
        assertEquals(0.0, raw.yDeg, 0.0001)
        assertEquals(90.0, raw.totalDeg, 0.0001)
    }

    @Test
    fun frontBackTiltProducesAYAngle() {
        val raw = LevelMath.rawAngles(0f, -9.80665f, 0f)
        assertEquals(0.0, raw.xDeg, 0.0001)
        assertEquals(-90.0, raw.yDeg, 0.0001)
        assertEquals(90.0, raw.totalDeg, 0.0001)
    }

    @Test
    fun diagonalTiltKeepsBothAxes() {
        val raw = LevelMath.rawAngles(3f, 4f, 9.80665f)
        assertEquals(17.0, raw.xDeg, 0.05)
        assertEquals(22.2, raw.yDeg, 0.05)
        assertEquals(27.0, raw.totalDeg, 0.1)
    }

    @Test
    fun zeroingAtAnOffLevelSurfaceMakesItReadLevel() {
        val zero = LevelMath.zeroFrom(1.2f, 0.8f, 9.80665f)
        val raw = LevelMath.rawAngles(1.2f, 0.8f, 9.80665f)
        val reading = LevelMath.applyZero(raw, zero)
        assertEquals(0.0, reading.xDeg, 0.0001)
        assertEquals(0.0, reading.yDeg, 0.0001)
        assertEquals(0.0, reading.totalDeg, 0.0001)
        assertEquals("水平", LevelMath.band(reading.totalDeg).label)
    }

    @Test
    fun withoutZeroTheRawTiltIsPreserved() {
        val raw = LevelMath.rawAngles(1.2f, 0.8f, 9.80665f)
        val reading = LevelMath.applyZero(raw, null)
        assertEquals(raw.xDeg, reading.xDeg, 0.0001)
        assertEquals(raw.yDeg, reading.yDeg, 0.0001)
        assertEquals(raw.totalDeg, reading.totalDeg, 0.0001)
    }

    @Test
    fun bubbleMovesWithTiltAndIsClampedToTheRim() {
        val level = LevelReading(0.0, 0.0, 0.0)
        assertEquals(0f, LevelMath.bubble(level).first, 0f)
        assertEquals(0f, LevelMath.bubble(level).second, 0f)
        val tilted = LevelReading(10.0, -20.0, 22.4)
        assertEquals(0.5f, LevelMath.bubble(tilted).first, 0.0001f)
        assertEquals(-1f, LevelMath.bubble(tilted).second, 0.0001f)
        val extreme = LevelReading(90.0, 90.0, 90.0)
        assertEquals(1f, LevelMath.bubble(extreme).first, 0f)
        assertEquals(1f, LevelMath.bubble(extreme).second, 0f)
    }

    @Test
    fun bandsDescribeSmallAndLargeTilts() {
        assertEquals("水平", LevelMath.band(0.3).label)
        assertEquals("接近水平", LevelMath.band(0.8).label)
        assertEquals("略有倾斜", LevelMath.band(3.0).label)
        assertEquals("明显倾斜", LevelMath.band(8.0).label)
    }

    @Test
    fun smoothingKeepsTheFirstVectorAndBlendsLaterOnes() {
        assertEquals(Triple(1f, 2f, 3f), LevelMath.smoothVector(null, 1f, 2f, 3f))
        val smoothed = LevelMath.smoothVector(Triple(0f, 0f, 10f), 2f, 0f, 10f, 0.5f)
        assertEquals(1f, smoothed.first, 0.0001f)
        assertEquals(0f, smoothed.second, 0.0001f)
        assertEquals(10f, smoothed.third, 0.0001f)
    }
}
