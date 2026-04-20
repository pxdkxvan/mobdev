package io.github.mobdev.ui.main.state

import io.github.mobdev.data.Contact

data class ContactListLoadedState(
    val contacts: List<Contact>
) : ContactListUiState
