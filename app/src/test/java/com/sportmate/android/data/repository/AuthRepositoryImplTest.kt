package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.AuthTokenResponseDto
import com.sportmate.android.data.dto.LoginRequestDto
import com.sportmate.android.data.dto.RefreshTokenRequestDto
import com.sportmate.android.data.dto.RegisterRequestDto
import com.sportmate.android.data.dto.UserProfileDto
import com.sportmate.android.data.dto.UserRoleEnum
import com.sportmate.android.data.local.SessionStorage
import com.sportmate.android.data.remote.AuthApiService
import com.sportmate.android.data.remote.NetworkErrorMapper
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.SessionState
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryImplTest {
    @Test
    fun freshInstallStartsAsGuest() = runTest {
        val fixture = Fixture()
        fixture.repository.restoreSession()
        assertEquals(SessionState.Unauthenticated(), fixture.repository.session.value)
        assertEquals(0, fixture.api.profileCalls)
    }

    @Test
    fun registrationStoresPairAndVerifiesCitizenBeforeAccess() = runTest {
        val fixture = Fixture()
        fixture.repository.restoreSession()
        fixture.repository.register(
            RegistrationBo("citizen@example.test", "password123", "password123", "Alex", "Example", 1L, null, null),
        )
        assertTrue(fixture.repository.session.value is SessionState.Authenticated)
        assertEquals(1, fixture.api.registerCalls)
        assertEquals(fixture.api.fresh.refreshToken, fixture.storage.current?.refreshToken)
        assertEquals(1, fixture.api.profileCalls)
    }

    @Test
    fun expiredAccessTokenRotatesOnceAcrossConcurrentRestorations() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.api.rejectOldAccess = true
        val first = async { fixture.repository.restoreSession() }
        val second = async { fixture.repository.restoreSession() }
        first.await()
        second.await()
        assertEquals(1, fixture.api.refreshCalls)
        assertEquals(2, fixture.api.profileCalls)
        assertTrue(fixture.api.oldPairWasClearedBeforeRefresh)
        assertEquals(fixture.api.fresh.refreshToken, fixture.storage.current?.refreshToken)
        assertTrue(fixture.repository.session.value is SessionState.Authenticated)
    }

    @Test
    fun uncertainRefreshIsNotReplayed() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.api.rejectOldAccess = true
        fixture.api.failRefresh = true
        fixture.repository.restoreSession()
        fixture.repository.restoreSession()
        assertEquals(1, fixture.api.refreshCalls)
        assertNull(fixture.storage.current)
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.SIGN_IN_AGAIN), fixture.repository.session.value)
    }

    @Test
    fun offlineProfileKeepsPairForExplicitRetry() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.api.failProfile = true
        fixture.repository.restoreSession()
        assertTrue(fixture.repository.session.value is SessionState.Unavailable)
        assertEquals(oldPair().refreshToken, fixture.storage.current?.refreshToken)
        assertEquals(0, fixture.api.refreshCalls)
        fixture.api.failProfile = false
        fixture.repository.restoreSession()
        assertTrue(fixture.repository.session.value is SessionState.Authenticated)
    }

    @Test
    fun logoutClearsLocallyEvenWhenRemoteRevocationFails() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        fixture.api.failLogout = true
        fixture.repository.logout()
        assertNull(fixture.storage.current)
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.REMOTE_LOGOUT_UNCONFIRMED), fixture.repository.session.value)
    }

    @Test
    fun municipalRoleIsNeverAdmitted() = runTest {
        val fixture = Fixture()
        fixture.api.role = UserRoleEnum.MUNICIPAL_ADMIN
        fixture.repository.restoreSession()
        fixture.repository.login("municipal@example.test", "not-a-real-password")
        assertNull(fixture.storage.current)
        assertEquals(1, fixture.api.logoutCalls)
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.NOT_CITIZEN), fixture.repository.session.value)
    }

    @Test
    fun cancelledRefreshCannotRestoreConsumedPair() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.api.rejectOldAccess = true
        fixture.api.suspendRefresh = true
        val operation = async { fixture.repository.restoreSession() }
        fixture.api.refreshStarted.await()
        operation.cancelAndJoin()
        assertNull(fixture.storage.current)
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.SIGN_IN_AGAIN), fixture.repository.session.value)
        fixture.repository.restoreSession()
        assertEquals(1, fixture.api.refreshCalls)
    }

    @Test
    fun throttledLoginDoesNotPreventRegistrationRequest() = runTest {
        val fixture = Fixture()
        fixture.repository.restoreSession()
        fixture.api.throttleLogin = true

        try {
            fixture.repository.login(LOCKED_EMAIL, WRONG_PASSWORD)
            fail(EXPECTED_THROTTLING)
        } catch (failure: NetworkFailure) {
            assertEquals(NetworkFailure.Kind.THROTTLED, failure.kind)
            assertEquals(HTTP_TOO_MANY_REQUESTS, failure.status ?: NO_CALLS)
            assertEquals(RETRY_MILLIS, failure.retryAfterMillis)
        }

        assertEquals(ONE_CALL, fixture.api.loginCalls)
        assertEquals(SessionState.Unauthenticated(), fixture.repository.session.value)
        assertNull(fixture.storage.current)
        assertEquals(NO_CALLS, fixture.api.registerCalls)

        fixture.repository.register(
            RegistrationBo(
                NEW_EMAIL, NEW_PASSWORD, NEW_PASSWORD, FIRST_NAME, LAST_NAME,
                MUNICIPALITY_ID, null, null,
            ),
        )

        assertEquals(ONE_CALL, fixture.api.registerCalls)
        assertEquals(ONE_CALL, fixture.api.loginCalls)
        assertEquals(ONE_CALL, fixture.api.profileCalls)
        assertEquals(fixture.api.fresh.refreshToken, fixture.storage.current?.refreshToken)
        assertTrue(fixture.repository.session.value is SessionState.Authenticated)
    }

    @Test
    fun authenticatedWriteIsNotReplayedAfterUnauthorized() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        val headers = mutableListOf<String>()
        try {
            fixture.repository.writeAuthenticated<Unit> { header ->
                headers.add(header)
                throw HttpException(Response.error<Unit>(401, "{}".toResponseBody()))
            }
            fail("Expected unauthorized failure")
        } catch (failure: NetworkFailure) {
            assertEquals(NetworkFailure.Kind.UNAUTHORIZED, failure.kind)
        }
        assertEquals(listOf("Bearer old-access"), headers)
        assertEquals(1, fixture.api.refreshCalls)
    }

    @Test
    fun authenticatedReadRotatesAndRetriesOnlyOnce() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        val headers = mutableListOf<String>()
        val result = fixture.repository.readAuthenticated { header ->
            headers.add(header)
            if (header == "Bearer old-access") {
                throw HttpException(Response.error<Unit>(401, "{}".toResponseBody()))
            }
            "success"
        }
        assertEquals("success", result)
        assertEquals(listOf("Bearer old-access", "Bearer fresh-access"), headers)
        assertEquals(1, fixture.api.refreshCalls)
    }

    @Test
    fun authenticatedReadDoesNotRetryServerFailure() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        var calls = 0
        try {
            fixture.repository.readAuthenticated<Unit> {
                calls++
                throw HttpException(Response.error<Unit>(503, "{}".toResponseBody()))
            }
            fail("Expected server failure")
        } catch (failure: NetworkFailure) {
            assertEquals(NetworkFailure.Kind.SERVER, failure.kind)
        }
        assertEquals(1, calls)
        assertEquals(0, fixture.api.refreshCalls)
    }

    @Test
    fun twoReadsCanOverlapAndShareOnlyOneRefresh() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        withContext(Dispatchers.IO) {
            withTimeout(10_000L) {
                val bothStarted = CompletableDeferred<Unit>()
                val oldCalls = AtomicInteger()
                val newCalls = AtomicInteger()
                suspend fun read() = fixture.repository.readAuthenticated { header ->
                    if (header == "Bearer old-access") {
                        if (oldCalls.incrementAndGet() == 2) bothStarted.complete(Unit)
                        bothStarted.await()
                        throw HttpException(Response.error<Unit>(401, "{}".toResponseBody()))
                    }
                    newCalls.incrementAndGet()
                    header
                }
                val first = async { read() }
                val second = async { read() }
                assertEquals("Bearer fresh-access", first.await())
                assertEquals("Bearer fresh-access", second.await())
                assertEquals(2, oldCalls.get())
                assertEquals(2, newCalls.get())
                assertEquals(1, fixture.api.refreshCalls)
            }
        }
    }

    @Test
    fun oldReadCannotPublishAfterLogoutAndLoginEvenForSameCitizen() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        withContext(Dispatchers.IO) {
            withTimeout(10_000L) {
                val entered = CompletableDeferred<Unit>()
                val release = CompletableDeferred<Unit>()
                val first = async {
                    try {
                        fixture.repository.readAuthenticated {
                            entered.complete(Unit)
                            release.await()
                            "obsolete response"
                        }
                        null
                    } catch (failure: NetworkFailure) {
                        failure.kind
                    }
                }
                entered.await()
                fixture.repository.logout()
                fixture.repository.login(NEW_EMAIL, NEW_PASSWORD)
                release.complete(Unit)
                assertEquals(NetworkFailure.Kind.UNAUTHORIZED, first.await())
                assertTrue(fixture.repository.session.value is SessionState.Authenticated)
                assertEquals(0, fixture.api.refreshCalls)
            }
        }
    }

    @Test
    fun lateUnauthorizedDoesNotRotateNewSession() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        withContext(Dispatchers.IO) {
            withTimeout(10_000L) {
                val entered = CompletableDeferred<Unit>()
                val release = CompletableDeferred<Unit>()
                val read = async {
                    try {
                        fixture.repository.readAuthenticated<Unit> {
                            entered.complete(Unit)
                            release.await()
                            throw HttpException(Response.error<Unit>(401, "{}".toResponseBody()))
                        }
                        null
                    } catch (failure: NetworkFailure) {
                        failure.kind
                    }
                }
                entered.await()
                fixture.repository.logout()
                fixture.repository.login(NEW_EMAIL, NEW_PASSWORD)
                release.complete(Unit)
                assertEquals(NetworkFailure.Kind.UNAUTHORIZED, read.await())
                assertEquals(0, fixture.api.refreshCalls)
                assertTrue(fixture.repository.session.value is SessionState.Authenticated)
            }
        }
    }

    @Test
    fun cancellingDispatchedWriteDoesNotInterruptOrReplayIt() = runTest {
        val fixture = Fixture(stored = oldPair())
        fixture.repository.restoreSession()
        withContext(Dispatchers.IO) {
            withTimeout(10_000L) {
                val started = CompletableDeferred<Unit>()
                val release = CompletableDeferred<Unit>()
                val completed = CompletableDeferred<Unit>()
                val calls = AtomicInteger()
                val writing = async {
                    fixture.repository.writeAuthenticated {
                        calls.incrementAndGet()
                        started.complete(Unit)
                        release.await()
                        completed.complete(Unit)
                    }
                }
                try {
                    started.await()
                    assertTrue(fixture.repository.mutationInProgress.value)
                    writing.cancel()
                    assertTrue(fixture.repository.mutationInProgress.value)
                } finally {
                    // Release the synthetic operation even if an assertion fails.
                    release.complete(Unit)
                }
                writing.join()
                completed.await()
                assertEquals(1, calls.get())
                assertEquals(false, fixture.repository.mutationInProgress.value)
            }
        }
    }

    private class Fixture(stored: AuthTokenResponseDto? = null) {
        val storage = FakeStorage(stored)
        val api = FakeApi(storage)
        val repository = AuthRepositoryImpl(api, storage, NetworkErrorMapper(Json { ignoreUnknownKeys = true }))
    }

    private class FakeStorage(var current: AuthTokenResponseDto?) : SessionStorage {
        override fun read(): AuthTokenResponseDto? = current
        override fun save(tokens: AuthTokenResponseDto) { current = tokens }
        override fun clear() { current = null }
    }

    private class FakeApi(private val storage: FakeStorage) : AuthApiService {
        val fresh = AuthTokenResponseDto("fresh-access", "fresh-refresh", "Bearer", FUTURE, FUTURE)
        var rejectOldAccess = false
        var failRefresh = false
        var suspendRefresh = false
        val refreshStarted = CompletableDeferred<Unit>()
        var failProfile = false
        var failLogout = false
        var role = UserRoleEnum.CITIZEN
        var oldPairWasClearedBeforeRefresh = false
        var refreshCalls = 0
        var profileCalls = 0
        var throttleLogin = false
        var loginCalls = NO_CALLS
        var registerCalls = 0
        var logoutCalls = 0

        override suspend fun register(request: RegisterRequestDto): AuthTokenResponseDto {
            registerCalls++
            return fresh
        }
        override suspend fun login(request: LoginRequestDto): AuthTokenResponseDto {
            loginCalls++
            if (throttleLogin) {
                val raw = okhttp3.Response.Builder()
                    .request(Request.Builder().url(TEST_LOGIN_URL).build())
                    .protocol(Protocol.HTTP_1_1)
                    .code(HTTP_TOO_MANY_REQUESTS)
                    .message(THROTTLED_MESSAGE)
                    .header(RETRY_AFTER_HEADER, RETRY_SECONDS_HEADER)
                    .build()
                throw HttpException(Response.error<Unit>(THROTTLED_BODY.toResponseBody(), raw))
            }
            return fresh
        }
        override suspend fun refresh(request: RefreshTokenRequestDto): AuthTokenResponseDto {
            refreshCalls++
            oldPairWasClearedBeforeRefresh = storage.current == null
            if (suspendRefresh) {
                refreshStarted.complete(Unit)
                awaitCancellation()
            }
            if (failRefresh) throw IOException("Synthetic network failure")
            return fresh
        }
        override suspend fun logout(request: RefreshTokenRequestDto) {
            logoutCalls++
            if (failLogout) throw IOException("Synthetic network failure")
        }
        override suspend fun profile(authorization: String): UserProfileDto {
            profileCalls++
            if (failProfile) throw IOException("Synthetic network failure")
            if (rejectOldAccess && authorization == "Bearer old-access") {
                throw HttpException(Response.error<Unit>(401, "{}".toResponseBody()))
            }
            return UserProfileDto(
                id = "00000000-0000-0000-0000-000000000001", email = "citizen@example.test",
                firstName = "Alex", lastName = "Example", role = role, municipalityId = 1L,
                localityId = null, postalCode = null, createdAt = FUTURE, updatedAt = FUTURE,
            )
        }
    }

    companion object {
        private const val HTTP_TOO_MANY_REQUESTS = 429
        private const val RETRY_MILLIS = 300_000L
        private const val RETRY_SECONDS_HEADER = "300"
        private const val RETRY_AFTER_HEADER = "Retry-After"
        private const val TEST_LOGIN_URL = "https://example.test/api/v1/auth/login"
        private const val THROTTLED_MESSAGE = "Synthetic response"
        private const val THROTTLED_BODY = """{"status":429,"code":"TOO_MANY_REQUESTS","message":"Too many attempts","invalidFields":[]}"""
        private const val EXPECTED_THROTTLING = "Expected login throttling"
        private const val LOCKED_EMAIL = "locked@example.test"
        private const val WRONG_PASSWORD = "wrong-password"
        private const val NEW_EMAIL = "citizen@example.test"
        private const val NEW_PASSWORD = "password123"
        private const val FIRST_NAME = "Alex"
        private const val LAST_NAME = "Example"
        private const val MUNICIPALITY_ID = 1L
        private const val NO_CALLS = 0
        private const val ONE_CALL = 1
        private const val FUTURE = "2099-01-01T00:00:00Z"
        private fun oldPair() = AuthTokenResponseDto("old-access", "old-refresh", "Bearer", FUTURE, FUTURE)
    }
}
