package dev.ayanw.journalapp

import java.time.LocalDateTime

data class JournalEntry(
    val content: String,
    val moods: List<Mood>,
    val createdAt: LocalDateTime = LocalDateTime.now(),
)
