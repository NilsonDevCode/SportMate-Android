package com.sportmate.android.ui.navigation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.sportmate.android.R
import com.sportmate.android.ui.navigation.Destination

internal enum class SportMateTab(
    val destination: Destination,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    HOME(Destination.Home, R.string.nav_home, R.drawable.ic_nav_home),
    EXPLORE(Destination.Explore, R.string.nav_explore, R.drawable.ic_nav_explore),
    CREATE(Destination.CreateEvent, R.string.nav_create, R.drawable.ic_nav_create),
    ACTIVITY(Destination.Activity, R.string.nav_activity, R.drawable.ic_nav_activity),
    PROFILE(Destination.Profile, R.string.nav_profile, R.drawable.ic_nav_profile),
}
