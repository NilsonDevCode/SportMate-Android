package com.sportmate.android.notification

import com.sportmate.android.data.dto.AuthTokenResponseDto
import com.sportmate.android.data.dto.LoginRequestDto
import com.sportmate.android.data.dto.NotificationPageDto
import com.sportmate.android.data.dto.RefreshTokenRequestDto
import com.sportmate.android.data.dto.RegisterRequestDto
import com.sportmate.android.data.dto.UserProfileDto
import com.sportmate.android.data.dto.UserRoleEnum
import com.sportmate.android.data.local.SessionStorage
import com.sportmate.android.data.remote.AuthApiService
import com.sportmate.android.data.remote.NetworkErrorMapper
import com.sportmate.android.data.remote.NotificationApiService
import com.sportmate.android.data.repository.AuthRepositoryImpl
import com.sportmate.android.data.repository.NotificationRepositoryImpl
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.NetworkFailure
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

private const val FUTURE_EXPIRY = "2099-12-31T23:59:59Z"
private const val ACCESS = "notification-test-access"
private const val REFRESH = "notification-test-refresh"
private const val BEARER = "Bearer"

class NotificationRepositoryImplTest {
    @Test
    fun validOwnerUsesAuthenticatedTransportForReadAndWrite() = runTest {
        val fixture = authenticatedFixture()
        fixture.repository.getNotifications(NotificationFixtures.OWNER, 0, 50)
        fixture.repository.markRead(NotificationFixtures.OWNER, NotificationFixtures.FIRST)
        assertEquals(listOf(Triple("$BEARER $ACCESS", 0, 50)), fixture.api.reads)
        assertEquals(listOf("$BEARER $ACCESS" to NotificationFixtures.FIRST), fixture.api.writes)
    }

    @Test
    fun differentOwnerCannotReachNotificationApi() = runTest {
        val fixture = authenticatedFixture()
        assertForbidden { fixture.repository.getNotifications(NotificationFixtures.OTHER_OWNER, 0, 50) }
        assertForbidden { fixture.repository.markRead(NotificationFixtures.OTHER_OWNER, NotificationFixtures.FIRST) }
        assertTrue(fixture.api.reads.isEmpty())
        assertTrue(fixture.api.writes.isEmpty())
    }

    @Test
    fun requestFromPreviousAccountIsRejectedAfterNewLogin() = runTest {
        val fixture = authenticatedFixture()
        fixture.auth.logout()
        fixture.authApi.citizen = NotificationFixtures.other
        fixture.auth.login(NotificationFixtures.other.email, "Test-password-123")
        assertForbidden { fixture.repository.markRead(NotificationFixtures.OWNER, NotificationFixtures.FIRST) }
        fixture.repository.getNotifications(NotificationFixtures.OTHER_OWNER, 0, 50)
        assertTrue(fixture.api.writes.isEmpty())
        assertEquals(1, fixture.api.reads.size)
    }

    @Test
    fun unauthorizedWriteRefreshesSessionButNeverReplaysMutation() = runTest {
        val fixture = authenticatedFixture()
        fixture.api.failure = HttpException(Response.error<Unit>(401, "{}".toResponseBody()))
        val failure = runCatching { fixture.repository.markRead(NotificationFixtures.OWNER, NotificationFixtures.FIRST) }
            .exceptionOrNull() as NetworkFailure
        assertEquals(NetworkFailure.Kind.UNAUTHORIZED, failure.kind)
        assertEquals(1, fixture.authApi.refreshCalls)
        assertEquals(1, fixture.api.writes.size)
    }

    private suspend fun assertForbidden(action: suspend () -> Unit) {
        val error = runCatching { action() }.exceptionOrNull() as NetworkFailure
        assertEquals(NetworkFailure.Kind.FORBIDDEN, error.kind)
    }

    private suspend fun authenticatedFixture(): Fixture = Fixture().also { it.auth.restoreSession() }

    private class Fixture {
        val authApi = FakeAuthApi()
        val api = FakeNotificationApi()
        val auth = AuthRepositoryImpl(authApi, FakeStorage(authApi.tokens), NetworkErrorMapper(Json { ignoreUnknownKeys = true }))
        val repository = NotificationRepositoryImpl(api, auth)
    }

    private class FakeStorage(private var tokens: AuthTokenResponseDto?) : SessionStorage {
        override fun read(): AuthTokenResponseDto? = tokens
        override fun save(tokens: AuthTokenResponseDto) { this.tokens = tokens }
        override fun clear() { tokens = null }
    }

    private class FakeAuthApi : AuthApiService {
        val tokens = AuthTokenResponseDto(ACCESS, REFRESH, BEARER, FUTURE_EXPIRY, FUTURE_EXPIRY)
        var citizen: CitizenBo = NotificationFixtures.citizen
        var refreshCalls = 0
        override suspend fun register(request: RegisterRequestDto): AuthTokenResponseDto = tokens
        override suspend fun login(request: LoginRequestDto): AuthTokenResponseDto = tokens
        override suspend fun refresh(request: RefreshTokenRequestDto): AuthTokenResponseDto {
            refreshCalls++
            return tokens
        }
        override suspend fun logout(request: RefreshTokenRequestDto) = Unit
        override suspend fun profile(authorization: String): UserProfileDto = UserProfileDto(
            id = citizen.id,
            email = citizen.email,
            firstName = citizen.firstName,
            lastName = citizen.lastName,
            role = UserRoleEnum.CITIZEN,
            municipalityId = citizen.municipalityId,
            localityId = citizen.localityId,
            postalCode = citizen.postalCode,
            createdAt = NotificationFixtures.CREATED,
            updatedAt = NotificationFixtures.CREATED,
        )
    }

    private class FakeNotificationApi : NotificationApiService {
        val reads = mutableListOf<Triple<String, Int, Int>>()
        val writes = mutableListOf<Pair<String, String>>()
        var failure: Exception? = null
        override suspend fun getNotifications(authorization: String, page: Int, size: Int, filter: String): NotificationPageDto {
            reads.add(Triple(authorization, page, size))
            return NotificationPageDto(emptyList(), page, 0L, 0L)
        }
        override suspend fun unreadCount(authorization: String) = com.sportmate.android.data.dto.NotificationUnreadCountDto(0L)
        override suspend fun markAllRead(authorization: String) = Unit
        override suspend fun deleteNotification(authorization: String, notificationId: String) = Unit
        override suspend fun deleteRead(authorization: String) = Unit
        override suspend fun markRead(authorization: String, notificationId: String) {
            writes.add(authorization to notificationId)
            failure?.let { throw it }
        }
    }
}
