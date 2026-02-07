package com.babytracker.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.babytracker.app.data.db.dao.*
import com.babytracker.app.data.db.entities.*

@Database(
    entities = [
        Baby::class,
        FeedingRecord::class,
        SleepRecord::class,
        DiaperRecord::class,
        GrowthRecord::class,
        MilestoneRecord::class,
        HealthRecord::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun babyDao(): BabyDao
    abstract fun feedingDao(): FeedingDao
    abstract fun sleepDao(): SleepDao
    abstract fun diaperDao(): DiaperDao
    abstract fun growthDao(): GrowthDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun healthDao(): HealthDao
}
