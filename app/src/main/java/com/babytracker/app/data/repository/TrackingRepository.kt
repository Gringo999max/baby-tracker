package com.babytracker.app.data.repository

import com.babytracker.app.data.db.dao.*
import com.babytracker.app.data.db.entities.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackingRepository @Inject constructor(
    private val feedingDao: FeedingDao,
    private val sleepDao: SleepDao,
    private val diaperDao: DiaperDao,
    private val growthDao: GrowthDao,
    private val milestoneDao: MilestoneDao,
    private val healthDao: HealthDao
) {
    // ---- Feeding ----
    suspend fun addFeeding(record: FeedingRecord): Long = feedingDao.insert(record)
    suspend fun updateFeeding(record: FeedingRecord) = feedingDao.update(record)
    suspend fun deleteFeeding(record: FeedingRecord) = feedingDao.delete(record)
    fun getFeedingsForBaby(babyId: Long): Flow<List<FeedingRecord>> = feedingDao.getAllForBaby(babyId)
    fun getLastFeeding(babyId: Long): Flow<FeedingRecord?> = feedingDao.getLastFeeding(babyId)
    fun getFeedingsForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<List<FeedingRecord>> =
        feedingDao.getFeedingsForDay(babyId, startOfDay, endOfDay)
    fun getFeedingCountForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<Int> =
        feedingDao.getFeedingCountForDay(babyId, startOfDay, endOfDay)
    suspend fun getRunningFeedingTimer(babyId: Long): FeedingRecord? = feedingDao.getRunningTimer(babyId)
    suspend fun getFeedingsInRange(babyId: Long, start: Long, end: Long): List<FeedingRecord> =
        feedingDao.getFeedingsInRange(babyId, start, end)

    // ---- Sleep ----
    suspend fun addSleep(record: SleepRecord): Long = sleepDao.insert(record)
    suspend fun updateSleep(record: SleepRecord) = sleepDao.update(record)
    suspend fun deleteSleep(record: SleepRecord) = sleepDao.delete(record)
    fun getSleepsForBaby(babyId: Long): Flow<List<SleepRecord>> = sleepDao.getAllForBaby(babyId)
    fun getLastSleep(babyId: Long): Flow<SleepRecord?> = sleepDao.getLastSleep(babyId)
    fun getSleepsForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<List<SleepRecord>> =
        sleepDao.getSleepsForDay(babyId, startOfDay, endOfDay)
    suspend fun getInProgressSleep(babyId: Long): SleepRecord? = sleepDao.getInProgressSleep(babyId)
    fun getTotalSleepForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<Long?> =
        sleepDao.getTotalSleepForDay(babyId, startOfDay, endOfDay)
    suspend fun getSleepsInRange(babyId: Long, start: Long, end: Long): List<SleepRecord> =
        sleepDao.getSleepsInRange(babyId, start, end)

    // ---- Diaper ----
    suspend fun addDiaper(record: DiaperRecord): Long = diaperDao.insert(record)
    suspend fun updateDiaper(record: DiaperRecord) = diaperDao.update(record)
    suspend fun deleteDiaper(record: DiaperRecord) = diaperDao.delete(record)
    fun getDiapersForBaby(babyId: Long): Flow<List<DiaperRecord>> = diaperDao.getAllForBaby(babyId)
    fun getLastDiaper(babyId: Long): Flow<DiaperRecord?> = diaperDao.getLastDiaper(babyId)
    fun getDiapersForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<List<DiaperRecord>> =
        diaperDao.getDiapersForDay(babyId, startOfDay, endOfDay)
    fun getDiaperCountForDay(babyId: Long, startOfDay: Long, endOfDay: Long): Flow<Int> =
        diaperDao.getDiaperCountForDay(babyId, startOfDay, endOfDay)
    suspend fun getDiapersInRange(babyId: Long, start: Long, end: Long): List<DiaperRecord> =
        diaperDao.getDiapersInRange(babyId, start, end)

    // ---- Growth ----
    suspend fun addGrowth(record: GrowthRecord): Long = growthDao.insert(record)
    suspend fun updateGrowth(record: GrowthRecord) = growthDao.update(record)
    suspend fun deleteGrowth(record: GrowthRecord) = growthDao.delete(record)
    fun getGrowthForBaby(babyId: Long): Flow<List<GrowthRecord>> = growthDao.getAllForBaby(babyId)
    fun getLatestGrowth(babyId: Long): Flow<GrowthRecord?> = growthDao.getLatestGrowth(babyId)
    fun getGrowthHistory(babyId: Long): Flow<List<GrowthRecord>> = growthDao.getGrowthHistory(babyId)

    // ---- Milestones ----
    suspend fun addMilestone(record: MilestoneRecord): Long = milestoneDao.insert(record)
    suspend fun addMilestones(records: List<MilestoneRecord>) = milestoneDao.insertAll(records)
    suspend fun updateMilestone(record: MilestoneRecord) = milestoneDao.update(record)
    suspend fun deleteMilestone(record: MilestoneRecord) = milestoneDao.delete(record)
    fun getMilestonesForBaby(babyId: Long): Flow<List<MilestoneRecord>> = milestoneDao.getAllForBaby(babyId)
    fun getAchievedMilestones(babyId: Long): Flow<List<MilestoneRecord>> = milestoneDao.getAchievedMilestones(babyId)
    fun getUpcomingMilestones(babyId: Long): Flow<List<MilestoneRecord>> = milestoneDao.getUpcomingMilestones(babyId)
    suspend fun getMilestoneCount(babyId: Long): Int = milestoneDao.getMilestoneCount(babyId)

    // ---- Health ----
    suspend fun addHealth(record: HealthRecord): Long = healthDao.insert(record)
    suspend fun updateHealth(record: HealthRecord) = healthDao.update(record)
    suspend fun deleteHealth(record: HealthRecord) = healthDao.delete(record)
    fun getHealthForBaby(babyId: Long): Flow<List<HealthRecord>> = healthDao.getAllForBaby(babyId)
    fun getHealthByType(babyId: Long, type: HealthType): Flow<List<HealthRecord>> = healthDao.getByType(babyId, type)
    fun getLastTemperature(babyId: Long): Flow<HealthRecord?> = healthDao.getLastTemperature(babyId)
    fun getVaccineHistory(babyId: Long): Flow<List<HealthRecord>> = healthDao.getVaccineHistory(babyId)
}
