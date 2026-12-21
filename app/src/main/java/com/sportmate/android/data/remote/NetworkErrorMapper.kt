package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.ApiErrorDto
import com.sportmate.android.domain.model.NetworkFailure
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException

private const val BAD_REQUEST = 400
private const val UNAUTHORIZED = 401
private const val FORBIDDEN = 403
private const val NOT_FOUND = 404
private const val CONFLICT = 409
private const val TOO_MANY_REQUESTS = 429
private const val SERVER_ERROR_START = 500
private const val SERVER_ERROR_END = 599
private const val RETRY_AFTER = "Retry-After"
private const val HTTP_DATE = "EEE, dd MMM yyyy HH:mm:ss zzz"
private const val GMT = "GMT"
private const val NO_WAIT_MILLIS = 0L

class NetworkErrorMapper @Inject constructor(private val json: Json) {
    suspend fun <T> call(block: suspend () -> T): T = try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (failure: NetworkFailure) {
        throw failure
    } catch (error: HttpException) {
        throw mapHttp(error)
    } catch (error: SerializationException) {
        throw NetworkFailure(NetworkFailure.Kind.SERIALIZATION)
    } catch (error: SocketTimeoutException) {
        throw NetworkFailure(NetworkFailure.Kind.TIMEOUT)
    } catch (error: UnknownHostException) {
        throw NetworkFailure(NetworkFailure.Kind.OFFLINE)
    } catch (error: IOException) {
        throw NetworkFailure(NetworkFailure.Kind.CONNECTION)
    } catch (error: Exception) {
        throw NetworkFailure(NetworkFailure.Kind.UNEXPECTED)
    }

    private fun mapHttp(error: HttpException): NetworkFailure {
        val response = error.response()
        val body = try {
            response?.errorBody()?.use { json.decodeFromString<ApiErrorDto>(it.string()) }
        } catch (_: Exception) {
            null
        }
        val kind = when (error.code()) {
            BAD_REQUEST -> NetworkFailure.Kind.VALIDATION
            UNAUTHORIZED -> NetworkFailure.Kind.UNAUTHORIZED
            FORBIDDEN -> NetworkFailure.Kind.FORBIDDEN
            NOT_FOUND -> NetworkFailure.Kind.NOT_FOUND
            CONFLICT -> NetworkFailure.Kind.CONFLICT
            TOO_MANY_REQUESTS -> NetworkFailure.Kind.THROTTLED
            in SERVER_ERROR_START..SERVER_ERROR_END -> NetworkFailure.Kind.SERVER
            else -> NetworkFailure.Kind.UNEXPECTED
        }
        return NetworkFailure(
            kind = kind,
            status = error.code(),
            code = body?.code,
            invalidFields = body?.invalidFields.orEmpty(),
            retryAfterMillis = retryDelay(response?.headers()?.get(RETRY_AFTER)),
        )
    }

    private fun retryDelay(header: String?): Long {
        if (header == null) return NO_WAIT_MILLIS
        header.toLongOrNull()?.let { seconds ->
            return TimeUnit.SECONDS.toMillis(seconds.coerceAtLeast(NO_WAIT_MILLIS))
        }
        return try {
            val format = SimpleDateFormat(HTTP_DATE, Locale.US).apply {
                timeZone = TimeZone.getTimeZone(GMT)
                isLenient = false
            }
            val date = format.parse(header) ?: return NO_WAIT_MILLIS
            (date.time - System.currentTimeMillis()).coerceAtLeast(NO_WAIT_MILLIS)
        } catch (_: Exception) {
            NO_WAIT_MILLIS
        }
    }
}
