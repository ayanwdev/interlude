package dev.ayanw.interlude.util

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class UuidV7Test {
    @Test
    fun generateUuidV7_encodesTimestampVersionAndVariant() {
        val createdAtEpochMillis = 1_700_000_000_123L
        val id = generateUuidV7(createdAtEpochMillis)
        val bytes = Uuid.parse(id).toByteArray()

        val timestamp =
            ((bytes[0].toLong() and 0xFF) shl 40) or
                ((bytes[1].toLong() and 0xFF) shl 32) or
                ((bytes[2].toLong() and 0xFF) shl 24) or
                ((bytes[3].toLong() and 0xFF) shl 16) or
                ((bytes[4].toLong() and 0xFF) shl 8) or
                (bytes[5].toLong() and 0xFF)

        assertEquals(createdAtEpochMillis, timestamp)
        assertEquals(7, (bytes[6].toInt() and 0xF0) ushr 4)
        assertEquals(0x80, bytes[8].toInt() and 0xC0)
        assertEquals(36, id.length)
    }
}
