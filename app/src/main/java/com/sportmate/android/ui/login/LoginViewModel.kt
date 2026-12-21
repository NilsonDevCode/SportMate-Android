package com.sportmate.android.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.R
import com.sportmate.android.domain.model.AuthValidation
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.usecase.LoginUseCase
import com.sportmate.android.ui.session.messages.messageRes
import com.sportmate.android.ui.session.retry.AuthOperation
import com.sportmate.android.ui.session.retry.RetryCountdown
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val EMPTY_PASSWORD = ""
private const val NO_REMAINING_TIME = 0L

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase,
    private val retryCountdown: RetryCountdown,
) : ViewModel() {

    val uiState: StateFlow<LoginUiState>
        field = MutableStateFlow(
            LoginUiState(
                retryRemainingSeconds = retryCountdown.remainingSeconds(
                    AuthOperation.LOGIN,
                ),
            ),
        )

    init {
        observeRetryCountdown()
    }

    fun onEmailChange(value: String) {
        uiState.update {
            if (it.isSubmitting) {
                it
            } else {
                it.copy(email = value, errorRes = null)
            }
        }
    }

    fun onPasswordChange(value: String) {
        uiState.update {
            if (it.isSubmitting) {
                it
            } else {
                it.copy(password = value, errorRes = null)
            }
        }
    }

    fun onTogglePassword() {
        uiState.update {
            it.copy(passwordVisible = !it.passwordVisible)
        }
    }

    fun onSubmit() {
        val current = uiState.value

        if (!current.canSubmit) return

        if (
            retryCountdown.remainingSeconds(AuthOperation.LOGIN) >
            NO_REMAINING_TIME
        ) return

        val email = current.email.trim()

        val validation = when {
            !AuthValidation.isEmailValid(email) ->
                R.string.auth_invalid_email

            current.password.isEmpty() ->
                R.string.auth_password_required

            else -> null
        }

        if (validation != null) {
            uiState.update {
                it.copy(errorRes = validation)
            }
            return
        }

        uiState.update {
            it.copy(
                isSubmitting = true,
                errorRes = null,
                passwordVisible = false,
            )
        }

        viewModelScope.launch {
            try {
                login(email, current.password)

                uiState.update {
                    it.copy(password = EMPTY_PASSWORD)
                }
            } catch (failure: NetworkFailure) {
                handleFailure(failure)
            } finally {
                uiState.update {
                    it.copy(isSubmitting = false)
                }
            }
        }
    }

    private fun observeRetryCountdown() {
        viewModelScope.launch {
            retryCountdown.observe(AuthOperation.LOGIN).collect { remaining ->
                uiState.update { current ->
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
            operation = AuthOperation.LOGIN,
            retryAfterMillis = failure.retryAfterMillis,
        )

        val remaining = retryCountdown.remainingSeconds(
            AuthOperation.LOGIN,
        )

        val message = when {
            remaining > NO_REMAINING_TIME -> null

            failure.kind == NetworkFailure.Kind.UNAUTHORIZED ->
                R.string.login_invalid_credentials

            else -> failure.kind.messageRes()
        }

        uiState.update {
            it.copy(
                errorRes = message,
                isSubmitting = false,
                retryRemainingSeconds = remaining,
            )
        }
    }
}
