package dev.ayanw.interlude.util

import java.security.SecureRandom
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val secureRandom = SecureRandom()

@OptIn(ExperimentalUuidApi::class)
internal fun generateUuidV7(createdAtEpochMillis: Long): String {
    val timestamp = createdAtEpochMillis and 0xFFFF_FFFF_FFFFL
    val bytes = ByteArray(16)
    bytes[0] = (timestamp ushr 40).toByte()
    bytes[1] = (timestamp ushr 32).toByte()
    bytes[2] = (timestamp ushr 24).toByte()
    bytes[3] = (timestamp ushr 16).toByte()
    bytes[4] = (timestamp ushr 8).toByte()
    bytes[5] = timestamp.toByte()
    val random = ByteArray(10).also(secureRandom::nextBytes)
    bytes[6] = ((random[0].toInt() and 0x0F) or 0x70).toByte()
    bytes[7] = random[1]
    bytes[8] = ((random[2].toInt() and 0x3F) or 0x80).toByte()
    for (i in 3..9) {
        bytes[i + 6] = random[i]
    }
    return Uuid.fromByteArray(bytes).toString()
}

@OptIn(ExperimentalUuidApi::class)
internal fun parseCanonicalUuid(value: String): String? {
    val uuid = runCatching { Uuid.parse(value) }.getOrNull() ?: return null
    return uuid.toString().takeIf { it == value }
}
