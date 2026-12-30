package com.zhunchi.ruler

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.zhunchi.ruler.core.CalibrationMath
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.data.Calibration
import com.zhunchi.ruler.data.CalibrationStore
import com.zhunchi.ruler.data.PrivacyPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RulerUiState(
    val unit: RulerUnit = RulerUnit.DEFAULT,
    val calibration: Calibration? = null,
    val privacyConsentVersion: String? = null,
)

class RulerViewModel(application: Application) : AndroidViewModel(application) {
    private val store = CalibrationStore(application)

    private val _uiState = MutableStateFlow(
        RulerUiState(
            unit = store.loadUnit(),
            calibration = store.loadCalibration(),
            privacyConsentVersion = store.loadPrivacyConsentVersion(),
        ),
    )
    val uiState: StateFlow<RulerUiState> = _uiState.asStateFlow()

    fun selectUnit(unit: RulerUnit) {
        if (unit == _uiState.value.unit) return
        store.saveUnit(unit)
        _uiState.update { it.copy(unit = unit) }
    }

    fun saveCalibration(
        pxPerMm: Float,
        referenceMm: Float,
        referenceLabel: String,
        displaySignature: String,
    ): Boolean {
        if (!CalibrationMath.isPlausible(pxPerMm) || referenceMm <= 0f) return false
        val calibration = Calibration(
            pxPerMm = pxPerMm,
            referenceMm = referenceMm,
            referenceLabel = referenceLabel,
            savedAtMillis = System.currentTimeMillis(),
            displaySignature = displaySignature,
        )
        store.saveCalibration(calibration)
        _uiState.update { it.copy(calibration = calibration) }
        return true
    }

    fun clearCalibration() {
        store.clearCalibration()
        _uiState.update { it.copy(calibration = null) }
    }

    /**
     * Record an explicit opt-in to the current policy version. The gate compares
     * this value with [PrivacyPolicy.VERSION], so a future policy change asks
     * again instead of silently inheriting the old consent.
     */
    fun acceptPrivacyPolicy() {
        store.savePrivacyConsentVersion(PrivacyPolicy.VERSION)
        _uiState.update { it.copy(privacyConsentVersion = PrivacyPolicy.VERSION) }
    }
}
