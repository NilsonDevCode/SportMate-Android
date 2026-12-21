package com.sportmate.android.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.R
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.ThemePreference
import com.sportmate.android.domain.repository.AccountRepository
import com.sportmate.android.domain.repository.AuthRepository
import com.sportmate.android.domain.repository.GeographyRepository
import com.sportmate.android.domain.repository.ThemeRepository
import com.sportmate.android.domain.usecase.ChangePasswordUseCase
import com.sportmate.android.domain.usecase.DeleteAccountUseCase
import com.sportmate.android.domain.usecase.RefreshProfileUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.domain.usecase.ThemeUseCase
import com.sportmate.android.domain.usecase.UpdateProfileUseCase
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileEditor
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    @Test
    fun profileIsRefreshedFromSessionAndThemeFollowsRepository() = runTest {
        withModel { model, backend ->
            assertEquals(ProfileTestFixtures.citizen, model.uiState.value.citizen)
            assertEquals(1, backend.refreshCalls)
            model.onAction(ProfileAction.ThemeChanged(false))
            runCurrent()
            assertEquals(ThemePreference.Ready(false), backend.preference.value)
            assertFalse(model.uiState.value.darkTheme)
            assertEquals(1, backend.themeCalls)
        }
    }

    @Test
    fun unavailableAppearanceCannotBeOverwrittenByDefault() = runTest {
        withModel { model, backend ->
            backend.preference.value = ThemePreference.Unavailable
            runCurrent()
            assertEquals(ThemePreference.Unavailable, model.uiState.value.themePreference)
            model.onAction(ProfileAction.ThemeChanged(false))
            runCurrent()
            assertEquals(0, backend.themeCalls)
            backend.preference.value = ThemePreference.Ready(false)
            runCurrent()
            assertFalse(model.uiState.value.darkTheme)
        }
    }

    @Test
    fun duplicateSaveUsesSingleWriteAndPublishesServerProfile() = runTest {
        withModel { model, backend ->
            model.onAction(ProfileAction.OpenEditor(ProfileEditor.PERSONAL))
            model.onAction(ProfileAction.FirstNameChanged("Updated"))
            backend.release = CompletableDeferred()
            model.onAction(ProfileAction.Submit)
            model.onAction(ProfileAction.Submit)
            runCurrent()
            assertEquals(listOf(ProfileUpdateBo(firstName = "Updated")), backend.updates)
            assertTrue(model.uiState.value.submission.isWorking)
            backend.release?.complete(Unit)
            runCurrent()
            assertEquals(ProfileTestFixtures.updated, model.uiState.value.citizen)
            assertEquals(ProfileEditor.NONE, model.uiState.value.draft.editor)
            assertEquals(R.string.profile_saved, model.uiState.value.submission.messageRes)
            assertEquals(1, backend.updates.size)
        }
    }

    @Test
    fun uncertainUpdateRequiresServerRefreshBeforeAnotherSave() = runTest {
        withModel { model, backend ->
            backend.failure = NetworkFailure(NetworkFailure.Kind.TIMEOUT)
            model.onAction(ProfileAction.OpenEditor(ProfileEditor.PERSONAL))
            model.onAction(ProfileAction.FirstNameChanged("Updated"))
            model.onAction(ProfileAction.Submit)
            runCurrent()
            assertTrue(model.uiState.value.submission.needsReload)
            model.onAction(ProfileAction.Submit)
            runCurrent()
            assertEquals(1, backend.updates.size)
            backend.failure = null
            backend.serverProfile = ProfileTestFixtures.updated
            model.onAction(ProfileAction.Refresh)
            runCurrent()
            assertFalse(model.uiState.value.submission.needsReload)
            assertEquals(ProfileTestFixtures.updated, model.uiState.value.citizen)
            assertEquals(1, backend.updates.size)
        }
    }

    @Test
    fun obsoleteGeographySearchIsCancelled() = runTest {
        withModel { model, backend ->
            model.onAction(ProfileAction.OpenEditor(ProfileEditor.PERSONAL))
            model.onAction(ProfileAction.LocationQueryChanged("Old query"))
            model.onAction(ProfileAction.SearchLocations())
            runCurrent()
            model.onAction(ProfileAction.LocationQueryChanged("Elche"))
            model.onAction(ProfileAction.SearchLocations())
            runCurrent()
            assertTrue(backend.oldSearchCancelled)
            assertEquals(listOf("Old query", "Elche"), backend.queries)
            assertEquals(listOf(ProfileTestFixtures.residence), model.uiState.value.locations?.results)
            model.onAction(ProfileAction.SelectLocation(ProfileTestFixtures.residence))
            runCurrent()
            assertNull(model.uiState.value.locations)
            assertEquals(ProfileTestFixtures.residence, model.uiState.value.draft.form.location)
        }
    }

    @Test
    fun passwordMismatchDoesNotWriteAndSubmissionClearsCredentials() = runTest {
        withModel { model, backend ->
            model.onAction(ProfileAction.OpenEditor(ProfileEditor.PASSWORD))
            model.onAction(ProfileAction.CurrentPasswordChanged(ProfileTestFixtures.CURRENT_PASSWORD))
            model.onAction(ProfileAction.NewPasswordChanged(ProfileTestFixtures.NEW_PASSWORD))
            model.onAction(ProfileAction.ConfirmationChanged("Mismatch123!"))
            model.onAction(ProfileAction.Submit)
            runCurrent()
            assertEquals(R.string.register_password_mismatch, model.uiState.value.submission.errorRes)
            assertEquals(0, backend.passwordCalls)
            model.onAction(ProfileAction.ConfirmationChanged(ProfileTestFixtures.NEW_PASSWORD))
            model.onAction(ProfileAction.Submit)
            model.onAction(ProfileAction.Submit)
            runCurrent()
            assertEquals(1, backend.passwordCalls)
            assertTrue(model.uiState.value.draft.credentials.currentPassword.isEmpty())
            assertTrue(model.uiState.value.draft.credentials.newPassword.isEmpty())
            assertNull(model.uiState.value.citizen)
        }
    }

    @Test
    fun deleteRequiresExplicitConfirmationAndCannotBeSubmittedTwice() = runTest {
        withModel { model, backend ->
            model.onAction(ProfileAction.OpenEditor(ProfileEditor.DELETE))
            model.onAction(ProfileAction.CurrentPasswordChanged(ProfileTestFixtures.CURRENT_PASSWORD))
            model.onAction(ProfileAction.Submit)
            runCurrent()
            assertEquals(R.string.profile_confirm_deletion_required, model.uiState.value.submission.errorRes)
            assertEquals(0, backend.deleteCalls)
            model.onAction(ProfileAction.ConfirmDeletion(true))
            model.onAction(ProfileAction.Submit)
            model.onAction(ProfileAction.Submit)
            runCurrent()
            assertEquals(1, backend.deleteCalls)
            assertNull(model.uiState.value.citizen)
        }
    }

    private suspend fun TestScope.withModel(block: suspend TestScope.(ProfileViewModel, FakeBackend) -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val backend = FakeBackend()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                ProfileViewModel(
                    SessionUseCase(backend), RefreshProfileUseCase(backend), UpdateProfileUseCase(backend),
                    ChangePasswordUseCase(backend), DeleteAccountUseCase(backend), SearchLocationsUseCase(backend),
                    ThemeUseCase(backend),
                ) as T
        }
        val model = ViewModelProvider.create(store, factory)[ProfileViewModel::class]
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.uiState.collect() }
        try {
            runCurrent()
            block(model, backend)
        } finally {
            collector.cancel()
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class FakeBackend : AccountRepository, AuthRepository, GeographyRepository, ThemeRepository {
        var serverProfile = ProfileTestFixtures.citizen
        override val session = MutableStateFlow<SessionState>(SessionState.Authenticated(serverProfile))
        override val preference = MutableStateFlow<ThemePreference>(ThemePreference.Ready(true))
        val updates = mutableListOf<ProfileUpdateBo>()
        val queries = mutableListOf<String>()
        var release: CompletableDeferred<Unit>? = null
        var failure: NetworkFailure? = null
        var refreshCalls = 0
        var themeCalls = 0
        var passwordCalls = 0
        var deleteCalls = 0
        var oldSearchCancelled = false

        override suspend fun refreshProfile(): CitizenBo {
            refreshCalls++
            session.value = SessionState.Authenticated(serverProfile)
            return serverProfile
        }
        override suspend fun updateProfile(profile: ProfileUpdateBo): CitizenBo {
            updates.add(profile)
            release?.await()
            failure?.let { throw it }
            serverProfile = ProfileTestFixtures.updated
            session.value = SessionState.Authenticated(serverProfile)
            return serverProfile
        }
        override suspend fun changePassword(password: PasswordChangeBo) {
            passwordCalls++
            session.value = SessionState.Unauthenticated(SessionState.Notice.PASSWORD_CHANGED)
        }
        override suspend fun deleteAccount(currentPassword: String) {
            deleteCalls++
            session.value = SessionState.Unauthenticated(SessionState.Notice.ACCOUNT_DELETED)
        }
        override suspend fun search(query: String, page: Int): LocationSearchBo {
            queries.add(query)
            if (query == "Old query") {
                try { awaitCancellation() } finally { oldSearchCancelled = true }
            }
            return LocationSearchBo(listOf(ProfileTestFixtures.residence), false, page)
        }
        override suspend fun setDarkTheme(enabled: Boolean) { themeCalls++; preference.value = ThemePreference.Ready(enabled) }
        override suspend fun restoreSession() = Unit
        override suspend fun revalidateIfExpired() = Unit
        override suspend fun login(email: String, password: String) = Unit
        override suspend fun register(registration: RegistrationBo) = Unit
        override suspend fun logout() { session.value = SessionState.Unauthenticated() }
        override fun acknowledgeNotice() = Unit
    }
}
