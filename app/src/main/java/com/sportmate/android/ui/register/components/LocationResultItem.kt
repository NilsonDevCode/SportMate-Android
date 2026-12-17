package com.sportmate.android.ui.register.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo

private const val PREVIEW_MUNICIPALITY_ID = 1L

@Composable
fun LocationResultItem(
    location: LocationBo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val isLocality = location.localityId != null

    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.spacing_m),
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_xxs),
            ),
        ) {
            Text(
                text = location.localityName ?: location.municipalityName,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = stringResource(
                    if (isLocality) {
                        R.string.register_location_type_locality
                    } else {
                        R.string.register_location_type_municipality
                    },
                ),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
            )

            Text(
                text = if (isLocality) {
                    stringResource(
                        R.string.register_location_detail,
                        location.municipalityName,
                        location.provinceName,
                    )
                } else {
                    location.provinceName
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationResultItemPreview() {
    SportMateTheme {
        LocationResultItem(
            location = LocationBo(
                municipalityId = PREVIEW_MUNICIPALITY_ID,
                municipalityName = stringResource(R.string.preview_municipality),
                localityId = null,
                localityName = null,
                provinceName = stringResource(R.string.preview_province),
                postalCodes = emptyList(),
            ),
            onClick = {},
        )
    }
}