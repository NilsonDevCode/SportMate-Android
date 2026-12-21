package com.sportmate.android.ui.profile

import com.sportmate.android.data.dto.UserProfileDto
import com.sportmate.android.data.dto.UserRoleEnum
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.LocationBo

internal object ProfileTestFixtures {
    const val ID = "00000000-0000-0000-0000-000000000001"
    const val OTHER_ID = "00000000-0000-0000-0000-000000000002"
    const val CURRENT_PASSWORD = "Demo123!"
    const val NEW_PASSWORD = "Other123!"
    const val FUTURE = "2099-01-01T00:00:00Z"
    const val POSTAL = "03201"
    val citizen = CitizenBo(ID, "Alex", "Example", "citizen@example.test", 1L, null, null)
    val residence = LocationBo(2L, "Elche", 3L, "Elche", "Alicante", listOf(POSTAL))
    val updated = citizen.copy(firstName = "Updated", municipalityId = 2L, localityId = 3L, postalCode = POSTAL)

    fun profileDto(account: CitizenBo = citizen, role: UserRoleEnum = UserRoleEnum.CITIZEN): UserProfileDto = UserProfileDto(
        id = account.id,
        email = account.email,
        firstName = account.firstName,
        lastName = account.lastName,
        role = role,
        municipalityId = account.municipalityId,
        localityId = account.localityId,
        postalCode = account.postalCode,
        createdAt = FUTURE,
        updatedAt = FUTURE,
    )
}
