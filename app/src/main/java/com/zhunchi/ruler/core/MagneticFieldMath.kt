package com.zhunchi.ruler.core

import kotlin.math.max
import kotlin.math.sqrt

/**
 * Math for the magnetic-field meter. Android exposes field strength through the
 * magnetometer (TYPE_MAGNETIC_FIELD), in microtesla; Hall switches found in some
 * phones usually report only a binary "magnet present" state and cannot replace
 * a three-axis magnetometer reading.
 */
data class MagneticFieldSample(
    val x: Float,
    val y: Float,
    val z: Float,
    val magnitudeUt: Float,
)

data class MagneticBand(
    val label: String,
    val description: String,
    val level: Int,
)

object MagneticFieldMath {
    const val METER_MAX_UT = 300f

    fun magnitudeUt(x: Float, y: Float, z: Float): Float =
        sqrt((x * x + y * y + z * z).toDouble()).toFloat()

    fun sample(x: Float, y: Float, z: Float): MagneticFieldSample =
        MagneticFieldSample(x = x, y = y, z = z, magnitudeUt = magnitudeUt(x, y, z))

    fun trackPeak(currentPeakUt: Float, magnitudeUt: Float): Float =
        max(currentPeakUt, magnitudeUt)

    /** Fraction of the 0..300 μT meter, clamped for drawing. */
    fun meterFraction(magnitudeUt: Float): Float =
        (magnitudeUt / METER_MAX_UT).coerceIn(0f, 1f)

    fun band(magnitudeUt: Float): MagneticBand = when {
        magnitudeUt < 25f -> MagneticBand("很弱", "低于常见地磁场范围", 0)
        magnitudeUt < 60f -> MagneticBand("接近地磁场", "常见地磁场约为 25–65 μT", 1)
        magnitudeUt < 100f -> MagneticBand("偏强", "可能靠近磁铁或含磁手机壳", 2)
        magnitudeUt < 250f -> MagneticBand("较强磁场", "附近可能有磁铁、扬声器或磁吸配件", 3)
        else -> MagneticBand("强磁场", "请远离强磁体，避免影响传感器与卡片", 4)
    }
}
