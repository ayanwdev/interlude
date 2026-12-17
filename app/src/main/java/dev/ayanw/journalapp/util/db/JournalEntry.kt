package dev.ayanw.journalapp.util.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.ayanw.journalapp.util.MoodList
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
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
)
