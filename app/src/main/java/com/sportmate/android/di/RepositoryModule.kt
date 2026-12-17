package com.sportmate.android.di

import com.sportmate.android.data.local.SecureSessionStorage
import com.sportmate.android.data.local.SessionStorage
import com.sportmate.android.data.repository.AuthRepositoryImpl
import com.sportmate.android.data.repository.GeographyRepositoryImpl
import com.sportmate.android.domain.repository.AuthRepository
import com.sportmate.android.domain.repository.GeographyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindSessionStorage(implementation: SecureSessionStorage): SessionStorage

    @Binds
    @Singleton
    abstract fun bindAuthRepository(implementation: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindGeographyRepository(implementation: GeographyRepositoryImpl): GeographyRepository
}
