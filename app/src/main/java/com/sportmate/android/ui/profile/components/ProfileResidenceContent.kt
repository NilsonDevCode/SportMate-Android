package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.LocationBo

@Composable
internal fun ProfileResidenceContent(
    citizen: CitizenBo?,
    residence: LocationBo?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
        Text(stringResource(R.string.register_residence), style = MaterialTheme.typography.titleMedium)
        Text(
            text = when {
                residence != null && residence.localityName != null -> stringResource(R.string.profile_location_format, residence.localityName, residence.municipalityName, residence.provinceName)
                residence != null -> stringResource(R.string.register_location_detail, residence.municipalityName, residence.provinceName)
                citizen?.municipalityId != null -> stringResource(R.string.profile_residence_registered)
                else -> stringResource(R.string.profile_residence_unset)
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        val postal = citizen?.postalCode
        if (postal != null) Text(stringResource(R.string.profile_postal_code, postal), style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileResidenceContentPreview() {
    SportMateTheme { ProfileResidenceContent(null, null) }
}
