package com.babytracker.app.data.repository

import com.babytracker.app.data.db.dao.BabyDao
import com.babytracker.app.data.db.entities.Baby
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BabyRepository @Inject constructor(
    private val babyDao: BabyDao
) {
    fun getActiveBabies(): Flow<List<Baby>> = babyDao.getActiveBabies()

    fun getBabyById(id: Long): Flow<Baby?> = babyDao.getBabyByIdFlow(id)

    suspend fun addBaby(baby: Baby): Long = babyDao.insert(baby)

    suspend fun updateBaby(baby: Baby) = babyDao.update(baby)

    suspend fun deleteBaby(baby: Baby) = babyDao.delete(baby)

    suspend fun getActiveBabyCount(): Int = babyDao.getActiveBabyCount()
}
