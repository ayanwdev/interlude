package dev.ayanw.interlude.util.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.ayanw.interlude.util.MoodList
import dev.ayanw.interlude.util.generateUuidV7
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
@Entity(tableName = "journal_entries", indices = [Index("createdAt")])
data class JournalEntry(
    val content: String,
    val moodList: List<MoodList> = emptyList(),
    val createdAt: Instant = Clock.System.now(),
    val updatedAt: Instant = createdAt,
    val deletedAt: Instant? = null,
    val bookmarked: Boolean = false,
    @PrimaryKey val id: String = generateUuidV7(createdAt.toEpochMilliseconds()),
)
