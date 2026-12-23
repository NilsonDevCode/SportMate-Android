package com.sportmate.android.notification

import com.sportmate.android.data.dto.NotificationPageDto
import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.ApiRoutes
import com.sportmate.android.data.remote.NetworkErrorMapper
import com.sportmate.android.data.remote.NotificationApiService
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationType
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.http.GET
import retrofit2.http.PUT

class NotificationContractTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val fixture = """
        {"content":[{"id":"${NotificationFixtures.FIRST}","eventId":"${NotificationFixtures.EVENT}",
        "type":"EVENT_CHANGED","title":"Training","reason":"Weather",
        "previousStartsAt":"${NotificationFixtures.PREVIOUS}","startsAt":"${NotificationFixtures.START}",
        "eventRevision":2,"createdAt":"${NotificationFixtures.CREATED}","readAt":null,"navigable":true}],
        "page":0,"totalElements":51,"unreadCount":12}
    """.trimIndent()

    @Test
    fun wrapperUsesContentAndGlobalUnreadCount() {
        val page = json.decodeFromString<NotificationPageDto>(fixture).toBo()
        assertEquals(51L, page.totalElements)
        assertEquals(12L, page.unreadCount)
        assertEquals(1, page.content.size)
        assertTrue(page.hasMore(1))
        assertFalse(page.copy(page = 50).hasMore(1))
    }

    @Test
    fun mapsEventRevisionAndBothDates() {
        val item = json.decodeFromString<NotificationPageDto>(fixture).toBo().content.single()
        assertEquals(NotificationType.EVENT_CHANGED, item.type)
        assertEquals(2L, item.eventRevision)
        assertEquals(Instant.parse(NotificationFixtures.PREVIOUS), item.previousStartsAt)
        assertEquals(Instant.parse(NotificationFixtures.START), item.startsAt)
        assertEquals(NotificationFixtures.EVENT, item.eventId)
    }

    @Test
    fun nullableReadAtDistinguishesReadAndUnread() {
        val unread = json.decodeFromString<NotificationPageDto>(fixture).toBo().content.single()
        val read = json.decodeFromString<NotificationPageDto>(fixture.replace(
            "\"readAt\":null", "\"readAt\":\"${NotificationFixtures.READ}\"",
        )).toBo().content.single()
        assertTrue(unread.isUnread)
        assertNull(unread.readAt)
        assertFalse(read.isUnread)
        assertEquals(Instant.parse(NotificationFixtures.READ), read.readAt)
    }

    @Test
    fun expelledNotificationPreservesNavigationPermission() {
        val item = json.decodeFromString<NotificationPageDto>(fixture.replace("EVENT_CHANGED", "PARTICIPANT_EXPELLED").replace("\"navigable\":true", "\"navigable\":false"))
            .toBo().content.single()
        assertEquals(NotificationType.PARTICIPANT_EXPELLED, item.type)
        assertFalse(item.navigable)
    }

    @Test(expected = SerializationException::class)
    fun missingUnreadCountCannotBeInterpretedAsZero() {
        json.decodeFromString<NotificationPageDto>(fixture.replace(",\"unreadCount\":12", ""))
    }

    @Test
    fun retrofitUsesExactBackendRoutesAndMethods() {
        val methods = NotificationApiService::class.java.methods.associateBy { it.name }
        assertEquals("api/v1/notifications", methods.getValue("getNotifications").getAnnotation(GET::class.java)?.value)
        assertEquals("api/v1/notifications/{notificationId}/read", methods.getValue("markRead").getAnnotation(PUT::class.java)?.value)
        assertEquals("notificationId", ApiRoutes.NOTIFICATION_ID)
    }

    @Test
    fun typedNetworkFailureIsPreservedByTransportMapper() = runTest {
        val failure = NetworkFailure(NetworkFailure.Kind.FORBIDDEN)
        val result = runCatching { NetworkErrorMapper(json).call<Unit> { throw failure } }
        assertSame(failure, result.exceptionOrNull())
    }
}
