package dev.ayanw.journalapp.util.db

import androidx.room.TypeConverter
import dev.ayanw.journalapp.util.MoodList
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class Converters {
    @TypeConverter
    fun fromMoodList(moodLists: List<MoodList>): String = moodLists.joinToString(separator = ",") { it.id.toString() }

    @TypeConverter
    fun toMoodList(value: String): List<MoodList> =
        if (value.isBlank()) {
            emptyList()
        } else {
            value.split(",").mapNotNull { it.toIntOrNull()?.let(MoodList::fromId) }
        }

    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilliseconds()

    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let(Instant::fromEpochMilliseconds)
}
