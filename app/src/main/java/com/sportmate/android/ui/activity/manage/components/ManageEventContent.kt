package com.sportmate.android.ui.activity.manage.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.sportmate.android.core.components.SportMatePrimaryButton
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.ui.activity.manage.ManageEventUiState
import com.sportmate.android.ui.activity.manage.state.ManageEventAction
import com.sportmate.android.ui.create.form.CreateEventForm
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun ManageEventContent(
    state: ManageEventUiState,
    onFields: (CreateEventForm) -> Unit,
    onChangeReason: (String) -> Unit,
    onCancellationReason: (String) -> Unit,
    onSearch: (Boolean) -> Unit,
    onSelect: (LocationBo) -> Unit,
    onSave: () -> Unit,
    onRequestCancellation: () -> Unit,
    onDismissCancellation: () -> Unit,
    onConfirmCancellation: () -> Unit,
    onReload: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val operation = state.submission
    val updated = operation.updatedEvent
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l)),
    ) {
        if (state.isRetryBlocked) Text(stringResource(R.string.create_retry_blocked))
        when {
            operation.isSubmitting -> SportMateLoading(stringResource(if (operation.action == ManageEventAction.CANCEL) R.string.manage_cancelling else R.string.manage_saving))
            updated != null -> {
                Text(stringResource(if (updated.status == EventStatus.CANCELLED) R.string.manage_cancelled_success else R.string.manage_saved_success), style = MaterialTheme.typography.titleLarge)
                Text(updated.title)
                SportMatePrimaryButton(stringResource(R.string.manage_return), onBack, modifier = Modifier.fillMaxWidth())
            }
            operation.needsReload -> {
                operation.error?.let { SportMateFormError(it.messageRes()) }
                Text(stringResource(R.string.manage_reload_required))
                SportMatePrimaryButton(stringResource(R.string.manage_reload), onReload, enabled = !state.isRetryBlocked, modifier = Modifier.fillMaxWidth())
            }
            state.isLoading -> SportMateLoading(stringResource(R.string.auth_loading))
            state.loadError != null -> {
                SportMateFormError(state.loadError.messageRes())
                SportMatePrimaryButton(stringResource(R.string.auth_retry), onReload, enabled = !state.isRetryBlocked, modifier = Modifier.fillMaxWidth())
            }
            !state.canEdit -> {
                Text(stringResource(R.string.manage_not_editable))
                SportMateSecondaryButton(stringResource(R.string.manage_return), onBack, modifier = Modifier.fillMaxWidth())
            }
            else -> ManageEventFormContent(state, onFields, onChangeReason, onCancellationReason, onSearch, onSelect,
                onSave, onRequestCancellation, onDismissCancellation, onConfirmCancellation)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ManageEventContentPreview() {
    SportMateTheme { ManageEventContent(ManageEventUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}) }
}
