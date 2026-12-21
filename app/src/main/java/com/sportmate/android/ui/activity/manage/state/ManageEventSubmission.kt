package com.sportmate.android.ui.activity.manage.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.NetworkFailure

enum class ManageEventAction { UPDATE, CANCEL }

data class ManageEventSubmission(
    val action: ManageEventAction? = null,
    val updatedEvent: EventBo? = null,
    val validationError: Int? = null,
    val error: NetworkFailure.Kind? = null,
    val needsReload: Boolean = false,
    val confirmCancellation: Boolean = false,
) {
    val isSubmitting: Boolean get() = action != null
    val canEdit: Boolean get() = !isSubmitting && !needsReload && updatedEvent == null
}
