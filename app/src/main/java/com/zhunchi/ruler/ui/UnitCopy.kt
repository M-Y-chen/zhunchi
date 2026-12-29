package com.zhunchi.ruler.ui

import com.zhunchi.ruler.core.RulerUnit

/** Chinese product copy for each measurement unit. */
val RulerUnit.displayName: String
    get() = when (this) {
        RulerUnit.CENTIMETER -> "厘米"
        RulerUnit.MILLIMETER -> "毫米"
        RulerUnit.INCH -> "英寸"
        RulerUnit.FOOT -> "英尺"
        RulerUnit.MIL -> "密尔"
    }

/** The line shown under the ruler: unit name plus its smallest graduation. */
val RulerUnit.graduationSummary: String
    get() = when (this) {
        RulerUnit.CENTIMETER -> "厘米 · 最小分度 1 mm"
        RulerUnit.MILLIMETER -> "毫米 · 最小分度 1 mm"
        RulerUnit.INCH -> "英寸 · 最小分度 1/16 in"
        RulerUnit.FOOT -> "英尺 · 十进制，最小分度 0.01 ft"
        RulerUnit.MIL -> "密尔 · 最小分度 10 mil"
    }

/** Short explanation used in the about sheet and accessibility labels. */
val RulerUnit.longDescription: String
    get() = when (this) {
        RulerUnit.CENTIMETER -> "厘米（cm）— 每小格 1 mm，每大格 1 cm"
        RulerUnit.MILLIMETER -> "毫米（mm）— 每小格 1 mm，每大格 10 mm"
        RulerUnit.INCH -> "英寸（in）— 每小格 1/16 in，每大格 1 in"
        RulerUnit.FOOT -> "英尺（ft）— 十进制英尺，每小格 0.01 ft，每大格 0.1 ft"
        RulerUnit.MIL -> "密尔（mil）— 1 mil = 0.001 in = 0.0254 mm，每小格 10 mil，每大格 100 mil"
    }

/** Whether the scale should be described as decimal feet in the about sheet. */
val RulerUnit.isDecimalFoot: Boolean
    get() = this == RulerUnit.FOOT
