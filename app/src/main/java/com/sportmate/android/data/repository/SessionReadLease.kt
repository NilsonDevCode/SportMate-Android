package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.AuthTokenResponseDto

/** Snapshot of one authenticated session, not a new identity after refresh or logout. */
internal class SessionReadLease(val generation: Long, val citizenId: String, val pair: AuthTokenResponseDto)
