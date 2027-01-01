package com.zhunchi.ruler.data

import android.content.Context
import com.zhunchi.ruler.core.LevelZero
import com.zhunchi.ruler.core.SoundLevelMath

/**
 * Small user-adjustable calibration values for the sensor tools. They live in
 * the same private preferences file as the ruler calibration and consent version.
 */
class ToolSettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(CalibrationStore.PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSoundOffsetDb(): Double =
        SoundLevelMath.clampOffset(prefs.getFloat(KEY_SOUND_OFFSET, SoundLevelMath.DEFAULT_OFFSET_DB.toFloat()).toDouble())

    fun saveSoundOffsetDb(offsetDb: Double) {
        prefs.edit().putFloat(KEY_SOUND_OFFSET, SoundLevelMath.clampOffset(offsetDb).toFloat()).apply()
    }

    fun loadLevelZero(): LevelZero? {
        if (!prefs.contains(KEY_LEVEL_ZERO_X) || !prefs.contains(KEY_LEVEL_ZERO_Y)) return null
        return LevelZero(
            xDeg = prefs.getFloat(KEY_LEVEL_ZERO_X, 0f).toDouble(),
            yDeg = prefs.getFloat(KEY_LEVEL_ZERO_Y, 0f).toDouble(),
        )
    }

    fun saveLevelZero(zero: LevelZero) {
        prefs.edit()
            .putFloat(KEY_LEVEL_ZERO_X, zero.xDeg.toFloat())
            .putFloat(KEY_LEVEL_ZERO_Y, zero.yDeg.toFloat())
            .apply()
    }

    fun clearLevelZero() {
        prefs.edit()
            .remove(KEY_LEVEL_ZERO_X)
            .remove(KEY_LEVEL_ZERO_Y)
            .apply()
    }

    private companion object {
        const val KEY_SOUND_OFFSET = "sound_offset_db"
        const val KEY_LEVEL_ZERO_X = "level_zero_x_deg"
        const val KEY_LEVEL_ZERO_Y = "level_zero_y_deg"
    }
}
