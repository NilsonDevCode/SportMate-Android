package com.sportmate.android.ui.welcome.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateLogoWithName
import com.sportmate.android.core.theme.SportMateTheme

@Composable
fun WelcomeContent(
    onStartClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(
                    max = dimensionResource(
                        R.dimen.welcome_content_max_width,
                    ),
                )
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = dimensionResource(
                        R.dimen.screen_horizontal_padding,
                    ),
                    vertical = dimensionResource(
                        R.dimen.spacing_l,
                    ),
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_l),
            ),
        ) {
            SportMateLogoWithName()

            WelcomeHero()

            WelcomeIntroduction()

            WelcomeActions(
                onStartClick = onStartClick,
                onLoginClick = onLoginClick,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeContentPreview() {
    SportMateTheme {
        WelcomeContent(
            onStartClick = {},
            onLoginClick = {},
        )
    }
}
