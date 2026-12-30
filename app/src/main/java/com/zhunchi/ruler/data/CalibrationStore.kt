package com.zhunchi.ruler.data

import android.content.Context
import com.zhunchi.ruler.core.CalibrationMath
import com.zhunchi.ruler.core.RulerUnit

/**
 * A calibration pins the physical size of one screen pixel.
 *
 * It is tied to a [displaySignature] so that folding to another panel, changing
 * the display resolution or moving the app to an external screen never silently
 * reuses a stale calibration.
 */
data class Calibration(
    val pxPerMm: Float,
    val referenceMm: Float,
    val referenceLabel: String,
    val savedAtMillis: Long,
    val displaySignature: String,
)

class CalibrationStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadUnit(): RulerUnit = RulerUnit.fromKey(prefs.getString(KEY_UNIT, null))

    fun saveUnit(unit: RulerUnit) {
        prefs.edit().putString(KEY_UNIT, unit.key).apply()
    }

    fun loadCalibration(): Calibration? {
        val signature = prefs.getString(KEY_SIGNATURE, null) ?: return null
        val scale = prefs.getFloat(KEY_PX_PER_MM, Float.NaN)
        if (!CalibrationMath.isPlausible(scale)) return null
        return Calibration(
            pxPerMm = scale,
            referenceMm = prefs.getFloat(KEY_REFERENCE_MM, 0f),
            referenceLabel = prefs.getString(KEY_REFERENCE_LABEL, "") ?: "",
            savedAtMillis = prefs.getLong(KEY_SAVED_AT, 0L),
            displaySignature = signature,
        )
    }

    fun saveCalibration(calibration: Calibration) {
        prefs.edit()
            .putFloat(KEY_PX_PER_MM, calibration.pxPerMm)
            .putFloat(KEY_REFERENCE_MM, calibration.referenceMm)
            .putString(KEY_REFERENCE_LABEL, calibration.referenceLabel)
            .putLong(KEY_SAVED_AT, calibration.savedAtMillis)
            .putString(KEY_SIGNATURE, calibration.displaySignature)
            .apply()
    }

    fun clearCalibration() {
        prefs.edit()
            .remove(KEY_PX_PER_MM)
            .remove(KEY_REFERENCE_MM)
            .remove(KEY_REFERENCE_LABEL)
            .remove(KEY_SAVED_AT)
            .remove(KEY_SIGNATURE)
            .apply()
    }

    /** Version string of the privacy policy the user explicitly accepted, if any. */
    fun loadPrivacyConsentVersion(): String? = prefs.getString(KEY_PRIVACY_CONSENT_VERSION, null)

    fun savePrivacyConsentVersion(version: String) {
        prefs.edit().putString(KEY_PRIVACY_CONSENT_VERSION, version).apply()
    }

    companion object {
        const val PREFS_NAME = "zhunchi_prefs"
        private const val KEY_UNIT = "unit"
        private const val KEY_PX_PER_MM = "px_per_mm"
        private const val KEY_REFERENCE_MM = "reference_mm"
        private const val KEY_REFERENCE_LABEL = "reference_label"
        private const val KEY_SAVED_AT = "saved_at"
        private const val KEY_SIGNATURE = "display_signature"
        private const val KEY_PRIVACY_CONSENT_VERSION = "privacy_consent_version"
    }
}
