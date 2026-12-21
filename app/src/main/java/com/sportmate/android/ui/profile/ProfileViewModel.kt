package com.sportmate.android.ui.profile

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.ThemePreference
import com.sportmate.android.domain.model.isAccountOutcomeUncertain
import com.sportmate.android.domain.usecase.ChangePasswordUseCase
import com.sportmate.android.domain.usecase.DeleteAccountUseCase
import com.sportmate.android.domain.usecase.RefreshProfileUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.domain.usecase.ThemeUseCase
import com.sportmate.android.domain.usecase.UpdateProfileUseCase
import com.sportmate.android.ui.profile.form.ProfileCredentials
import com.sportmate.android.ui.profile.form.ProfileForm
import com.sportmate.android.ui.profile.form.deletionError
import com.sportmate.android.ui.profile.form.passwordError
import com.sportmate.android.ui.profile.form.toBo
import com.sportmate.android.ui.profile.form.toProfileForm
import com.sportmate.android.ui.profile.form.validationError
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileDraft
import com.sportmate.android.ui.profile.state.ProfileEditor
import com.sportmate.android.ui.profile.state.ProfileIdentityState
import com.sportmate.android.ui.profile.state.ProfileLocationRequest
import com.sportmate.android.ui.profile.state.ProfileLocationState
import com.sportmate.android.ui.profile.state.ProfileOperation
import com.sportmate.android.ui.profile.state.ProfileResidenceKey
import com.sportmate.android.ui.profile.state.ProfileResidenceState
import com.sportmate.android.ui.profile.state.ProfileSubmission
import com.sportmate.android.ui.profile.state.errorMessage
import com.sportmate.android.ui.profile.state.matches
import com.sportmate.android.ui.profile.state.residenceKey
import com.sportmate.android.ui.profile.state.resolveLocationState
import com.sportmate.android.ui.profile.state.successMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val FIRST_PAGE = 0
private const val NEXT_PAGE_INCREMENT = 1
private const val MIN_LOCATION_QUERY = 2
private const val NO_DELAY = 0L
private const val EMPTY_TEXT = ""
private const val STOP_TIMEOUT_MILLIS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val session: SessionUseCase,
    private val refreshProfile: RefreshProfileUseCase,
    private val updateProfile: UpdateProfileUseCase,
    private val changePassword: ChangePasswordUseCase,
    private val deleteAccount: DeleteAccountUseCase,
    private val searchLocations: SearchLocationsUseCase,
    private val theme: ThemeUseCase,
) : ViewModel() {
    private val draft = MutableStateFlow(ProfileDraft())
    private val submission = MutableStateFlow(ProfileSubmission())
    private val locationRequest = MutableStateFlow<ProfileLocationRequest?>(null)
    private val knownResidence = MutableStateFlow<LocationBo?>(null)
    private val retryDeadline = MutableStateFlow(NO_DELAY)

    private val citizen = session.session.map { (it as? SessionState.Authenticated)?.citizen }.distinctUntilChanged()
    private val residence = combine(citizen.map { it?.residenceKey() }.distinctUntilChanged(), knownResidence) { key, known ->
        ProfileResidenceState(key, known?.takeIf { key != null && it.matches(key) })
    }.distinctUntilChanged().flatMapLatest(::observeResidence).stateIn(
        viewModelScope, SharingStarted.Eagerly, ProfileResidenceState(),
    )
    private val identity = combine(citizen, residence, theme.preference) { account, resolved, preference ->
        ProfileIdentityState(account, resolved.location.takeIf { resolved.key == account?.residenceKey() }, preference)
    }
    private val locations = locationRequest.flatMapLatest { request ->
        if (request == null) flowOf(ProfileLocationState()) else observeLocations(request)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ProfileLocationState())
    private val currentLocations = combine(locationRequest, locations, ::resolveLocationState)
    private val retryBlocked = retryDeadline.flatMapLatest { deadline ->
        flow {
            val remaining = remainingMillis(deadline)
            emit(remaining > NO_DELAY)
            if (remaining > NO_DELAY) {
                delay(remaining)
                emit(false)
            }
        }
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        identity, draft, currentLocations, submission, retryBlocked,
    ) { account, fields, search, operation, blocked ->
        ProfileUiState(
            citizen = account.citizen,
            residence = account.residence,
            themePreference = account.themePreference,
            draft = fields,
            locations = search.results,
            isSearchingLocations = search.isLoading,
            locationError = search.error,
            submission = operation,
            isRetryBlocked = blocked,
        )
    }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        ProfileUiState(citizen = currentCitizen()),
    )

    init { onRefresh() }

    fun onAction(action: ProfileAction) {
        when (action) {
            is ProfileAction.OpenEditor -> openEditor(action.editor)
            ProfileAction.CloseEditor -> closeEditor()
            ProfileAction.Refresh -> onRefresh()
            is ProfileAction.ThemeChanged -> onThemeChanged(action.enabled)
            is ProfileAction.FirstNameChanged -> editForm { it.copy(firstName = action.value) }
            is ProfileAction.LastNameChanged -> editForm { it.copy(lastName = action.value) }
            is ProfileAction.LocationQueryChanged -> onLocationQueryChanged(action.value)
            is ProfileAction.SearchLocations -> onSearchLocations(action.loadMore)
            is ProfileAction.SelectLocation -> onLocationSelected(action.location)
            is ProfileAction.PostalCodeChanged -> editForm { it.copy(postalCode = action.value) }
            is ProfileAction.CurrentPasswordChanged -> editCredentials { it.copy(currentPassword = action.value) }
            is ProfileAction.NewPasswordChanged -> editCredentials { it.copy(newPassword = action.value) }
            is ProfileAction.ConfirmationChanged -> editCredentials { it.copy(confirmation = action.value) }
            ProfileAction.ToggleCurrentVisibility -> editCredentials { it.copy(currentVisible = !it.currentVisible) }
            ProfileAction.ToggleNewVisibility -> editCredentials { it.copy(newVisible = !it.newVisible) }
            ProfileAction.ToggleConfirmationVisibility -> editCredentials { it.copy(confirmationVisible = !it.confirmationVisible) }
            is ProfileAction.ConfirmDeletion -> editCredentials { it.copy(deletionConfirmed = action.checked) }
            ProfileAction.Submit -> onSubmit()
        }
    }

    private fun openEditor(editor: ProfileEditor) {
        val account = currentCitizen() ?: return
        if (!canEdit() || editor == ProfileEditor.NONE || draft.value.editor != ProfileEditor.NONE) return
        locationRequest.value = null
        draft.value = ProfileDraft(editor, account.toProfileForm())
        clearFeedback()
    }

    private fun closeEditor() {
        if (submission.value.isWorking) return
        resetDraft()
        if (!submission.value.needsReload) clearFeedback()
    }

    private fun resetDraft() {
        locationRequest.value = null
        draft.value = ProfileDraft()
    }

    private fun editForm(transform: (ProfileForm) -> ProfileForm) {
        if (!canEdit() || draft.value.editor != ProfileEditor.PERSONAL) return
        draft.update { it.copy(form = transform(it.form)) }
        clearFeedback()
    }

    private fun editCredentials(transform: (ProfileCredentials) -> ProfileCredentials) {
        if (!canEdit() || draft.value.editor !in setOf(ProfileEditor.PASSWORD, ProfileEditor.DELETE)) return
        draft.update { it.copy(credentials = transform(it.credentials)) }
        clearFeedback()
    }

    private fun onLocationQueryChanged(query: String) {
        if (!canEdit() || draft.value.editor != ProfileEditor.PERSONAL) return
        locationRequest.value = null
        editForm { it.copy(locationQuery = query, location = null, postalCode = EMPTY_TEXT) }
    }

    private fun onLocationSelected(location: LocationBo) {
        if (!canEdit() || draft.value.editor != ProfileEditor.PERSONAL) return
        locationRequest.value = null
        editForm { form ->
            form.copy(
                location = location,
                locationQuery = location.localityName ?: location.municipalityName,
                postalCode = form.locationQuery.trim().takeIf { it in location.postalCodes }.orEmpty(),
            )
        }
    }

    private fun onSearchLocations(loadMore: Boolean) {
        if (!canEdit() || draft.value.editor != ProfileEditor.PERSONAL || isRetryBlocked()) return
        val query = draft.value.form.locationQuery.trim()
        val current = resolveLocationState(locationRequest.value, locations.value)
        if (query.length < MIN_LOCATION_QUERY || current.isLoading) return
        if (loadMore && current.results?.hasMore != true) return
        locationRequest.value = ProfileLocationRequest(query, current.results.takeIf { loadMore })
    }

    private fun observeLocations(request: ProfileLocationRequest) = flow {
        val initial = ProfileLocationState(request)
        emit(initial)
        try {
            val previous = request.previous
            val page = previous?.let { it.page + NEXT_PAGE_INCREMENT } ?: FIRST_PAGE
            val result = searchLocations(request.query, page)
            currentCoroutineContext().ensureActive()
            val merged = if (previous == null) result else result.copy(results = (previous.results + result.results).distinct())
            emit(initial.copy(results = merged, isLoading = false))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (locationRequest.value === request) blockRetry(failure)
            emit(initial.copy(error = failure.kind, isLoading = false))
        }
    }

    private fun observeResidence(state: ProfileResidenceState) = flow {
        emit(state)
        val key = state.key ?: return@flow
        if (state.location != null || key.postalCode == null || isRetryBlocked()) return@flow
        try {
            val resolved = findResidence(key)
            currentCoroutineContext().ensureActive()
            emit(state.copy(location = resolved))
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            if (currentCitizen()?.residenceKey() == key) blockRetry(failure)
            // No guessed locality: the UI keeps the confirmed postal code and residence status.
        }
    }

    private suspend fun findResidence(key: ProfileResidenceKey): LocationBo? {
        val postal = key.postalCode ?: return null
        var page = FIRST_PAGE
        do {
            val result = searchLocations(postal, page)
            currentCoroutineContext().ensureActive()
            result.results.firstOrNull { it.matches(key) }?.let { return it }
            if (!result.hasMore || result.page != page || isRetryBlocked()) return null
            page += NEXT_PAGE_INCREMENT
        } while (true)
    }

    private fun onRefresh() {
        if (currentCitizen() == null || submission.value.isWorking || isRetryBlocked()) return
        execute(ProfileOperation.REFRESH) {
            refreshProfile()
            resetDraft()
        }
    }

    private fun onThemeChanged(enabled: Boolean) {
        val preference = uiState.value.themePreference as? ThemePreference.Ready ?: return
        if (currentCitizen() == null || submission.value.isWorking || preference.enabled == enabled) return
        execute(ProfileOperation.THEME) { theme.setDarkTheme(enabled) }
    }

    private fun onSubmit() {
        val account = currentCitizen() ?: return
        if (!canEdit() || isRetryBlocked()) return
        val current = draft.value
        when (current.editor) {
            ProfileEditor.PERSONAL -> saveProfile(account, current.form)
            ProfileEditor.PASSWORD -> submitPassword(current.credentials)
            ProfileEditor.DELETE -> submitDeletion(current.credentials)
            ProfileEditor.NONE -> Unit
        }
    }

    private fun saveProfile(account: CitizenBo, form: ProfileForm) {
        if (!acceptValidation(form.validationError(account))) return
        val request = form.toBo(account)
        locationRequest.value = null
        execute(ProfileOperation.UPDATE) {
            val updated = updateProfile(request)
            val selected = form.location
            val key = updated.residenceKey()
            if (selected != null && key != null && selected.matches(key)) knownResidence.value = selected
            resetDraft()
        }
    }

    private fun submitPassword(credentials: ProfileCredentials) {
        if (!acceptValidation(credentials.passwordError())) return
        val request = credentials.toBo()
        draft.update { it.copy(credentials = ProfileCredentials()) }
        execute(ProfileOperation.CHANGE_PASSWORD) { changePassword(request) }
    }

    private fun submitDeletion(credentials: ProfileCredentials) {
        if (!acceptValidation(credentials.deletionError())) return
        val password = credentials.currentPassword
        draft.update { it.copy(credentials = ProfileCredentials()) }
        execute(ProfileOperation.DELETE) { deleteAccount(password) }
    }

    private fun execute(operation: ProfileOperation, block: suspend () -> Unit) {
        if (submission.value.isWorking) return
        val needsReload = submission.value.needsReload
        submission.value = ProfileSubmission(operation = operation, needsReload = needsReload)
        viewModelScope.launch {
            try {
                block()
                submission.value = ProfileSubmission(
                    messageRes = operation.successMessage(),
                    needsReload = needsReload && operation != ProfileOperation.REFRESH,
                )
            } catch (failure: NetworkFailure) {
                blockRetry(failure)
                submission.value = ProfileSubmission(
                    errorRes = operation.errorMessage(failure),
                    needsReload = needsReload || (operation == ProfileOperation.UPDATE && failure.kind.isAccountOutcomeUncertain()),
                )
            } finally {
                submission.update { if (it.operation == operation) it.copy(operation = ProfileOperation.IDLE) else it }
            }
        }
    }

    private fun acceptValidation(error: Int?): Boolean {
        submission.update { it.copy(errorRes = error, messageRes = null) }
        return error == null
    }

    private fun clearFeedback() {
        submission.update { it.copy(errorRes = null, messageRes = null) }
    }

    private fun currentCitizen(): CitizenBo? = (session.session.value as? SessionState.Authenticated)?.citizen

    private fun canEdit(): Boolean = currentCitizen() != null && !submission.value.isWorking && !submission.value.needsReload

    private fun blockRetry(failure: NetworkFailure) {
        if (failure.retryAfterMillis <= NO_DELAY) return
        val now = SystemClock.elapsedRealtime()
        val deadline = now + failure.retryAfterMillis.coerceAtMost(Long.MAX_VALUE - now)
        retryDeadline.update { maxOf(it, deadline) }
    }

    private fun remainingMillis(deadline: Long): Long = if (deadline == NO_DELAY) NO_DELAY else
        (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(NO_DELAY)

    private fun isRetryBlocked(): Boolean = remainingMillis(retryDeadline.value) > NO_DELAY
}
