package io.github.mobdev.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.github.mobdev.R
import io.github.mobdev.data.Contact
import io.github.mobdev.ui.adapter.ContactAdapter
import io.github.mobdev.ui.details.ContactDetailsActivity
import io.github.mobdev.ui.main.state.ContactListEmptyState
import io.github.mobdev.ui.main.state.ContactListErrorState
import io.github.mobdev.ui.main.state.ContactListLoadedState
import io.github.mobdev.ui.main.state.ContactListLoadingState
import io.github.mobdev.ui.main.state.ContactListNoPermissionState
import io.github.mobdev.ui.main.state.ContactListUiState

import io.github.mobdev.R.layout.activity_main

import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var contactsView: RecyclerView
    private lateinit var stateLayout: LinearLayout
    private lateinit var stateMessageView: TextView
    private lateinit var stateActionButton: Button
    private lateinit var loadingView: ProgressBar

    private val viewModel: ContactListViewModel by viewModels()
    private val adapter = ContactAdapter(::openContactDetails)

    private val contactsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                viewModel.onPermissionGranted(forceRefresh = true)
            } else {
                viewModel.onPermissionDenied(
                    shouldShowRationale = shouldShowRequestPermissionRationale(
                        Manifest.permission.READ_CONTACTS
                    )
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(activity_main)
        title = getString(R.string.contacts_title)

        bindViews()
        setupList()
        observeUiState()
        syncPermissionState()

        if (!hasContactsPermission() && viewModel.shouldRequestPermissionAutomatically()) {
            requestContactsPermission()
        }
    }

    override fun onStart() {
        super.onStart()
        syncPermissionState()
    }

    private fun bindViews() {
        contactsView = findViewById(R.id.rvContacts)
        stateLayout = findViewById(R.id.layoutState)
        stateMessageView = findViewById(R.id.tvStateMessage)
        stateActionButton = findViewById(R.id.btnStateAction)
        loadingView = findViewById(R.id.progressContacts)
    }

    private fun setupList() {
        contactsView.layoutManager = LinearLayoutManager(this)
        contactsView.adapter = adapter
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun syncPermissionState() {
        if (hasContactsPermission()) {
            viewModel.onPermissionGranted()
        } else {
            viewModel.onPermissionDenied(
                shouldShowRationale = shouldShowRequestPermissionRationale(
                    Manifest.permission.READ_CONTACTS
                )
            )
        }
    }

    private fun render(state: ContactListUiState) {
        val showsList = state is ContactListLoadedState
        val showsState =
            state is ContactListNoPermissionState ||
                state is ContactListEmptyState ||
                state is ContactListErrorState

        loadingView.isVisible = state is ContactListLoadingState
        contactsView.isVisible = showsList
        stateLayout.isVisible = showsState

        when (state) {
            ContactListLoadingState -> Unit

            ContactListEmptyState -> {
                adapter.submitList(emptyList())
                stateMessageView.setText(R.string.no_contacts)
                stateActionButton.isVisible = false
            }

            ContactListErrorState -> {
                adapter.submitList(emptyList())
                stateMessageView.setText(R.string.contacts_load_error)
                stateActionButton.isVisible = true
                stateActionButton.setText(R.string.retry)
                stateActionButton.setOnClickListener {
                    refreshContacts()
                }
            }

            is ContactListLoadedState -> {
                adapter.submitList(state.contacts)
            }

            is ContactListNoPermissionState -> {
                adapter.submitList(emptyList())

                val needsSettings =
                    state.wasPermissionRequested && !state.shouldShowRationale

                stateMessageView.setText(
                    when {
                        needsSettings -> R.string.permission_denied_permanently
                        state.shouldShowRationale -> R.string.permission_rationale
                        else -> R.string.permission_missing
                    }
                )

                stateActionButton.isVisible = true
                stateActionButton.setText(
                    if (needsSettings) {
                        R.string.open_settings
                    } else {
                        R.string.grant_permission
                    }
                )
                stateActionButton.setOnClickListener {
                    if (needsSettings) {
                        openAppSettings()
                    } else {
                        requestContactsPermission()
                    }
                }
            }
        }
    }

    private fun requestContactsPermission() {
        viewModel.markPermissionRequested()
        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    private fun refreshContacts() {
        syncPermissionState()

        if (hasContactsPermission()) {
            viewModel.onPermissionGranted(forceRefresh = true)
        } else {
            requestContactsPermission()
        }
    }

    private fun openContactDetails(contact: Contact) {
        startActivity(ContactDetailsActivity.createIntent(this, contact))
    }

    private fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )

        startActivity(intent)
    }

    private fun hasContactsPermission() =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
}
