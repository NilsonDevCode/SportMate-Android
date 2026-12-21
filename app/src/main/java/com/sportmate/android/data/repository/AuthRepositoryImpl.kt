package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.AuthTokenResponseDto
import com.sportmate.android.data.dto.LoginRequestDto
import com.sportmate.android.data.dto.RefreshTokenRequestDto
import com.sportmate.android.data.dto.UserProfileDto
import com.sportmate.android.data.dto.UserRoleEnum
import com.sportmate.android.data.local.SessionStorage
import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.data.remote.ApiRoutes
import com.sportmate.android.data.remote.AuthApiService
import com.sportmate.android.data.remote.NetworkErrorMapper
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.isAccountOutcomeUncertain
import com.sportmate.android.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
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
            session.value is SessionState.Unauthenticated
        ) return@serialized

        session.value = SessionState.Restoring

        val stored = try {
            tokens ?: storage.read()
        } catch (_: Exception) {
            discard(SessionState.Notice.STORAGE_ERROR)
            return@serialized
        }

        if (stored == null) {
            session.value = SessionState.Unauthenticated()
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
        if (session.value !is SessionState.Unauthenticated) {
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
        if (session.value !is SessionState.Unauthenticated) {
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
            session.value = SessionState.Unauthenticated(
                SessionState.Notice.REMOTE_LOGOUT_UNCONFIRMED,
            )

            throw cancelled
        }

        session.value = SessionState.Unauthenticated(
            notice = if (confirmed) {
                null
            } else {
                SessionState.Notice.REMOTE_LOGOUT_UNCONFIRMED
            },
        )
    }

    override fun acknowledgeNotice() {
        session.update { state ->
            if (state is SessionState.Unauthenticated) {
                state.copy(notice = null)
            } else {
                state
            }
        }
    }

    internal suspend fun <T> readAuthenticated(request: suspend (String) -> T): T =
        serialized { readAuthenticatedLocked(request) }

    private suspend fun <T> readAuthenticatedLocked(request: suspend (String) -> T): T {
        val original = requireAuthenticatedPair()
        return try {
            network.call { request("${ApiRoutes.BEARER} ${original.accessToken}") }
        } catch (failure: NetworkFailure) {
            if (failure.kind != NetworkFailure.Kind.UNAUTHORIZED) throw failure

            rotate(original)
            val fresh = requireAuthenticatedPair()
            try {
                network.call { request("${ApiRoutes.BEARER} ${fresh.accessToken}") }
            } catch (retryFailure: NetworkFailure) {
                if (retryFailure.kind == NetworkFailure.Kind.UNAUTHORIZED) {
                    discard(SessionState.Notice.SIGN_IN_AGAIN)
                }
                throw retryFailure
            }
        }
    }

    internal suspend fun <T> writeAuthenticated(request: suspend (String) -> T): T =
        serialized { writeAuthenticatedLocked(request) }

    private suspend fun <T> writeAuthenticatedLocked(request: suspend (String) -> T): T {
        val pair = prepareWritePair()
        return try {
            network.call { request("${ApiRoutes.BEARER} ${pair.accessToken}") }
        } catch (failure: NetworkFailure) {
            if (failure.kind == NetworkFailure.Kind.UNAUTHORIZED) {
                rotate(pair)
            }
            // Never replay a mutation automatically, even after renewing the session.
            throw failure
        }
    }

    private suspend fun prepareWritePair(): AuthTokenResponseDto {
        val pair = requireAuthenticatedPair()
        val expired = try {
            minOf(
                Instant.parse(pair.accessTokenExpiresAt),
                Instant.parse(pair.refreshTokenExpiresAt),
            ) <= Clock.System.now()
        } catch (_: IllegalArgumentException) {
            true
        }
        if (!expired) return pair
        validate(pair, allowRefresh = true)
        return requireAuthenticatedPair()
    }

    internal suspend fun refreshOwnProfile(): CitizenBo = serialized {
        publishOwnProfile(readAuthenticatedLocked { authorization -> api.profile(authorization) })
    }

    internal suspend fun updateOwnProfile(request: suspend (String) -> UserProfileDto): CitizenBo = serialized {
        withContext(NonCancellable) {
            publishOwnProfile(writeAuthenticatedLocked(request))
        }
    }

    private fun publishOwnProfile(profile: UserProfileDto): CitizenBo {
        val citizen = (session.value as? SessionState.Authenticated)?.citizen
        if (profile.role != UserRoleEnum.CITIZEN || citizen?.id != profile.id) {
            discard(SessionState.Notice.SIGN_IN_AGAIN)
            throw NetworkFailure(NetworkFailure.Kind.FORBIDDEN)
        }
        val updated = profile.toBo()
        session.value = SessionState.Authenticated(updated)
        return updated
    }

    internal suspend fun endSessionAfterAccountMutation(
        notice: SessionState.Notice,
        request: suspend (String) -> Unit,
    ): Unit = serialized {
        withContext(NonCancellable) {
            val pair = prepareWritePair()
            try {
                network.call { request("${ApiRoutes.BEARER} ${pair.accessToken}") }
            } catch (cancelled: CancellationException) {
                finishAccountSession(SessionState.Notice.ACCOUNT_CHANGE_UNCERTAIN)
                throw cancelled
            } catch (failure: NetworkFailure) {
                // A 401 can be an incorrect current password: never replay or rotate blindly.
                if (failure.kind.isAccountOutcomeUncertain()) {
                    finishAccountSession(SessionState.Notice.ACCOUNT_CHANGE_UNCERTAIN)
                }
                throw failure
            }
            // The backend has revoked sessions. Do not retain or refresh the old pair.
            finishAccountSession(notice)
        }
    }

    private fun finishAccountSession(notice: SessionState.Notice) {
        logoutPending = true
        if (clearLocal()) {
            logoutPending = false
            session.value = SessionState.Unauthenticated(notice)
        }
    }

    private fun requireAuthenticatedPair(): AuthTokenResponseDto {
        val state = session.value
        if (state is SessionState.Unavailable) throw NetworkFailure(state.reason)
        if (state !is SessionState.Authenticated) {
            throw NetworkFailure(NetworkFailure.Kind.UNAUTHORIZED)
        }
        return tokens ?: run {
            discard(SessionState.Notice.SIGN_IN_AGAIN)
            throw NetworkFailure(NetworkFailure.Kind.UNAUTHORIZED)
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

                    session.value = SessionState.Unauthenticated(
                        SessionState.Notice.NOT_CITIZEN,
                    )
                }

                return
            }

            session.value = SessionState.Authenticated(profile.toBo())
        } catch (cancelled: CancellationException) {
            session.value = if (tokens == null) {
                SessionState.Unauthenticated(SessionState.Notice.SIGN_IN_AGAIN)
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
            session.value = SessionState.Unauthenticated(
                SessionState.Notice.SIGN_IN_AGAIN,
            )

            throw cancelled
        } catch (_: NetworkFailure) {
            session.value = SessionState.Unauthenticated(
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
            session.value = SessionState.Unauthenticated(notice)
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
