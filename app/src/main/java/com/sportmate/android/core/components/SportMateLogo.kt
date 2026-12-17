package com.sportmate.android.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme

@Composable
fun SportMateLogo(
        modifier: Modifier = Modifier,
        ) {
    Image(
            painter = painterResource(R.drawable.ic_logo_lime),
            contentDescription = null,
            modifier = modifier.size(
                    dimensionResource(R.dimen.logo_mark_size)
            ),
            )
}

@Preview(showBackground = true)
@Composable
private fun SportMateLogoPreview() {
    SportMateTheme {
        SportMateLogo()
    }
}
