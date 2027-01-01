package com.zhunchi.ruler.data

enum class MeasurementKind(val label: String) {
    RULER("直尺"),
    SOUND("分贝"),
    MAGNETIC("磁场"),
    LEVEL("水平仪"),
}

/** One locally saved reading. No account, network or external storage is involved. */
data class MeasurementRecord(
    val timestampMillis: Long,
    val kind: MeasurementKind,
    val valueText: String,
    val detailText: String,
)
