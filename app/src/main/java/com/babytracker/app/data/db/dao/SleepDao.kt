package com.babytracker.app.data.db.dao

import androidx.room.*
import com.babytracker.app.data.db.entities.SleepRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: SleepRecord): Long

    @Update
    suspend fun update(record: SleepRecord)

    @Delete
    suspend fun delete(record: SleepRecord)

    @Query("SELECT * FROM sleep_records WHERE babyId = :babyId ORDER BY startTime DESC")
    fun getAllForBaby(babyId: Long): Flow<List<SleepRecord>>

    @Query("SELECT * FROM sleep_records WHERE babyId = :babyId ORDER BY startTime DESC LIMIT 1")
    fun getLastSleep(babyId: Long): Flow<SleepRecord?>

    @Query("SELECT * FROM sleep_records WHERE babyId = :babyId AND startTime >= :startOfDay AND startTime < :endOfDay ORDER BY startTime DESC")
    fun getSleepsForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<List<SleepRecord>>

    @Query("SELECT * FROM sleep_records WHERE babyId = :babyId AND isInProgress = 1 LIMIT 1")
    suspend fun getInProgressSleep(babyId: Long): SleepRecord?

    @Query("SELECT * FROM sleep_records WHERE babyId = :babyId AND startTime >= :start AND startTime < :end ORDER BY startTime DESC")
    suspend fun getSleepsInRange(babyId: Long, start: Long, end: Long): List<SleepRecord>

    @Query("SELECT SUM(CASE WHEN endTime IS NOT NULL THEN endTime - startTime ELSE 0 END) FROM sleep_records WHERE babyId = :babyId AND startTime >= :startOfDay AND startTime < :endOfDay")
    fun getTotalSleepForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<Long?>
}
