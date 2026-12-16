package dev.ayanw.journalapp

import java.time.LocalDateTime

data class JournalEntry(
    val content: String, // max 512
    val moods: List<Mood>, // max 2
    val createdAt: LocalDateTime = LocalDateTime.now(),
)
