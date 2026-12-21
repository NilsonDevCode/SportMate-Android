package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.ThemeRepository
import javax.inject.Inject

class ThemeUseCase @Inject constructor(private val repository: ThemeRepository) {
    val preference = repository.preference
    suspend fun setDarkTheme(enabled: Boolean) = repository.setDarkTheme(enabled)
}
