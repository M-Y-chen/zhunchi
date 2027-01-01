package com.zhunchi.ruler.core

import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Pure conversions for the reference sound-level meter.
 *
 * PCM samples are 16-bit mono. The microphone's absolute sensitivity is unknown
 * without a reference meter, so the UI calls the result a reference reading and
 * lets the user adjust [DEFAULT_OFFSET_DB] to match a trusted sound-level meter.
 * No audio is retained by this class or by the recorder.
 */
object SoundLevelMath {
    const val DEFAULT_OFFSET_DB = 100.0
    const val MIN_OFFSET_DB = 80.0
    const val MAX_OFFSET_DB = 120.0
    const val MIN_DISPLAY_DB = 20.0
    const val MAX_DISPLAY_DB = 130.0
    const val HISTORY_CAPACITY = 60

    private const val FULL_SCALE = 32768.0
    private const val SILENCE_RMS = 1.0

    data class Band(
        val label: String,
        val description: String,
        val level: Int,
    )

    /** Root-mean-square level of the first [count] signed 16-bit samples. */
    fun rms(samples: ShortArray, count: Int = samples.size): Double {
        require(count in 0..samples.size) { "count out of range: $count" }
        if (count == 0) return 0.0
        var sum = 0.0
        for (index in 0 until count) {
            val value = samples[index].toDouble()
            sum += value * value
        }
        return sqrt(sum / count)
    }

    /** Largest absolute sample in the first [count] samples. */
    fun peakAbs(samples: ShortArray, count: Int = samples.size): Double {
        require(count in 0..samples.size) { "count out of range: $count" }
        var peak = 0
        for (index in 0 until count) {
            val value = kotlin.math.abs(samples[index].toInt())
            if (value > peak) peak = value
        }
        return peak.toDouble()
    }

    /** Decibels relative to digital full scale; quiet signals are floored at -180 dBFS. */
    fun dbfsFromRms(rms: Double): Double = 20.0 * log10(max(rms, 1e-9) / FULL_SCALE)

    fun dbfsFromAmplitude(amplitude: Double): Double =
        20.0 * log10(max(amplitude, 1e-9) / FULL_SCALE)

    /** Digital silence is shown as "waiting for sound" instead of a made-up dB value. */
    fun isSilent(rms: Double): Boolean = rms < SILENCE_RMS

    fun clampOffset(offsetDb: Double): Double = offsetDb.coerceIn(MIN_OFFSET_DB, MAX_OFFSET_DB)

    /**
     * Estimated SPL from dBFS. This is unweighted (Z-like) and only a reference;
     * [offsetDb] is the assumed difference between full-scale digital level and
     * the acoustic level at the microphone.
     */
    fun splFromDbfs(dbfs: Double, offsetDb: Double): Double =
        (dbfs + clampOffset(offsetDb)).coerceIn(MIN_DISPLAY_DB, MAX_DISPLAY_DB)

    fun peakSplFromDbfs(peakDbfs: Double, offsetDb: Double): Double =
        (peakDbfs + clampOffset(offsetDb)).coerceIn(MIN_DISPLAY_DB, MAX_DISPLAY_DB)

    /** Exponential display smoothing; a null previous value starts at [next]. */
    fun smooth(previous: Double?, next: Double, factor: Double = 0.35): Double {
        if (previous == null) return next
        return previous + (next - previous) * factor.coerceIn(0.0, 1.0)
    }

    /** Running arithmetic mean for the session average. */
    fun runningAverage(previous: Double?, count: Int, sample: Double): Double {
        if (previous == null || count <= 0) return sample
        return (previous * count + sample) / (count + 1)
    }

    fun band(db: Double): Band = when {
        db < 35.0 -> Band("很安静", "类似安静卧室或消音环境", 0)
        db < 50.0 -> Band("安静", "类似图书馆或安静室内", 1)
        db < 65.0 -> Band("日常环境", "普通谈话或室内活动", 2)
        db < 80.0 -> Band("较嘈杂", "类似繁忙街道或嘈杂办公室", 3)
        db < 95.0 -> Band("吵闹", "接近机器或交通噪声，注意护耳", 4)
        else -> Band("很强噪声", "可能造成不适，请远离声源", 5)
    }
}
