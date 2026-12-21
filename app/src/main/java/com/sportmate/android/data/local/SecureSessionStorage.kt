package com.sportmate.android.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.sportmate.android.data.dto.AuthTokenResponseDto
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileNotFoundException
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import kotlinx.serialization.json.Json

private const val MISSING_KEY_MESSAGE = "Session key missing"
private const val CLEARED_BYTE: Byte = 0
private const val KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "sportmate.session.v1"
private const val FILE_NAME = "sportmate-session.enc"
private const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
private const val KEY_BITS = 256
private const val TAG_BITS = 128
private const val IV_BYTES = 12
private const val FORMAT_VERSION = 1
private const val VERSION_BYTES = 4
private const val TAG_BYTES = 16

class SecureSessionStorage internal constructor(
    path: File,
    private val keyAlias: String,
    private val json: Json,
) : SessionStorage {
    @Inject
    constructor(@ApplicationContext context: Context, json: Json) :
        this(File(context.noBackupFilesDir, FILE_NAME), KEY_ALIAS, json)

    private val file = AtomicFile(path)

    override fun read(): AuthTokenResponseDto? {
        val encrypted = try {
            file.readFully()
        } catch (_: FileNotFoundException) {
            return null
        }
        require(encrypted.size >= VERSION_BYTES + IV_BYTES + TAG_BYTES)
        val buffer = ByteBuffer.wrap(encrypted)
        require(buffer.int == FORMAT_VERSION)
        val iv = ByteArray(IV_BYTES).also { buffer.get(it) }
        val ciphertext = ByteArray(buffer.remaining()).also { buffer.get(it) }
        val key = keyStore().getKey(keyAlias, null) as? SecretKey ?: error(MISSING_KEY_MESSAGE)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val plaintext = cipher.doFinal(ciphertext)
        return try {
            json.decodeFromString<AuthTokenResponseDto>(plaintext.toString(Charsets.UTF_8))
        } finally {
            plaintext.fill(CLEARED_BYTE)
        }
    }

    override fun save(tokens: AuthTokenResponseDto) {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val plaintext = json.encodeToString(AuthTokenResponseDto.serializer(), tokens).toByteArray(Charsets.UTF_8)
        val ciphertext = try {
            cipher.doFinal(plaintext)
        } finally {
            plaintext.fill(CLEARED_BYTE)
        }
        val iv = cipher.iv
        require(iv.size == IV_BYTES)
        val payload = ByteBuffer.allocate(VERSION_BYTES + IV_BYTES + ciphertext.size)
            .putInt(FORMAT_VERSION)
            .put(iv)
            .put(ciphertext)
            .array()
        val stream = file.startWrite()
        try {
            stream.write(payload)
        } catch (error: Exception) {
            file.failWrite(stream)
            throw error
        }
        file.finishWrite(stream)
        check(file.readFully().contentEquals(payload))
    }

    override fun clear() {
        // Destroy the key before deleting the ciphertext; stale files cannot restore a session.
        val store = keyStore()
        if (store.containsAlias(keyAlias)) store.deleteEntry(keyAlias)
        check(!store.containsAlias(keyAlias))
        file.delete()
    }

    private fun keyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    private fun getOrCreateKey(): SecretKey {
        val current = keyStore().getKey(keyAlias, null) as? SecretKey
        if (current != null) return current
        val specification = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_BITS)
            .setRandomizedEncryptionRequired(true)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
            init(specification)
        }.generateKey()
    }
}
