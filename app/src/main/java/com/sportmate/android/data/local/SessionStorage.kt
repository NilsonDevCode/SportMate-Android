package com.sportmate.android.data.local

import com.sportmate.android.data.dto.AuthTokenResponseDto

/** Called serially on the IO dispatcher by the session repository. */
interface SessionStorage {
    fun read(): AuthTokenResponseDto?
    fun save(tokens: AuthTokenResponseDto)
    fun clear()
}
