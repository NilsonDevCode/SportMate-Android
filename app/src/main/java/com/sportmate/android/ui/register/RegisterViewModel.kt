package com.sportmate.android.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.usecase.RegisterUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.ui.register.form.RegisterForm
import com.sportmate.android.ui.register.form.RegisterSubmission
import com.sportmate.android.ui.register.form.toRegistrationBo
import com.sportmate.android.ui.register.form.validationErrorRes
import com.sportmate.android.ui.register.form.withField
import com.sportmate.android.ui.register.form.withLocationQuery
import com.sportmate.android.ui.register.form.withSelectedLocation
import com.sportmate.android.ui.session.retry.AuthOperation
import com.sportmate.android.ui.session.messages.messageRes
import com.sportmate.android.ui.session.retry.RetryCountdown
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val FIRST_PAGE = 0
private const val NEXT_PAGE_INCREMENT = 1
private const val EMPTY_TEXT = ""
private const val NO_REMAINING_TIME = 0L
private const val SEARCH_MIN_LENGTH = 2
private const val SEARCH_DEBOUNCE_MILLIS = 350L
private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val register: RegisterUseCase,
    private val searchLocations: SearchLocationsUseCase,
    private val retryCountdown: RetryCountdown,
) : ViewModel() {

    private val form = MutableStateFlow(RegisterForm())

    private val search = MutableStateFlow<LocationSearchState>(
        LocationSearchState.Idle,
    )

    private val submission = MutableStateFlow(
        RegisterSubmission(
            retryRemainingSeconds = retryCountdown.remainingSeconds(
                AuthOperation.REGISTER,
            ),
        ),
    )

    private var searchJob: Job? = null

    val uiState: StateFlow<RegisterUiState> = combine(
        form,
        search,
        submission,
    ) { fields, results, operation ->
        RegisterUiState(
            form = fields,
            search = results,
            submission = operation,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = RegisterUiState(
            submission = submission.value,
        ),
    )

    init {
        observeRetryCountdown()
    }

    fun onFieldChange(field: RegisterForm.Field, value: String) {
        if (submission.value.isSubmitting) return

        form.update { it.withField(field, value) }

        clearError()
    }

    fun onTogglePassword() {
        form.update {
            it.copy(passwordVisible = !it.passwordVisible)
        }
    }

    fun onToggleConfirmation() {
        form.update {
            it.copy(confirmationVisible = !it.confirmationVisible)
        }
    }

    fun onLocationQueryChange(value: String) {
        if (submission.value.isSubmitting) return

        form.update { it.withLocationQuery(value) }

        clearError()
        searchQuery(value.trim())
    }

    fun onSelectLocation(location: LocationBo) {
        if (submission.value.isSubmitting) return

        searchJob?.cancel()

        form.update { it.withSelectedLocation(location) }

        search.value = LocationSearchState.Idle
        clearError()
    }

    fun onPostalCodeChange(value: String) {
        if (submission.value.isSubmitting) return

        form.update {
            it.copy(postalCode = value)
        }

        clearError()
    }

    fun onRetrySearch() {
        if (!submission.value.isSubmitting) {
            searchQuery(form.value.locationQuery.trim())
        }
    }

    fun onSubmit() {
        if (!submission.value.canSubmit) return

        if (
            retryCountdown.remainingSeconds(AuthOperation.REGISTER) >
            NO_REMAINING_TIME
        ) return

        val current = form.value
        val error = current.validationErrorRes()

        if (error != null) {
            submission.update {
                it.copy(errorRes = error)
            }
            return
        }

        val location = current.selectedLocation ?: return

        submission.update {
            it.copy(
                isSubmitting = true,
                errorRes = null,
            )
        }

        form.update {
            it.copy(
                passwordVisible = false,
                confirmationVisible = false,
            )
        }

        searchJob?.cancel()

        viewModelScope.launch {
            try {
                register(current.toRegistrationBo(location))

                form.update {
                    it.copy(
                        password = EMPTY_TEXT,
                        passwordConfirmation = EMPTY_TEXT,
                    )
                }
            } catch (failure: NetworkFailure) {
                handleFailure(failure)
            } finally {
                submission.update {
                    it.copy(isSubmitting = false)
                }
            }
        }
    }

    fun onLoadMore() {
        if (
            submission.value.isSubmitting ||
            form.value.selectedLocation != null
        ) return

        val current = search.value as? LocationSearchState.Results ?: return

        if (!current.value.hasMore || current.isLoadingMore) return

        val query = form.value.locationQuery.trim()

        search.value = current.copy(
            isLoadingMore = true,
            loadMoreErrorRes = null,
        )

        searchJob = viewModelScope.launch {
            try {
                val next = searchLocations(
                    query,
                    current.value.page + NEXT_PAGE_INCREMENT,
                )

                ensureActive()

                if (isCurrentSearch(query)) {
                    search.value = LocationSearchState.Results(
                        next.copy(
                            results = (
                                    current.value.results + next.results
                                    ).distinct(),
                        ),
                    )
                }
            } catch (failure: NetworkFailure) {
                ensureActive()

                if (isCurrentSearch(query)) {
                    search.value = current.copy(
                        loadMoreErrorRes = failure.kind.messageRes(),
                    )
                }
            }
        }
    }

    private fun observeRetryCountdown() {
        viewModelScope.launch {
            retryCountdown.observe(AuthOperation.REGISTER).collect { remaining ->
                submission.update { current ->
                    current.copy(
                        retryRemainingSeconds = remaining,
                        errorRes = if (
                            current.isRateLimited &&
                            remaining == NO_REMAINING_TIME
                        ) {
                            null
                        } else {
                            current.errorRes
                        },
                    )
                }
            }
        }
    }

    private fun handleFailure(failure: NetworkFailure) {
        retryCountdown.start(
            operation = AuthOperation.REGISTER,
            retryAfterMillis = failure.retryAfterMillis,
        )

        val remaining = retryCountdown.remainingSeconds(
            AuthOperation.REGISTER,
        )

        submission.update {
            it.copy(
                isSubmitting = false,
                retryRemainingSeconds = remaining,
                errorRes = if (remaining > NO_REMAINING_TIME) {
                    null
                } else {
                    failure.kind.messageRes()
                },
            )
        }
    }

    private fun searchQuery(query: String) {
        searchJob?.cancel()

        if (query.length < SEARCH_MIN_LENGTH) {
            search.value = LocationSearchState.Idle
            return
        }

        search.value = LocationSearchState.Loading

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)

            try {
                val result = searchLocations(query, FIRST_PAGE)

                ensureActive()

                if (isCurrentSearch(query)) {
                    search.value = LocationSearchState.Results(result)
                }
            } catch (failure: NetworkFailure) {
                ensureActive()

                if (isCurrentSearch(query)) {
                    search.value = LocationSearchState.Error(
                        failure.kind.messageRes(),
                    )
                }
            }
        }
    }

    private fun clearError() {
        submission.update {
            it.copy(errorRes = null)
        }
    }

    private fun isCurrentSearch(query: String): Boolean =
        form.value.selectedLocation == null &&
            form.value.locationQuery.trim() == query
}
