package com.zhunchi.ruler.data

/**
 * A physical object with a known dimension that the user can hold against the
 * screen during calibration.
 */
data class CalibrationReference(
    val id: String,
    val chipTitle: String,
    val stepTitle: String,
    val instruction: String,
    val referenceMm: Double,
    val valueLabel: String,
)

/**
 * ISO/IEC 7810 ID-1 cards (bank cards, Chinese ID cards, transit cards) are
 * 85.60 mm x 53.98 mm. A metric ruler is the alternative for people without one.
 */
val CalibrationReferences: List<CalibrationReference> = listOf(
    CalibrationReference(
        id = "card_long",
        chipTitle = "银行卡长边",
        stepTitle = "用银行卡长边校准",
        instruction = "把银行卡或身份证的长边贴齐两条标线，拖动橙色端点微调",
        referenceMm = 85.60,
        valueLabel = "85.60 mm",
    ),
    CalibrationReference(
        id = "card_short",
        chipTitle = "银行卡短边",
        stepTitle = "用银行卡短边校准",
        instruction = "把银行卡或身份证的短边贴齐两条标线，拖动橙色端点微调",
        referenceMm = 53.98,
        valueLabel = "53.98 mm",
    ),
    CalibrationReference(
        id = "ruler_5cm",
        chipTitle = "直尺 5 cm",
        stepTitle = "用直尺 5 cm 校准",
        instruction = "把直尺的 0 与 5 cm 刻度分别对准两条标线，拖动橙色端点微调",
        referenceMm = 50.00,
        valueLabel = "50.00 mm",
    ),
    CalibrationReference(
        id = "ruler_10cm",
        chipTitle = "直尺 10 cm",
        stepTitle = "用直尺 10 cm 校准",
        instruction = "把直尺的 0 与 10 cm 刻度分别对准两条标线，拖动橙色端点微调",
        referenceMm = 100.00,
        valueLabel = "100.00 mm",
    ),
)

/** Order in which the app picks a sensible reference when the user has not chosen one. */
val CalibrationReferencePreference: List<String> = listOf(
    "card_long",
    "ruler_10cm",
    "card_short",
    "ruler_5cm",
)

/**
 * A reference only fits if the nominal bar plus its drag handle and start cap
 * stay inside the calibration stage.
 */
fun CalibrationReference.fitsStage(
    pxPerMm: Float,
    availableSpanPx: Float,
    startPadPx: Float,
    endPadPx: Float,
): Boolean {
    val usable = availableSpanPx - startPadPx - endPadPx
    return usable > 0f && referenceMm.toFloat() * pxPerMm <= usable
}
