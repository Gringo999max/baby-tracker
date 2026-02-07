package com.babytracker.app.data.db.dao

import androidx.room.*
import com.babytracker.app.data.db.entities.DiaperRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaperDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: DiaperRecord): Long

    @Update
    suspend fun update(record: DiaperRecord)

    @Delete
    suspend fun delete(record: DiaperRecord)

    @Query("SELECT * FROM diaper_records WHERE babyId = :babyId ORDER BY timestamp DESC")
    fun getAllForBaby(babyId: Long): Flow<List<DiaperRecord>>

    @Query("SELECT * FROM diaper_records WHERE babyId = :babyId ORDER BY timestamp DESC LIMIT 1")
    fun getLastDiaper(babyId: Long): Flow<DiaperRecord?>

    @Query("SELECT * FROM diaper_records WHERE babyId = :babyId AND timestamp >= :startOfDay AND timestamp < :endOfDay ORDER BY timestamp DESC")
    fun getDiapersForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<List<DiaperRecord>>

    @Query("SELECT COUNT(*) FROM diaper_records WHERE babyId = :babyId AND timestamp >= :startOfDay AND timestamp < :endOfDay")
    fun getDiaperCountForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<Int>

    @Query("SELECT * FROM diaper_records WHERE babyId = :babyId AND timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC")
    suspend fun getDiapersInRange(babyId: Long, start: Long, end: Long): List<DiaperRecord>
}
