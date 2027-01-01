package com.zhunchi.ruler

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.zhunchi.ruler.core.CalibrationMath
import com.zhunchi.ruler.core.LevelZero
import com.zhunchi.ruler.core.RulerUnit
import com.zhunchi.ruler.core.SoundLevelMath
import com.zhunchi.ruler.data.Calibration
import com.zhunchi.ruler.data.CalibrationStore
import com.zhunchi.ruler.data.MeasurementKind
import com.zhunchi.ruler.data.MeasurementLogCodec
import com.zhunchi.ruler.data.MeasurementLogStore
import com.zhunchi.ruler.data.MeasurementRecord
import com.zhunchi.ruler.data.PrivacyPolicy
import com.zhunchi.ruler.data.ToolSettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RulerUiState(
    val unit: RulerUnit = RulerUnit.DEFAULT,
    val calibration: Calibration? = null,
    val privacyConsentVersion: String? = null,
    val soundOffsetDb: Double = SoundLevelMath.DEFAULT_OFFSET_DB,
    val levelZero: LevelZero? = null,
    val records: List<MeasurementRecord> = emptyList(),
)

class RulerViewModel(application: Application) : AndroidViewModel(application) {
    private val store = CalibrationStore(application)
    private val toolSettings = ToolSettingsStore(application)
    private val logStore = MeasurementLogStore(application)

    private val _uiState = MutableStateFlow(
        RulerUiState(
            unit = store.loadUnit(),
            calibration = store.loadCalibration(),
            privacyConsentVersion = store.loadPrivacyConsentVersion(),
            soundOffsetDb = toolSettings.loadSoundOffsetDb(),
            levelZero = toolSettings.loadLevelZero(),
            records = logStore.load(),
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

    fun addRecord(kind: MeasurementKind, valueText: String, detailText: String) {
        if (valueText.isBlank()) return
        val newest = _uiState.value.records.maxOfOrNull { it.timestampMillis } ?: 0L
        val timestamp = maxOf(System.currentTimeMillis(), newest + 1L)
        val next = (listOf(
            MeasurementRecord(
                timestampMillis = timestamp,
                kind = kind,
                valueText = valueText.take(120),
                detailText = detailText.take(240),
            ),
        ) + _uiState.value.records).take(MeasurementLogCodec.MAX_RECORDS)
        logStore.save(next)
        _uiState.update { it.copy(records = next) }
    }

    fun deleteRecord(timestampMillis: Long) {
        val next = _uiState.value.records.filterNot { it.timestampMillis == timestampMillis }
        logStore.save(next)
        _uiState.update { it.copy(records = next) }
    }

    fun clearRecords() {
        logStore.clear()
        _uiState.update { it.copy(records = emptyList()) }
    }

    fun setSoundOffsetDb(offsetDb: Double) {
        val clamped = SoundLevelMath.clampOffset(offsetDb)
        toolSettings.saveSoundOffsetDb(clamped)
        _uiState.update { it.copy(soundOffsetDb = clamped) }
    }

    fun saveLevelZero(zero: LevelZero) {
        toolSettings.saveLevelZero(zero)
        _uiState.update { it.copy(levelZero = zero) }
    }

    fun clearLevelZero() {
        toolSettings.clearLevelZero()
        _uiState.update { it.copy(levelZero = null) }
    }
}
