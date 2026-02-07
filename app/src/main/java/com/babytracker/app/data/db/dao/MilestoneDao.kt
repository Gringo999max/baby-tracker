package com.babytracker.app.data.db.dao

import androidx.room.*
import com.babytracker.app.data.db.entities.MilestoneCategory
import com.babytracker.app.data.db.entities.MilestoneRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface MilestoneDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: MilestoneRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<MilestoneRecord>)

    @Update
    suspend fun update(record: MilestoneRecord)

    @Delete
    suspend fun delete(record: MilestoneRecord)

    @Query("SELECT * FROM milestone_records WHERE babyId = :babyId ORDER BY expectedAgeMonths ASC")
    fun getAllForBaby(babyId: Long): Flow<List<MilestoneRecord>>

    @Query("SELECT * FROM milestone_records WHERE babyId = :babyId AND isAchieved = 1 ORDER BY achievedDate DESC")
    fun getAchievedMilestones(babyId: Long): Flow<List<MilestoneRecord>>

    @Query("SELECT * FROM milestone_records WHERE babyId = :babyId AND isAchieved = 0 ORDER BY expectedAgeMonths ASC")
    fun getUpcomingMilestones(babyId: Long): Flow<List<MilestoneRecord>>

    @Query("SELECT * FROM milestone_records WHERE babyId = :babyId AND category = :category ORDER BY expectedAgeMonths ASC")
    fun getMilestonesByCategory(babyId: Long, category: MilestoneCategory): Flow<List<MilestoneRecord>>

    @Query("SELECT COUNT(*) FROM milestone_records WHERE babyId = :babyId")
    suspend fun getMilestoneCount(babyId: Long): Int
}
