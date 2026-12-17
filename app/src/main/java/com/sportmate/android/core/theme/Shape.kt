package com.sportmate.android.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import com.sportmate.android.R

@Composable
internal fun sportMateShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(dimensionResource(R.dimen.radius_s)),
    small = RoundedCornerShape(dimensionResource(R.dimen.radius_s)),
    medium = RoundedCornerShape(dimensionResource(R.dimen.radius_m)),
    large = RoundedCornerShape(dimensionResource(R.dimen.radius_l)),
    extraLarge = RoundedCornerShape(dimensionResource(R.dimen.radius_xl)),
)
