package com.sportmate.android.di

import com.sportmate.android.data.local.SecureSessionStorage
import com.sportmate.android.data.local.SessionStorage
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.repository.AccountRepositoryImpl
import com.sportmate.android.data.repository.AccountSessionCoordinator
import com.sportmate.android.data.repository.AuthRepositoryImpl
import com.sportmate.android.data.repository.EventHistoryRepositoryImpl
import com.sportmate.android.data.repository.EventRepositoryImpl
import com.sportmate.android.data.repository.GeographyRepositoryImpl
import com.sportmate.android.data.repository.NotificationRepositoryImpl
import com.sportmate.android.data.repository.ParticipantRepositoryImpl
import com.sportmate.android.data.repository.RegistrationRepositoryImpl
import com.sportmate.android.data.repository.SportRepositoryImpl
import com.sportmate.android.data.repository.ThemeRepositoryImpl
import com.sportmate.android.domain.repository.AccountRepository
import com.sportmate.android.domain.repository.AuthRepository
import com.sportmate.android.domain.repository.EventCreationRepository
import com.sportmate.android.domain.repository.EventManagementRepository
import com.sportmate.android.domain.repository.EventHistoryRepository
import com.sportmate.android.domain.repository.EventRepository
import com.sportmate.android.domain.repository.GeographyRepository
import com.sportmate.android.domain.repository.NotificationRepository
import com.sportmate.android.domain.repository.ParticipantRepository
import com.sportmate.android.domain.repository.RegistrationRepository
import com.sportmate.android.domain.repository.SessionMutationMonitor
import com.sportmate.android.domain.repository.SportRepository
import com.sportmate.android.domain.repository.ThemeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindEventHistoryRepository(implementation: EventHistoryRepositoryImpl): EventHistoryRepository

    @Binds
    @Singleton
    abstract fun bindSessionStorage(implementation: SecureSessionStorage): SessionStorage

    @Binds
    abstract fun bindAuthRepository(implementation: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindAuthenticatedExecutor(implementation: AuthRepositoryImpl): AuthenticatedRequestExecutor

    @Binds
    abstract fun bindAccountSession(implementation: AuthRepositoryImpl): AccountSessionCoordinator

    @Binds
    abstract fun bindSessionMutationMonitor(implementation: AuthRepositoryImpl): SessionMutationMonitor

    @Binds
    @Singleton
    abstract fun bindGeographyRepository(implementation: GeographyRepositoryImpl): GeographyRepository
    @Binds
    @Singleton
    abstract fun bindSportRepository(implementation: SportRepositoryImpl): SportRepository

    @Binds
    abstract fun bindEventRepository(implementation: EventRepositoryImpl): EventRepository

    @Binds
    abstract fun bindEventCreationRepository(implementation: EventRepositoryImpl): EventCreationRepository
    @Binds
    @Singleton
    abstract fun bindRegistrationRepository(implementation: RegistrationRepositoryImpl): RegistrationRepository

    @Binds
    abstract fun bindEventManagementRepository(implementation: EventRepositoryImpl): EventManagementRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(implementation: AccountRepositoryImpl): AccountRepository

    @Binds
    abstract fun bindThemeRepository(implementation: ThemeRepositoryImpl): ThemeRepository

    @Binds
    abstract fun bindParticipantRepository(implementation: ParticipantRepositoryImpl): ParticipantRepository

    @Binds
    abstract fun bindNotificationRepository(implementation: NotificationRepositoryImpl): NotificationRepository
}
