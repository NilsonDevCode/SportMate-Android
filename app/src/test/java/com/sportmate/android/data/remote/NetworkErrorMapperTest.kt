package com.sportmate.android.data.remote

import com.sportmate.android.domain.model.NetworkFailure
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class NetworkErrorMapperTest {
    private val mapper = NetworkErrorMapper(Json { ignoreUnknownKeys = true })

    @Test
    fun keepsApplicationCodeAndRetryAfterButNotRawMessage() = runTest {
        val raw = okhttp3.Response.Builder()
            .request(Request.Builder().url("https://example.test/").build())
            .protocol(Protocol.HTTP_1_1)
            .code(429)
            .message("Synthetic response")
            .header("Retry-After", "3")
            .build()
        val body = """{"status":429,"code":"SYNTHETIC_CODE","message":"not for UI","invalidFields":[]}"""
        try {
            mapper.call<Unit> { throw HttpException(Response.error<Unit>(body.toResponseBody(), raw)) }
            fail("Expected a network failure")
        } catch (failure: NetworkFailure) {
            assertEquals(NetworkFailure.Kind.THROTTLED, failure.kind)
            assertEquals("SYNTHETIC_CODE", failure.code)
            assertEquals(3000L, failure.retryAfterMillis)
            assertEquals(null, failure.message)
        }
    }

    @Test
    fun doesNotConvertCancellationIntoAnError() = runTest {
        val cancellation = CancellationException("Synthetic cancellation")
        try {
            mapper.call<Unit> { throw cancellation }
            fail("Expected cancellation")
        } catch (caught: CancellationException) {
            assertSame(cancellation, caught)
        }
    }
}
