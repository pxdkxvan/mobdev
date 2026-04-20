package io.github.mobdev.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.mobdev.data.ContactRepository
import io.github.mobdev.ui.main.state.ContactListEmptyState
import io.github.mobdev.ui.main.state.ContactListErrorState
import io.github.mobdev.ui.main.state.ContactListLoadedState
import io.github.mobdev.ui.main.state.ContactListLoadingState
import io.github.mobdev.ui.main.state.ContactListNoPermissionState
import io.github.mobdev.ui.main.state.ContactListUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ContactListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ContactRepository(application.applicationContext)

    private val _uiState = MutableStateFlow<ContactListUiState>(
        ContactListNoPermissionState(
            shouldShowRationale = false,
            wasPermissionRequested = false
        )
    )
    val uiState: StateFlow<ContactListUiState> = _uiState.asStateFlow()

    private var hasLoadedContacts = false
    private var hasRequestedPermission = false
    private var loadJob: Job? = null

    fun markPermissionRequested() {
        hasRequestedPermission = true
    }

    fun shouldRequestPermissionAutomatically() = !hasRequestedPermission

    fun onPermissionDenied(shouldShowRationale: Boolean) {
        hasLoadedContacts = false
        _uiState.value = ContactListNoPermissionState(
            shouldShowRationale = shouldShowRationale,
            wasPermissionRequested = hasRequestedPermission
        )
    }

    fun onPermissionGranted(forceRefresh: Boolean = false) {
        if (loadJob?.isActive == true) {
            return
        }

        if (hasLoadedContacts && !forceRefresh) {
            return
        }

        loadJob = viewModelScope.launch {
            _uiState.value = ContactListLoadingState

            val nextState = try {
                val contacts = withContext(Dispatchers.IO) {
                    repository.getContacts()
                }
                hasLoadedContacts = true
                if (contacts.isEmpty()) {
                    ContactListEmptyState
                } else {
                    ContactListLoadedState(contacts)
                }
            } catch (_: SecurityException) {
                hasLoadedContacts = false
                ContactListNoPermissionState(
                    shouldShowRationale = false,
                    wasPermissionRequested = hasRequestedPermission
                )
            } catch (_: Exception) {
                hasLoadedContacts = false
                ContactListErrorState
            }

            _uiState.value = nextState
        }
    }
}
