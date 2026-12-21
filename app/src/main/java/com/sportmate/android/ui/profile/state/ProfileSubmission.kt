package com.sportmate.android.ui.profile.state

enum class ProfileOperation { IDLE, REFRESH, UPDATE, CHANGE_PASSWORD, DELETE, THEME }

data class ProfileSubmission(
    val operation: ProfileOperation = ProfileOperation.IDLE,
    val errorRes: Int? = null,
    val messageRes: Int? = null,
    val needsReload: Boolean = false,
) {
    val isWorking: Boolean get() = operation != ProfileOperation.IDLE
}
