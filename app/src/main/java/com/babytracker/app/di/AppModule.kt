package com.babytracker.app.di

import android.content.Context
import androidx.room.Room
import com.babytracker.app.data.db.AppDatabase
import com.babytracker.app.data.db.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "baby_tracker_db"
        ).build()
    }

    @Provides
    fun provideBabyDao(db: AppDatabase): BabyDao = db.babyDao()

    @Provides
    fun provideFeedingDao(db: AppDatabase): FeedingDao = db.feedingDao()

    @Provides
    fun provideSleepDao(db: AppDatabase): SleepDao = db.sleepDao()

    @Provides
    fun provideDiaperDao(db: AppDatabase): DiaperDao = db.diaperDao()

    @Provides
    fun provideGrowthDao(db: AppDatabase): GrowthDao = db.growthDao()

    @Provides
    fun provideMilestoneDao(db: AppDatabase): MilestoneDao = db.milestoneDao()

    @Provides
    fun provideHealthDao(db: AppDatabase): HealthDao = db.healthDao()
}
