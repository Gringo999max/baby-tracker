package com.babytracker.app.data.db.dao

import androidx.room.*
import com.babytracker.app.data.db.entities.FeedingRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: FeedingRecord): Long

    @Update
    suspend fun update(record: FeedingRecord)

    @Delete
    suspend fun delete(record: FeedingRecord)

    @Query("SELECT * FROM feeding_records WHERE babyId = :babyId ORDER BY timestamp DESC")
    fun getAllForBaby(babyId: Long): Flow<List<FeedingRecord>>

    @Query("SELECT * FROM feeding_records WHERE babyId = :babyId ORDER BY timestamp DESC LIMIT 1")
    fun getLastFeeding(babyId: Long): Flow<FeedingRecord?>

    @Query("SELECT * FROM feeding_records WHERE babyId = :babyId AND timestamp >= :startOfDay AND timestamp < :endOfDay ORDER BY timestamp DESC")
    fun getFeedingsForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<List<FeedingRecord>>

    @Query("SELECT COUNT(*) FROM feeding_records WHERE babyId = :babyId AND timestamp >= :startOfDay AND timestamp < :endOfDay")
    fun getFeedingCountForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<Int>

    @Query("SELECT * FROM feeding_records WHERE babyId = :babyId AND isTimerRunning = 1 LIMIT 1")
    suspend fun getRunningTimer(babyId: Long): FeedingRecord?

    @Query("SELECT * FROM feeding_records WHERE babyId = :babyId AND timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC")
    suspend fun getFeedingsInRange(babyId: Long, start: Long, end: Long): List<FeedingRecord>
}
