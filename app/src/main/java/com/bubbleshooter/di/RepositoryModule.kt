package com.bubbleshooter.di

import com.bubbleshooter.data.repository.ChallengeRepositoryImpl
import com.bubbleshooter.data.repository.GameRepositoryImpl
import com.bubbleshooter.data.repository.PreferencesRepositoryImpl
import com.bubbleshooter.data.repository.ProgressionRepositoryImpl
import com.bubbleshooter.domain.repository.ChallengeRepository
import com.bubbleshooter.domain.repository.GameRepository
import com.bubbleshooter.domain.repository.PreferencesRepository
import com.bubbleshooter.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
