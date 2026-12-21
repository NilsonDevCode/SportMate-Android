package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.SportBo

interface SportRepository {
    suspend fun getSports(): List<SportBo>
}
