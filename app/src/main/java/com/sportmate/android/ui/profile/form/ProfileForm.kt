package com.sportmate.android.ui.profile.form

import com.sportmate.android.domain.model.LocationBo

private const val EMPTY_TEXT = ""

data class ProfileForm(
    val firstName: String = EMPTY_TEXT,
    val lastName: String = EMPTY_TEXT,
    val locationQuery: String = EMPTY_TEXT,
    val location: LocationBo? = null,
    val postalCode: String = EMPTY_TEXT,
)
