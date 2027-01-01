package com.zhunchi.ruler.data

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.util.Base64

/**
 * Compact, versioned encoding of the local measurement log.
 *
 * Keeping the codec pure makes it testable on the JVM. A malformed or truncated
 * value is treated as an empty log instead of crashing the app; records are
 * capped so a long-running installation cannot grow the preference unboundedly.
 */
object MeasurementLogCodec {
    const val MAX_RECORDS = 100
    private const val MAGIC = 0x5A433133
    private const val FORMAT_VERSION = 1

    fun encode(records: List<MeasurementRecord>): String {
        val limited = records.sortedByDescending { it.timestampMillis }.take(MAX_RECORDS)
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            out.writeInt(MAGIC)
            out.writeInt(FORMAT_VERSION)
            out.writeInt(limited.size)
            for (record in limited) {
                out.writeLong(record.timestampMillis)
                out.writeUTF(record.kind.name)
                out.writeUTF(record.valueText.take(MAX_FIELD_CHARS))
                out.writeUTF(record.detailText.take(MAX_FIELD_CHARS))
            }
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray())
    }

    fun decode(encoded: String?): List<MeasurementRecord> {
        if (encoded.isNullOrBlank()) return emptyList()
        return try {
            val bytes = Base64.getUrlDecoder().decode(encoded)
            DataInputStream(ByteArrayInputStream(bytes)).use { input ->
                if (input.readInt() != MAGIC) return emptyList()
                if (input.readInt() != FORMAT_VERSION) return emptyList()
                val count = input.readInt()
                if (count !in 0..MAX_RECORDS) return emptyList()
                val result = ArrayList<MeasurementRecord>(count)
                repeat(count) {
                    val timestamp = input.readLong()
                    val kindName = input.readUTF()
                    val kind = MeasurementKind.entries.firstOrNull { it.name == kindName }
                        ?: return emptyList()
                    val value = input.readUTF()
                    val detail = input.readUTF()
                    result.add(
                        MeasurementRecord(
                            timestampMillis = timestamp,
                            kind = kind,
                            valueText = value,
                            detailText = detail,
                        ),
                    )
                }
                result.sortedByDescending { it.timestampMillis }
            }
        } catch (_: IllegalArgumentException) {
            emptyList()
        } catch (_: EOFException) {
            emptyList()
        } catch (_: java.io.IOException) {
            emptyList()
        }
    }

    private const val MAX_FIELD_CHARS = 400
}
