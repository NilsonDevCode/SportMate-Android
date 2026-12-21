package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.AuthTokenResponseDto
import com.sportmate.android.data.dto.ChangePasswordRequestDto
import com.sportmate.android.data.dto.DeleteAccountRequestDto
import com.sportmate.android.data.dto.LoginRequestDto
import com.sportmate.android.data.dto.RefreshTokenRequestDto
import com.sportmate.android.data.dto.RegisterRequestDto
import com.sportmate.android.data.dto.UpdateUserProfileRequestDto
import com.sportmate.android.data.dto.UserProfileDto
import com.sportmate.android.data.local.SessionStorage
import com.sportmate.android.data.remote.AccountApiService
import com.sportmate.android.data.remote.AuthApiService
import com.sportmate.android.data.remote.NetworkErrorMapper
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.model.ResidenceUpdateBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.ui.profile.ProfileTestFixtures
import com.sportmate.android.ui.profile.ProfileTestFixtures.CURRENT_PASSWORD
import com.sportmate.android.ui.profile.ProfileTestFixtures.FUTURE
import com.sportmate.android.ui.profile.ProfileTestFixtures.NEW_PASSWORD
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AccountRepositoryImplTest {
    @Test
    fun profilePatchPublishesServerResponseToSharedSession() = runTest {
        val fixture = authenticatedFixture()
        fixture.api.updatedProfile = ProfileTestFixtures.profileDto(ProfileTestFixtures.updated)
        val update = ProfileUpdateBo(firstName = "Updated", residence = ResidenceUpdateBo(2L, 3L, ProfileTestFixtures.POSTAL))
        val result = fixture.repository.updateProfile(update)
        assertEquals(ProfileTestFixtures.updated, result)
        assertEquals(SessionState.Authenticated(result), fixture.auth.session.value)
        assertEquals(1, fixture.api.updateCalls)
        assertEquals(2L, fixture.api.patchRequest?.residence?.municipalityId)
        assertEquals("Bearer access-token", fixture.api.lastAuthorization)
        assertNotNull(fixture.storage.current)
    }

    @Test
    fun profileRefreshUpdatesSessionFromServerWithoutOptimisticFields() = runTest {
        val fixture = authenticatedFixture()
        fixture.api.profile = ProfileTestFixtures.profileDto(ProfileTestFixtures.updated)
        assertEquals(ProfileTestFixtures.updated, fixture.repository.refreshProfile())
        assertEquals(SessionState.Authenticated(ProfileTestFixtures.updated), fixture.auth.session.value)
        assertEquals(2, fixture.api.profileCalls)
        assertEquals(0, fixture.api.updateCalls)
    }

    @Test
    fun responseForDifferentIdentityIsNeverPublished() = runTest {
        val fixture = authenticatedFixture()
        fixture.api.updatedProfile = ProfileTestFixtures.profileDto(ProfileTestFixtures.updated.copy(id = ProfileTestFixtures.OTHER_ID))
        expectFailure(NetworkFailure.Kind.FORBIDDEN) { fixture.repository.updateProfile(ProfileUpdateBo(firstName = "Updated")) }
        assertNull(fixture.storage.current)
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.SIGN_IN_AGAIN), fixture.auth.session.value)
    }

    @Test
    fun successfulPasswordChangeClearsLocalCredentialsWithoutRefreshOrReplay() = runTest {
        val fixture = authenticatedFixture()
        fixture.repository.changePassword(PasswordChangeBo(CURRENT_PASSWORD, NEW_PASSWORD, NEW_PASSWORD))
        assertEquals(1, fixture.api.passwordCalls)
        assertEquals(NEW_PASSWORD, fixture.api.passwordRequest?.newPassword)
        assertEquals(0, fixture.api.refreshCalls)
        assertEquals(0, fixture.api.logoutCalls)
        assertNull(fixture.storage.current)
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.PASSWORD_CHANGED), fixture.auth.session.value)
    }

    @Test
    fun successfulDeletionDoesNotRestoreDeletedAccount() = runTest {
        val fixture = authenticatedFixture()
        fixture.repository.deleteAccount(CURRENT_PASSWORD)
        assertEquals(1, fixture.api.deletionCalls)
        assertEquals(CURRENT_PASSWORD, fixture.api.deletionRequest?.currentPassword)
        assertNull(fixture.storage.current)
        fixture.auth.restoreSession()
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.ACCOUNT_DELETED), fixture.auth.session.value)
        assertEquals(1, fixture.api.profileCalls)
        assertEquals(0, fixture.api.refreshCalls)
    }

    @Test
    fun rejectedCurrentPasswordDoesNotRotateOrClearAValidSession() = runTest {
        val fixture = authenticatedFixture()
        fixture.api.failure = HttpException(Response.error<Unit>(401, "{}".toResponseBody()))
        expectFailure(NetworkFailure.Kind.UNAUTHORIZED) { fixture.repository.changePassword(PasswordChangeBo(CURRENT_PASSWORD, NEW_PASSWORD, NEW_PASSWORD)) }
        assertEquals(1, fixture.api.passwordCalls)
        assertEquals(0, fixture.api.refreshCalls)
        assertNotNull(fixture.storage.current)
        assertTrue(fixture.auth.session.value is SessionState.Authenticated)
    }

    @Test
    fun uncertainDeletionClosesLocalSessionWithoutClaimingSuccess() = runTest {
        val fixture = authenticatedFixture()
        fixture.api.failure = SocketTimeoutException("Synthetic timeout")
        expectFailure(NetworkFailure.Kind.TIMEOUT) { fixture.repository.deleteAccount(CURRENT_PASSWORD) }
        assertEquals(1, fixture.api.deletionCalls)
        assertEquals(0, fixture.api.refreshCalls)
        assertNull(fixture.storage.current)
        assertEquals(SessionState.Unauthenticated(SessionState.Notice.ACCOUNT_CHANGE_UNCERTAIN), fixture.auth.session.value)
    }

    @Test
    fun storageFailureAfterConfirmedDeletionNeverLeavesAuthenticatedUi() = runTest {
        val fixture = authenticatedFixture()
        fixture.storage.failClear = true
        fixture.repository.deleteAccount(CURRENT_PASSWORD)
        assertEquals(SessionState.Unavailable(NetworkFailure.Kind.STORAGE), fixture.auth.session.value)
        fixture.storage.failClear = false
        fixture.auth.restoreSession()
        assertNull(fixture.storage.current)
        assertTrue(fixture.auth.session.value is SessionState.Unauthenticated)
        assertEquals(1, fixture.api.deletionCalls)
        assertEquals(1, fixture.api.profileCalls)
    }

    private suspend fun authenticatedFixture(): Fixture = Fixture().also { it.auth.restoreSession() }

    private suspend fun expectFailure(kind: NetworkFailure.Kind, block: suspend () -> Unit) {
        try {
            block()
            fail("Expected NetworkFailure")
        } catch (failure: NetworkFailure) {
            assertEquals(kind, failure.kind)
        }
    }

    private class Fixture {
        val storage = FakeStorage(AuthTokenResponseDto("access-token", "refresh-token", "Bearer", FUTURE, FUTURE))
        val api = FakeApi()
        val auth = AuthRepositoryImpl(api, storage, NetworkErrorMapper(Json { ignoreUnknownKeys = true }))
        val repository = AccountRepositoryImpl(api, auth)
    }

    private class FakeStorage(var current: AuthTokenResponseDto?) : SessionStorage {
        var failClear = false
        override fun read(): AuthTokenResponseDto? = current
        override fun save(tokens: AuthTokenResponseDto) { current = tokens }
        override fun clear() {
            if (failClear) throw IOException("Synthetic storage failure")
            current = null
        }
    }

    private class FakeApi : AuthApiService, AccountApiService {
        private val pair = AuthTokenResponseDto("fresh-access", "fresh-refresh", "Bearer", FUTURE, FUTURE)
        var profile = ProfileTestFixtures.profileDto()
        var updatedProfile = ProfileTestFixtures.profileDto(ProfileTestFixtures.updated)
        var failure: Exception? = null
        var profileCalls = 0
        var refreshCalls = 0
        var logoutCalls = 0
        var updateCalls = 0
        var passwordCalls = 0
        var deletionCalls = 0
        var patchRequest: UpdateUserProfileRequestDto? = null
        var passwordRequest: ChangePasswordRequestDto? = null
        var deletionRequest: DeleteAccountRequestDto? = null
        var lastAuthorization: String? = null

        override suspend fun register(request: RegisterRequestDto): AuthTokenResponseDto = pair
        override suspend fun login(request: LoginRequestDto): AuthTokenResponseDto = pair
        override suspend fun refresh(request: RefreshTokenRequestDto): AuthTokenResponseDto {
            refreshCalls++
            return pair
        }
        override suspend fun logout(request: RefreshTokenRequestDto) { logoutCalls++ }
        override suspend fun profile(authorization: String): UserProfileDto {
            profileCalls++
            return profile
        }
        override suspend fun updateProfile(authorization: String, request: UpdateUserProfileRequestDto): UserProfileDto {
            updateCalls++
            lastAuthorization = authorization
            patchRequest = request
            failure?.let { throw it }
            return updatedProfile
        }
        override suspend fun changePassword(authorization: String, request: ChangePasswordRequestDto) {
            passwordCalls++
            passwordRequest = request
            failure?.let { throw it }
        }
        override suspend fun deleteAccount(authorization: String, request: DeleteAccountRequestDto) {
            deletionCalls++
            deletionRequest = request
            failure?.let { throw it }
        }
    }
}
