package com.sportmate.android.ui.profile.state

import com.sportmate.android.domain.model.LocationBo

sealed interface ProfileAction {
    data class OpenEditor(val editor: ProfileEditor) : ProfileAction
    data object CloseEditor : ProfileAction
    data object Refresh : ProfileAction
    data class ThemeChanged(val enabled: Boolean) : ProfileAction
    data class FirstNameChanged(val value: String) : ProfileAction
    data class LastNameChanged(val value: String) : ProfileAction
    data class LocationQueryChanged(val value: String) : ProfileAction
    data class SearchLocations(val loadMore: Boolean = false) : ProfileAction
    data class SelectLocation(val location: LocationBo) : ProfileAction
    data class PostalCodeChanged(val value: String) : ProfileAction
    class CurrentPasswordChanged(val value: String) : ProfileAction
    class NewPasswordChanged(val value: String) : ProfileAction
    class ConfirmationChanged(val value: String) : ProfileAction
    data object ToggleCurrentVisibility : ProfileAction
    data object ToggleNewVisibility : ProfileAction
    data object ToggleConfirmationVisibility : ProfileAction
    data class ConfirmDeletion(val checked: Boolean) : ProfileAction
    data object Submit : ProfileAction
}
