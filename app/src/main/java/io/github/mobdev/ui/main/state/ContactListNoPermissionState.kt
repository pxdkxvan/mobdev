package io.github.mobdev.ui.main.state

data class ContactListNoPermissionState(
    val shouldShowRationale: Boolean,
    val wasPermissionRequested: Boolean
) : ContactListUiState
