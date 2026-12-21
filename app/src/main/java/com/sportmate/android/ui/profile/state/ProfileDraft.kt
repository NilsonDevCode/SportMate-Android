package com.sportmate.android.ui.profile.state

import com.sportmate.android.ui.profile.form.ProfileCredentials
import com.sportmate.android.ui.profile.form.ProfileForm

data class ProfileDraft(
    val editor: ProfileEditor = ProfileEditor.NONE,
    val form: ProfileForm = ProfileForm(),
    val credentials: ProfileCredentials = ProfileCredentials(),
)
