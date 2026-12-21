package com.sportmate.android.ui.eventdetail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.eventdetail.components.EventDetailContent

@Composable
fun EventDetailScreen(
    eventId: String,
    modifier: Modifier = Modifier,
    viewModel: EventDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(eventId) { viewModel.onEventChanged(eventId) }
    EventDetailContent(
        state = state,
        onRetry = viewModel::onRetry,
        onRegister = viewModel::onRegister,
        onCancel = viewModel::onCancelRegistration,
        onReconfirm = viewModel::onReconfirm,
        onMaps = { url ->
            val uri = Uri.parse(url)
            if (uri.scheme == "https" && uri.host in MAP_HOSTS && uri.userInfo == null) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, R.string.detail_maps_unavailable, Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, R.string.detail_maps_unavailable, Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier,
    )
}

private val MAP_HOSTS = setOf("www.google.com", "maps.google.com", "google.com", "maps.app.goo.gl", "goo.gl")

@Preview(showBackground = true)
@Composable
private fun EventDetailScreenPreview() {
    SportMateTheme { EventDetailContent(EventDetailUiState(), {}, {}, {}, {}, {}) }
}
