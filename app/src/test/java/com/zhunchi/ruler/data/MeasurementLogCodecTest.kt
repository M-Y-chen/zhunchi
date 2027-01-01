package com.zhunchi.ruler.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MeasurementLogCodecTest {
    private val sample = listOf(
        MeasurementRecord(
            timestampMillis = 1_800_000_000_123L,
            kind = MeasurementKind.SOUND,
            valueText = "52.4 dB",
            detailText = "峰值 68.0 dB · 平均 49.1 dB · 参考级读数",
        ),
        MeasurementRecord(
            timestampMillis = 1_800_000_001_456L,
            kind = MeasurementKind.RULER,
            valueText = "3.00 cm",
            detailText = "A→B · ≈ 30.0 mm · 已校准",
        ),
        MeasurementRecord(
            timestampMillis = 1_800_000_002_789L,
            kind = MeasurementKind.MAGNETIC,
            valueText = "48.2 μT",
            detailText = "X 23.4 · Y 31.0 · Z 28.1 μT",
        ),
        MeasurementRecord(
            timestampMillis = 1_800_000_003_001L,
            kind = MeasurementKind.LEVEL,
            valueText = "0.8°",
            detailText = "左右 0.5° · 前后 0.6°",
        ),
    )

    @Test
    fun roundTripPreservesChineseTextAndOrdering() {
        val encoded = MeasurementLogCodec.encode(sample)
        val decoded = MeasurementLogCodec.decode(encoded)
        assertEquals(sample.sortedByDescending { it.timestampMillis }, decoded)
        assertEquals(4, decoded.size)
        assertEquals("分贝", decoded.first { it.kind == MeasurementKind.SOUND }.kind.label)
        assertTrue(decoded.first { it.kind == MeasurementKind.SOUND }.detailText.contains("参考级"))
    }

    @Test
    fun emptyAndNullValuesDecodeAsEmpty() {
        assertEquals(emptyList<MeasurementRecord>(), MeasurementLogCodec.decode(null))
        assertEquals(emptyList<MeasurementRecord>(), MeasurementLogCodec.decode(""))
        assertEquals(emptyList<MeasurementRecord>(), MeasurementLogCodec.decode("not-base64"))
        assertEquals(emptyList<MeasurementRecord>(), MeasurementLogCodec.decode("AAAA"))
    }

    @Test
    fun encodeCapsTheLogAtTheMaximumSize() {
        val many = (0 until MeasurementLogCodec.MAX_RECORDS + 25).map { index ->
            MeasurementRecord(
                timestampMillis = 1_800_000_000_000L + index,
                kind = MeasurementKind.LEVEL,
                valueText = "$index°",
                detailText = "sample $index",
            )
        }
        val decoded = MeasurementLogCodec.decode(MeasurementLogCodec.encode(many))
        assertEquals(MeasurementLogCodec.MAX_RECORDS, decoded.size)
        assertEquals(1_800_000_000_124L, decoded.first().timestampMillis)
    }

    @Test
    fun corruptOrTruncatedPayloadNeverThrows() {
        val encoded = MeasurementLogCodec.encode(sample)
        for (cut in listOf(1, 2, 5, encoded.length / 2)) {
            val truncated = encoded.take(cut)
            assertTrue(MeasurementLogCodec.decode(truncated).size <= sample.size)
        }
        assertTrue(MeasurementLogCodec.decode(encoded.dropLast(1) + "!").isEmpty())
    }
}
