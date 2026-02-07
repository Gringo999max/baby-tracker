package com.babytracker.app.data.db.dao

import androidx.room.*
import com.babytracker.app.data.db.entities.GrowthRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface GrowthDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: GrowthRecord): Long

    @Update
    suspend fun update(record: GrowthRecord)

    @Delete
    suspend fun delete(record: GrowthRecord)

    @Query("SELECT * FROM growth_records WHERE babyId = :babyId ORDER BY date DESC")
    fun getAllForBaby(babyId: Long): Flow<List<GrowthRecord>>

    @Query("SELECT * FROM growth_records WHERE babyId = :babyId ORDER BY date DESC LIMIT 1")
    fun getLatestGrowth(babyId: Long): Flow<GrowthRecord?>

    @Query("SELECT * FROM growth_records WHERE babyId = :babyId ORDER BY date ASC")
    fun getGrowthHistory(babyId: Long): Flow<List<GrowthRecord>>
}
