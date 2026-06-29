package com.sancasite.pneumotrack.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecording(recording: RecordingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResult(result: ResultEntity)

    @Query("UPDATE recordings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: RecordingStatus)

    @Query("SELECT * FROM recordings WHERE id = :id")
    suspend fun getRecording(id: String): RecordingEntity?

    @Query("DELETE FROM recordings WHERE id = :id")
    suspend fun deleteRecording(id: String)

    @Query("SELECT COUNT(*) FROM recordings")
    fun observeCount(): Flow<Int>

    /** Newest first — backs both the Home "last recording" card and the full list. */
    @Transaction
    @Query("SELECT * FROM recordings ORDER BY createdAt DESC")
    fun observeAllWithResult(): Flow<List<RecordingWithResult>>

    @Transaction
    @Query("SELECT * FROM recordings ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestWithResult(): Flow<RecordingWithResult?>

    @Transaction
    @Query("SELECT * FROM recordings WHERE id = :id")
    fun observeWithResult(id: String): Flow<RecordingWithResult?>
}
