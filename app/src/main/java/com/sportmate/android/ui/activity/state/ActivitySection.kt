package com.sportmate.android.ui.activity.state

import androidx.annotation.StringRes
import com.sportmate.android.R

enum class ActivitySection(@StringRes val titleRes: Int) {
    CREATED(R.string.activity_created),
    REGISTERED(R.string.activity_registered),
    HISTORY(R.string.activity_history),
}
