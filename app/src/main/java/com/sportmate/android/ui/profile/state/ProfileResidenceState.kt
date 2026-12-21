package com.sportmate.android.ui.profile.state

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.ThemePreference

internal data class ProfileResidenceKey(
    val municipalityId: Long,
    val localityId: Long?,
    val postalCode: String?,
)

internal data class ProfileResidenceState(
    val key: ProfileResidenceKey? = null,
    val location: LocationBo? = null,
)

internal fun CitizenBo.residenceKey(): ProfileResidenceKey? = municipalityId?.let {
    ProfileResidenceKey(it, localityId, postalCode)
}

internal fun LocationBo.matches(key: ProfileResidenceKey): Boolean =
    municipalityId == key.municipalityId && localityId == key.localityId &&
        (key.postalCode == null || key.postalCode in postalCodes)

internal data class ProfileIdentityState(
    val citizen: CitizenBo?,
    val residence: LocationBo?,
    val themePreference: ThemePreference,
)
