package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.AuthTokenResponseDto
import com.sportmate.android.data.dto.LoginRequestDto
import com.sportmate.android.data.dto.RefreshTokenRequestDto
import com.sportmate.android.data.dto.UserRoleEnum
import com.sportmate.android.data.local.SessionStorage
import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.data.remote.ApiRoutes
import com.sportmate.android.data.remote.AuthApiService
import com.sportmate.android.data.remote.NetworkErrorMapper
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.repository.AuthRepository
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService,
    private val storage: SessionStorage,
    private val network: NetworkErrorMapper,
) : AuthRepository {

    private val mutex = Mutex()

    final override val session: StateFlow<SessionState>
        field = MutableStateFlow<SessionState>(SessionState.Restoring)

    private var tokens: AuthTokenResponseDto? = null
    private var logoutPending = false

    override suspend fun restoreSession(): Unit = serialized {
        if (logoutPending) {
            performLogout()
            return@serialized
        }

        if (
            session.value is SessionState.Authenticated ||
            session.value is SessionState.Guest
        ) return@serialized

        session.value = SessionState.Restoring

        val stored = try {
            tokens ?: storage.read()
        } catch (_: Exception) {
            discard(SessionState.Notice.STORAGE_ERROR)
            return@serialized
        }

        if (stored == null) {
            session.value = SessionState.Guest()
        } else {
            tokens = stored
            validate(stored, allowRefresh = true)
        }
    }

    override suspend fun revalidateIfExpired(): Unit = serialized {
        if (session.value !is SessionState.Authenticated) {
            return@serialized
        }

        val current = tokens ?: run {
            discard(SessionState.Notice.SIGN_IN_AGAIN)
            return@serialized
        }

        // Clock only decides when to ask the server;
        // server authorization remains authoritative.
        val shouldCheck = try {
            val expiry = minOf(
                Instant.parse(current.accessTokenExpiresAt),
                Instant.parse(current.refreshTokenExpiresAt),
            )

            expiry <= Clock.System.now()
        } catch (_: IllegalArgumentException) {
            true
        }

        if (shouldCheck) {
            session.value = SessionState.Restoring
            validate(current, allowRefresh = true)
        }
    }

    override suspend fun login(
        email: String,
        password: String,
    ): Unit = serialized {
        if (session.value !is SessionState.Guest) {
            return@serialized
        }

        val pair = network.call {
            api.login(
                LoginRequestDto(
                    email = email,
                    password = password,
                ),
            )
        }

        accept(pair)
    }

    override suspend fun register(
        registration: RegistrationBo,
    ): Unit = serialized {
        if (session.value !is SessionState.Guest) {
            return@serialized
        }

        val pair = network.call {
            api.register(registration.toDto())
        }

        accept(pair)
    }

    override suspend fun logout(): Unit = serialized {
        logoutPending = true
        performLogout()
    }

    private suspend fun performLogout() {
        var couldRead = true

        val pair = tokens ?: try {
            storage.read()
        } catch (_: Exception) {
            couldRead = false
            null
        }

        if (!clearLocal()) return

        session.value = SessionState.Restoring
        logoutPending = false

        val confirmed = try {
            if (pair != null) {
                revoke(pair)
            } else {
                couldRead
            }
        } catch (cancelled: CancellationException) {
            session.value = SessionState.Guest(
                SessionState.Notice.REMOTE_LOGOUT_UNCONFIRMED,
            )

            throw cancelled
        }

        session.value = SessionState.Guest(
            notice = if (confirmed) {
                null
            } else {
                SessionState.Notice.REMOTE_LOGOUT_UNCONFIRMED
            },
        )
    }

    override fun acknowledgeNotice() {
        session.update { state ->
            if (state is SessionState.Guest) {
                state.copy(notice = null)
            } else {
                state
            }
        }
    }

    private suspend fun accept(pair: AuthTokenResponseDto) {
        if (!persist(pair)) {
            throw NetworkFailure(NetworkFailure.Kind.STORAGE)
        }

        validate(pair, allowRefresh = false)
    }

    private suspend fun validate(
        pair: AuthTokenResponseDto,
        allowRefresh: Boolean,
    ) {
        try {
            if (!pair.tokenType.equals(ApiRoutes.BEARER, ignoreCase = true)) {
                discard(SessionState.Notice.SIGN_IN_AGAIN)
                return
            }

            val profile = network.call {
                api.profile("${ApiRoutes.BEARER} ${pair.accessToken}")
            }

            if (profile.role != UserRoleEnum.CITIZEN) {
                if (clearLocal()) {
                    revoke(pair)

                    session.value = SessionState.Guest(
                        SessionState.Notice.NOT_CITIZEN,
                    )
                }

                return
            }

            session.value = SessionState.Authenticated(profile.toBo())
        } catch (cancelled: CancellationException) {
            session.value = if (tokens == null) {
                SessionState.Guest(SessionState.Notice.SIGN_IN_AGAIN)
            } else {
                SessionState.Unavailable(NetworkFailure.Kind.CONNECTION)
            }

            throw cancelled
        } catch (failure: NetworkFailure) {
            when {
                allowRefresh &&
                        failure.kind == NetworkFailure.Kind.UNAUTHORIZED ->
                    rotate(pair)

                failure.kind == NetworkFailure.Kind.UNAUTHORIZED ||
                        failure.kind == NetworkFailure.Kind.FORBIDDEN ->
                    discard(SessionState.Notice.SIGN_IN_AGAIN)

                else ->
                    session.value = SessionState.Unavailable(failure.kind)
            }
        }
    }

    private suspend fun rotate(old: AuthTokenResponseDto) {
        // Invalidate the stored old pair before sending a one-use refresh token.
        // If the process dies or the response is lost,
        // require login instead of replaying it.
        if (!clearLocal()) return

        val fresh = try {
            network.call {
                api.refresh(
                    RefreshTokenRequestDto(old.refreshToken),
                )
            }
        } catch (cancelled: CancellationException) {
            session.value = SessionState.Guest(
                SessionState.Notice.SIGN_IN_AGAIN,
            )

            throw cancelled
        } catch (_: NetworkFailure) {
            session.value = SessionState.Guest(
                SessionState.Notice.SIGN_IN_AGAIN,
            )

            return
        }

        if (persist(fresh)) {
            validate(fresh, allowRefresh = false)
        }
    }

    private suspend fun persist(
        pair: AuthTokenResponseDto,
    ): Boolean = try {
        storage.save(pair)
        tokens = pair
        true
    } catch (_: Exception) {
        // Never expose an authenticated UI for a pair
        // that was not safely stored.
        discard(SessionState.Notice.STORAGE_ERROR)
        revoke(pair)
        false
    }

    private fun discard(notice: SessionState.Notice) {
        if (clearLocal()) {
            session.value = SessionState.Guest(notice)
        }
    }

    private fun clearLocal(): Boolean = try {
        storage.clear()
        tokens = null
        true
    } catch (_: Exception) {
        session.value = SessionState.Unavailable(
            NetworkFailure.Kind.STORAGE,
        )

        false
    }

    private suspend fun revoke(
        pair: AuthTokenResponseDto,
    ): Boolean = try {
        network.call {
            api.logout(
                RefreshTokenRequestDto(pair.refreshToken),
            )
        }

        true
    } catch (_: NetworkFailure) {
        false
    }

    private suspend fun <T> serialized(
        block: suspend () -> T,
    ): T = withContext(Dispatchers.IO) {
        mutex.withLock {
            block()
        }
    }
}