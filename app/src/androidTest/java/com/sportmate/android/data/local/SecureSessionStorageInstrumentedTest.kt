package com.sportmate.android.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sportmate.android.data.dto.AuthTokenResponseDto
import java.io.File
import java.util.UUID
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SecureSessionStorageInstrumentedTest {
    @Test
    fun encryptedRoundTripAndClearDoNotTouchRealSession() = withStorage { file, storage ->
        val tokens = fixture()
        storage.save(tokens)
        assertFalse(file.readBytes().toString(Charsets.UTF_8).contains(tokens.accessToken))
        assertFalse(file.readBytes().toString(Charsets.UTF_8).contains(tokens.refreshToken))
        val restored = requireNotNull(storage.read())
        assertEquals(tokens.accessToken, restored.accessToken)
        assertEquals(tokens.refreshToken, restored.refreshToken)
        storage.clear()
        assertNull(storage.read())
        assertFalse(file.exists())
    }

    @Test
    fun modifiedCiphertextCannotBeRestored() = withStorage { file, storage ->
        storage.save(fixture())
        val payload = file.readBytes()
        payload[payload.lastIndex] = (payload.last().toInt() xor 1).toByte()
        file.writeBytes(payload)
        assertThrows(Exception::class.java) { storage.read() }
    }

    private fun withStorage(block: (File, SecureSessionStorage) -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val id = UUID.randomUUID().toString()
        val file = File(context.cacheDir, "audit-session-$id.enc")
        val storage = SecureSessionStorage(file, "sportmate.audit.$id", Json)
        try {
            block(file, storage)
        } finally {
            storage.clear()
            file.delete()
        }
    }

    private fun fixture() = AuthTokenResponseDto(
        "synthetic-access-token", "synthetic-refresh-token", "Bearer",
        "2099-01-01T00:00:00Z", "2099-01-01T00:00:00Z",
    )
}
