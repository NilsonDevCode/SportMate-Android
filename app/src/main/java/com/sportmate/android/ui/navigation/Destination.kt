package com.sportmate.android.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Destination : NavKey {

    @Serializable
    data object Welcome : Destination

    @Serializable
    data object Register : Destination

    @Serializable
    data object Login : Destination
}
