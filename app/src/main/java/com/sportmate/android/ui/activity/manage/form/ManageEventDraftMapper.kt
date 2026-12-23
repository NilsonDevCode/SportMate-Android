package com.sportmate.android.ui.activity.manage.form

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo
import com.sportmate.android.domain.model.EventUpdateBo

internal fun ManageEventDraft.toUpdate(original: EventBo): EventUpdateBo = EventUpdateBo(
    event = EventCreationBo(
        sportId = fields.sport?.id ?: original.sportId,
        municipalityId = fields.location?.municipalityId ?: original.municipalityId,
        localityId = fields.location?.let { requireNotNull(it.localityId) } ?: original.localityId,
        title = fields.title.trim(),
        description = fields.description.trim(),
        mapsUrl = fields.mapsUrl.trim(),
        capacity = fields.capacity.trim().toInt(),
        startsAt = requireNotNull(fields.startsAt),
        endsAt = requireNotNull(fields.endsAt),
    ),
    changeReason = changeReason.trim().ifEmpty { null },
)
