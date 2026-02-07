package com.babytracker.app.data.db.dao

import androidx.room.*
import com.babytracker.app.data.db.entities.HealthRecord
import com.babytracker.app.data.db.entities.HealthType
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: HealthRecord): Long

    @Update
    suspend fun update(record: HealthRecord)

    @Delete
    suspend fun delete(record: HealthRecord)

    @Query("SELECT * FROM health_records WHERE babyId = :babyId ORDER BY timestamp DESC")
    fun getAllForBaby(babyId: Long): Flow<List<HealthRecord>>

    @Query("SELECT * FROM health_records WHERE babyId = :babyId AND type = :type ORDER BY timestamp DESC")
    fun getByType(babyId: Long, type: HealthType): Flow<List<HealthRecord>>

    @Query("SELECT * FROM health_records WHERE babyId = :babyId AND type = 'TEMPERATURE' ORDER BY timestamp DESC LIMIT 1")
    fun getLastTemperature(babyId: Long): Flow<HealthRecord?>

    @Query("SELECT * FROM health_records WHERE babyId = :babyId AND type = 'VACCINE' ORDER BY timestamp DESC")
    fun getVaccineHistory(babyId: Long): Flow<List<HealthRecord>>
}
