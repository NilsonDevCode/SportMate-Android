package com.sportmate.android.ui.activity.manage.form

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.ui.create.form.CreateEventForm

private const val EMPTY_TEXT = ""

data class ManageEventDraft(
    val fields: CreateEventForm = CreateEventForm(),
    val changeReason: String = EMPTY_TEXT,
    val cancellationReason: String = EMPTY_TEXT,
)

internal fun EventBo.toDraft(): ManageEventDraft = ManageEventDraft(
    fields = CreateEventForm(
        title = title,
        description = description,
        mapsUrl = mapsUrl,
        capacity = capacity.toString(),
        startsAt = startsAt,
    ),
)
