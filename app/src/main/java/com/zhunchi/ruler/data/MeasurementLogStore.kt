package com.zhunchi.ruler.data

import android.content.Context

class MeasurementLogStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(CalibrationStore.PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<MeasurementRecord> =
        MeasurementLogCodec.decode(prefs.getString(KEY_LOG, null))
            .sortedByDescending { it.timestampMillis }

    fun save(records: List<MeasurementRecord>) {
        prefs.edit()
            .putString(KEY_LOG, MeasurementLogCodec.encode(records))
            .apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_LOG).apply()
    }

    private companion object {
        const val KEY_LOG = "measurement_log_v1"
    }
}
