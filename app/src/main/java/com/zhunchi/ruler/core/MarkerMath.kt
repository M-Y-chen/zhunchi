package com.zhunchi.ruler.core

import java.util.Locale
import kotlin.math.abs

/**
 * Pure geometry and copy for the two movable measurement markers.
 *
 * Marker positions are physical offsets in millimetres from the graduation
 * surface's zero, independent of the screen orientation and the device density.
 * [START] is the orange "A" datum, [END] is the added "B" endpoint. A is always
 * at or before B in offset space; when the scale zero is flipped both markers
 * mirror with the ticks while their distance stays unchanged.
 */
object MarkerMath {
    /** Initial A→B span when B is added. */
    const val DEFAULT_SPAN_MM = 30f

    /** Distance between A and B, or null while B has not been added. */
    fun distanceMm(startMm: Float, endMm: Float?): Float? {
        if (endMm == null) return null
        return abs(endMm - startMm)
    }

    /**
     * Clamp the draggable A datum to the visible scale and keep A <= B.
     * A [endMm] outside the visible range is ignored defensively.
     */
    fun clampStart(startMm: Float, endMm: Float?, maxMm: Float): Float {
        val max = sanitizeMax(maxMm)
        val end = endMm?.let { if (it.isFinite()) it.coerceIn(0f, max) else max }
        return sanitize(startMm).coerceIn(0f, end ?: max)
    }

    /** Clamp the draggable B endpoint to the visible scale and keep B >= A. */
    fun clampEnd(endMm: Float, startMm: Float, maxMm: Float): Float {
        val max = sanitizeMax(maxMm)
        val start = sanitize(startMm).coerceIn(0f, max)
        return sanitize(endMm).coerceIn(start, max)
    }

    /**
     * Choose the initial (A, B) pair when B is added.
     *
     * B starts [DEFAULT_SPAN_MM] after A, or at the end of the scale when the
     * remaining workspace is shorter. If that leaves less than 1 mm of room,
     * A is moved left so the new pair still has a usable span.
     */
    fun addEnd(startMm: Float, maxMm: Float): Pair<Float, Float> {
        val max = sanitizeMax(maxMm)
        var start = sanitize(startMm).coerceIn(0f, max)
        var end = (start + DEFAULT_SPAN_MM).coerceAtMost(max)
        if (end - start < 1f) {
            start = (max - DEFAULT_SPAN_MM).coerceAtLeast(0f)
            end = max
        }
        return start to end
    }

    /**
     * Primary readout in the currently selected unit, with the unit symbol.
     * Precision follows the ruler's practical resolution rather than raw float
     * noise: cm 0.01, mm 0.1, in 0.001, ft 0.001, mil 1.
     */
    fun formatDistance(distanceMm: Float, unit: RulerUnit): String =
        when (unit) {
            RulerUnit.CENTIMETER -> String.format(Locale.US, "%.2f cm", distanceMm / 10f)
            RulerUnit.MILLIMETER -> String.format(Locale.US, "%.1f mm", distanceMm)
            RulerUnit.INCH -> String.format(Locale.US, "%.3f in", distanceMm / 25.4f)
            RulerUnit.FOOT -> String.format(Locale.US, "%.3f ft", distanceMm / 304.8f)
            RulerUnit.MIL -> String.format(Locale.US, "%.0f mil", distanceMm / 0.0254f)
        }

    /** Millimetre equivalent, always one decimal. */
    fun formatMillimeters(distanceMm: Float): String =
        String.format(Locale.US, "%.1f mm", distanceMm)

    /**
     * Secondary millimetre readout for units other than mm; null when the
     * primary value is already in millimetres.
     */
    fun secondaryMillimeters(distanceMm: Float, unit: RulerUnit): String? =
        if (unit == RulerUnit.MILLIMETER) null else formatMillimeters(distanceMm)

    private fun sanitizeMax(maxMm: Float): Float =
        if (maxMm.isFinite() && maxMm > 0f) maxMm else 0f

    private fun sanitize(value: Float): Float = if (value.isFinite()) value else 0f
}
