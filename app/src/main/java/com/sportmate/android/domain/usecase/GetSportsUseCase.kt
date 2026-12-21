package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.repository.SportRepository
import javax.inject.Inject

class GetSportsUseCase @Inject constructor(private val repository: SportRepository) {
    suspend operator fun invoke(): List<SportBo> = repository.getSports()
}
