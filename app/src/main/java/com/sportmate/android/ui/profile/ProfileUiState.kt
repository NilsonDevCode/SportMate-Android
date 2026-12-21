package com.sportmate.android.ui.profile

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.ThemePreference
import com.sportmate.android.ui.profile.state.ProfileDraft
import com.sportmate.android.ui.profile.state.ProfileSubmission

data class ProfileUiState(
    val citizen: CitizenBo? = null,
    val residence: LocationBo? = null,
    val themePreference: ThemePreference = ThemePreference.Loading,
    val draft: ProfileDraft = ProfileDraft(),
    val locations: LocationSearchBo? = null,
    val isSearchingLocations: Boolean = false,
    val locationError: NetworkFailure.Kind? = null,
    val submission: ProfileSubmission = ProfileSubmission(),
    val isRetryBlocked: Boolean = false,
) {
    val darkTheme: Boolean get() = themePreference.darkTheme
    val canEdit: Boolean get() = citizen != null && !submission.isWorking && !submission.needsReload
    val canSubmit: Boolean get() = canEdit && !isRetryBlocked
}
