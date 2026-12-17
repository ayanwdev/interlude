package dev.ayanw.journalapp.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.time.Instant

internal fun Instant.toLocalDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
    java.time.Instant
        .ofEpochMilli(toEpochMilliseconds())
        .atZone(zoneId)
        .toLocalDate()

internal fun Instant.toLocalDateTime(zoneId: ZoneId = ZoneId.systemDefault()): LocalDateTime =
    java.time.Instant
        .ofEpochMilli(toEpochMilliseconds())
        .atZone(zoneId)
        .toLocalDateTime()
