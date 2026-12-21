package com.sportmate.android.ui.activity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.ui.activity.state.ActivityCollection
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun ActivityPageFooter(
    collection: ActivityCollection<*>,
    isRetryBlocked: Boolean,
    onRefresh: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        when {
            collection.isLoading || collection.isLoadingMore -> SportMateLoading(stringResource(R.string.auth_loading))
            collection.error != null -> {
                SportMateFormError(collection.error.messageRes())
                SportMateSecondaryButton(stringResource(R.string.auth_retry), if (collection.hasMore) onMore else onRefresh,
                    enabled = !isRetryBlocked, modifier = Modifier.fillMaxWidth())
            }
            collection.items.isEmpty() -> Text(stringResource(if (collection.hasMore) R.string.activity_empty_page else R.string.activity_empty),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (collection.hasMore && !collection.isLoadingMore && !collection.isLoading && collection.error == null) {
            SportMateSecondaryButton(stringResource(R.string.home_load_more), onMore, enabled = !isRetryBlocked,
                modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivityPageFooterPreview() {
    SportMateTheme { ActivityPageFooter(ActivityCollection<Nothing>(isLoading = false, error = NetworkFailure.Kind.OFFLINE), false, {}, {}) }
}
