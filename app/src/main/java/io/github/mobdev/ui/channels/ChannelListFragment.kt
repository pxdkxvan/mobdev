package io.github.mobdev.ui.channels

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import io.github.mobdev.R
import io.github.mobdev.ui.adapter.ChannelAdapter
import io.github.mobdev.ui.main.MainViewModel
import io.github.mobdev.ui.main.state.ChannelListEmptyState
import io.github.mobdev.ui.main.state.ChannelListErrorState
import io.github.mobdev.ui.main.state.ChannelListLoadedState
import io.github.mobdev.ui.main.state.ChannelListLoadingState
import io.github.mobdev.ui.main.state.ChannelListUiState
import kotlinx.coroutines.launch

class ChannelListFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()
    private val adapter = ChannelAdapter(::openChannel)

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var channelsView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var stateMessageView: TextView
    private lateinit var retryButton: MaterialButton
    private lateinit var logoutButton: MaterialButton
    private lateinit var openChannelInput: TextInputEditText
    private lateinit var openChannelButton: MaterialButton
    private lateinit var stateLayout: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = inflater.inflate(R.layout.fragment_channel_list, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindViews(view)
        setupList()
        setupActions()
        observeUiState()
    }

    private fun bindViews(view: View) {
        swipeRefreshLayout = view.findViewById(R.id.swipeChannels)
        channelsView = view.findViewById(R.id.rvChannels)
        progressBar = view.findViewById(R.id.progressChannels)
        stateLayout = view.findViewById(R.id.layoutChannelsState)
        stateMessageView = view.findViewById(R.id.tvChannelsState)
        retryButton = view.findViewById(R.id.btnChannelsRetry)
        logoutButton = view.findViewById(R.id.btnLogout)
        openChannelInput = view.findViewById(R.id.inputOpenChannel)
        openChannelButton = view.findViewById(R.id.btnOpenChannel)
    }

    private fun setupList() {
        channelsView.layoutManager = LinearLayoutManager(requireContext())
        channelsView.adapter = adapter
    }

    private fun setupActions() {
        swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshChannels(forceRefresh = true)
        }

        retryButton.setOnClickListener {
            viewModel.refreshChannels(forceRefresh = true)
        }

        logoutButton.setOnClickListener {
            viewModel.logout()
        }

        openChannelInput.doAfterTextChanged { editable ->
            openChannelButton.isEnabled = !editable.isNullOrBlank()
        }

        openChannelButton.setOnClickListener {
            val channelName = openChannelInput.text?.toString().orEmpty().trim()
            if (channelName.isBlank()) {
                return@setOnClickListener
            }

            openChannelInput.setText(channelName)
            viewModel.selectChannel(channelName)
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.selectedChannel = state.selectedChannel
                    swipeRefreshLayout.isRefreshing = state.isChannelsRefreshing
                    logoutButton.isEnabled = !state.isLoggingOut
                    render(state.channelListState)
                }
            }
        }
    }

    private fun render(state: ChannelListUiState) {
        progressBar.isVisible = state is ChannelListLoadingState
        channelsView.isVisible = state is ChannelListLoadedState
        stateLayout.isVisible = state is ChannelListEmptyState || state is ChannelListErrorState

        when (state) {
            ChannelListEmptyState -> {
                adapter.submitList(emptyList())
                stateMessageView.setText(R.string.channels_empty)
                retryButton.isVisible = true
            }

            ChannelListErrorState -> {
                adapter.submitList(emptyList())
                stateMessageView.setText(R.string.channels_error)
                retryButton.isVisible = true
            }

            is ChannelListLoadedState -> {
                adapter.submitList(state.channels)
            }

            ChannelListLoadingState -> {
                retryButton.isVisible = false
            }
        }
    }

    private fun openChannel(channelName: String) {
        viewModel.selectChannel(channelName)
    }
}
