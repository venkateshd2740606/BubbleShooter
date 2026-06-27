package com.bubbleshooter.di

import android.content.Context
import androidx.room.Room
import com.bubbleshooter.data.local.database.BubbleShooterDatabase
import com.bubbleshooter.data.local.database.dao.AchievementDao
import com.bubbleshooter.data.local.database.dao.ChallengeDao
import com.bubbleshooter.data.local.database.dao.EconomyDao
import com.bubbleshooter.data.local.database.dao.GameDao
import com.bubbleshooter.data.local.database.dao.ProfileDao
import com.bubbleshooter.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BubbleShooterDatabase =
        Room.databaseBuilder(context, BubbleShooterDatabase::class.java, "bubbleshooter.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: BubbleShooterDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: BubbleShooterDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: BubbleShooterDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: BubbleShooterDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: BubbleShooterDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: BubbleShooterDatabase): ProfileDao = db.profileDao()
}
