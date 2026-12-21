package dev.ayanw.interlude.util.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
@Dao
interface JournalEntryDao {
    @Query("SELECT * FROM journal_entries WHERE deletedAt IS NULL ORDER BY createdAt ASC, id ASC")
    fun observeAll(): Flow<List<JournalEntry>>

    @Query(
        """
        SELECT * FROM (
            SELECT * FROM journal_entries
            WHERE deletedAt IS NULL
            ORDER BY createdAt DESC, id DESC
            LIMIT :limit
        ) ORDER BY createdAt ASC, id ASC
        """,
    )
    fun observeRecent(limit: Int): Flow<List<JournalEntry>>

    @Query("SELECT COUNT(*) FROM journal_entries WHERE deletedAt IS NULL")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM journal_entries WHERE id = :id")
    suspend fun getById(id: Long): JournalEntry?

    @Query("SELECT * FROM journal_entries WHERE deletedAt IS NULL AND bookmarked = 1 ORDER BY createdAt DESC")
    fun observeBookmarked(): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun observeTrash(): Flow<List<JournalEntry>>

    @Insert
    suspend fun insert(entry: JournalEntry): Long

    @Update
    suspend fun update(entry: JournalEntry)

    @Delete
    suspend fun delete(entry: JournalEntry)

    @Query("UPDATE journal_entries SET deletedAt = :now WHERE id = :id")
    suspend fun softDelete(
        id: Long,
        now: Instant,
    )

    @Query("UPDATE journal_entries SET deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("UPDATE journal_entries SET bookmarked = :value WHERE id = :id")
    suspend fun setBookmarked(
        id: Long,
        value: Boolean,
    )

    @Query("DELETE FROM journal_entries WHERE deletedAt IS NOT NULL AND deletedAt < :cutoff")
    suspend fun purgeTrashBefore(cutoff: Instant)
}
