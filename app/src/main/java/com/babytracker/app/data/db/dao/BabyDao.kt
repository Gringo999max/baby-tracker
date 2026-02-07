package com.babytracker.app.data.db.dao

import androidx.room.*
import com.babytracker.app.data.db.entities.Baby
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(baby: Baby): Long

    @Update
    suspend fun update(baby: Baby)

    @Delete
    suspend fun delete(baby: Baby)

    @Query("SELECT * FROM babies WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveBabies(): Flow<List<Baby>>

    @Query("SELECT * FROM babies WHERE id = :id")
    suspend fun getBabyById(id: Long): Baby?

    @Query("SELECT * FROM babies WHERE id = :id")
    fun getBabyByIdFlow(id: Long): Flow<Baby?>

    @Query("SELECT COUNT(*) FROM babies WHERE isActive = 1")
    suspend fun getActiveBabyCount(): Int
}
