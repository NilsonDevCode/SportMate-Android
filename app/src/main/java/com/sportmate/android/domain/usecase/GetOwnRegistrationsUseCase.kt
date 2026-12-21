package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.OwnRegistrationPageBo
import com.sportmate.android.domain.repository.RegistrationRepository
import javax.inject.Inject

private const val FIRST_PAGE = 0
private const val DEFAULT_PAGE_SIZE = 50
private const val MIN_PAGE_SIZE = 1
private const val MAX_PAGE_SIZE = 100

class GetOwnRegistrationsUseCase @Inject constructor(private val repository: RegistrationRepository) {
    suspend operator fun invoke(page: Int = FIRST_PAGE, size: Int = DEFAULT_PAGE_SIZE): OwnRegistrationPageBo {
        require(page >= FIRST_PAGE)
        require(size in MIN_PAGE_SIZE..MAX_PAGE_SIZE)
        return repository.getOwnRegistrations(page, size)
    }
}
