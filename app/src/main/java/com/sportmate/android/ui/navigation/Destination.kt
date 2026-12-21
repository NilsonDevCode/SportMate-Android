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

    @Serializable
    data object Home : Destination

    @Serializable
    data object Explore : Destination

    @Serializable
    data object CreateEvent : Destination

    @Serializable
    data object Activity : Destination

    @Serializable
    data object Profile : Destination

    @Serializable
    data object Notifications : Destination
    @Serializable
    data class EventDetail(val eventId: String) : Destination

    @Serializable
    data class ManageEvent(val eventId: String) : Destination
}
