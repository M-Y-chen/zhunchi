package com.zhunchi.ruler.core

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

data class TiltAngles(
    val xDeg: Double,
    val yDeg: Double,
    val totalDeg: Double,
)

data class LevelZero(
    val xDeg: Double,
    val yDeg: Double,
)

data class LevelReading(
    val xDeg: Double,
    val yDeg: Double,
    val totalDeg: Double,
)

data class LevelBand(
    val label: String,
    val description: String,
)

/**
 * Angles from the accelerometer. With the phone lying face up, z ≈ +9.81 m/s²,
 * x/y are the left-right and front-back components. The bubble display uses the
 * zeroed x/y angles; total tilt is the angle between the measured gravity vector
 * and the calibrated normal.
 */
object LevelMath {
    private const val BUBBLE_FULL_SCALE_DEG = 20.0

    fun rawAngles(x: Float, y: Float, z: Float): TiltAngles {
        val xDeg = Math.toDegrees(atan2(x.toDouble(), z.toDouble()))
        val yDeg = Math.toDegrees(atan2(y.toDouble(), z.toDouble()))
        val totalDeg = Math.toDegrees(atan2(hypot(x.toDouble(), y.toDouble()), z.toDouble()))
        return TiltAngles(xDeg = xDeg, yDeg = yDeg, totalDeg = totalDeg)
    }

    fun zeroFrom(x: Float, y: Float, z: Float): LevelZero {
        val raw = rawAngles(x, y, z)
        return LevelZero(xDeg = raw.xDeg, yDeg = raw.yDeg)
    }

    fun applyZero(raw: TiltAngles, zero: LevelZero?): LevelReading {
        if (zero == null) return LevelReading(raw.xDeg, raw.yDeg, raw.totalDeg)
        val dx = raw.xDeg - zero.xDeg
        val dy = raw.yDeg - zero.yDeg
        return LevelReading(
            xDeg = dx,
            yDeg = dy,
            totalDeg = hypot(dx, dy),
        )
    }

    /** Bubble position in a unit circle; 20° of tilt reaches the rim. */
    fun bubble(readings: LevelReading): Pair<Float, Float> {
        val bx = (readings.xDeg / BUBBLE_FULL_SCALE_DEG).coerceIn(-1.0, 1.0).toFloat()
        val by = (readings.yDeg / BUBBLE_FULL_SCALE_DEG).coerceIn(-1.0, 1.0).toFloat()
        return bx to by
    }

    fun band(totalDeg: Double): LevelBand {
        val value = abs(totalDeg)
        return when {
            value < 0.5 -> LevelBand("水平", "已非常接近水平")
            value < 1.5 -> LevelBand("接近水平", "轻微倾斜，可继续微调")
            value < 5.0 -> LevelBand("略有倾斜", "可以再调整一下")
            else -> LevelBand("明显倾斜", "请检查摆放面或重新归零")
        }
    }

    /** Low-pass filter for a 3-axis accelerometer vector. */
    fun smoothVector(
        previous: Triple<Float, Float, Float>?,
        x: Float,
        y: Float,
        z: Float,
        factor: Float = 0.28f,
    ): Triple<Float, Float, Float> {
        if (previous == null) return Triple(x, y, z)
        val alpha = factor.coerceIn(0f, 1f)
        return Triple(
            previous.first + (x - previous.first) * alpha,
            previous.second + (y - previous.second) * alpha,
            previous.third + (z - previous.third) * alpha,
        )
    }

    fun tiltFromVector(x: Float, y: Float, z: Float): Double {
        val magnitude = sqrt((x * x + y * y + z * z).toDouble())
        return if (magnitude > 0.0001) Math.toDegrees(atan2(hypot(x.toDouble(), y.toDouble()), z.toDouble())) else 0.0
    }
}
