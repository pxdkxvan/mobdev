package io.github.mobdev.ui.messages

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
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import io.github.mobdev.R
import io.github.mobdev.ui.adapter.MessageAdapter
import io.github.mobdev.ui.main.MainViewModel
import io.github.mobdev.ui.main.state.AuthAuthorizedState
import io.github.mobdev.ui.main.state.MessageListUiState
import kotlinx.coroutines.launch

class MessageListFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()
    private val adapter = MessageAdapter(::openImage)

    private lateinit var titleView: TextView
    private lateinit var backButton: MaterialButton
    private lateinit var messagesView: RecyclerView
    private lateinit var composerInput: TextInputEditText
    private lateinit var sendButton: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyView: TextView
    private lateinit var errorView: TextView
    private lateinit var retryButton: MaterialButton
    private lateinit var pagingView: TextView
    private lateinit var sendErrorView: TextView

    private var lastScrollVersion = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = inflater.inflate(R.layout.fragment_message_list, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindViews(view)
        setupList()
        setupComposer()
        observeUiState()
    }

    private fun bindViews(view: View) {
        titleView = view.findViewById(R.id.tvMessageTitle)
        backButton = view.findViewById(R.id.btnBackToChannels)
        messagesView = view.findViewById(R.id.rvMessages)
        composerInput = view.findViewById(R.id.inputMessage)
        sendButton = view.findViewById(R.id.btnSend)
        progressBar = view.findViewById(R.id.progressMessages)
        emptyView = view.findViewById(R.id.tvMessagesEmpty)
        errorView = view.findViewById(R.id.tvMessagesError)
        retryButton = view.findViewById(R.id.btnMessagesRetry)
        pagingView = view.findViewById(R.id.tvPagingState)
        sendErrorView = view.findViewById(R.id.tvSendError)
    }

    private fun setupList() {
        val layoutManager = LinearLayoutManager(requireContext())
        messagesView.layoutManager = layoutManager
        messagesView.itemAnimator = null
        messagesView.adapter = adapter
        messagesView.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    if (dy >= 0) {
                        return
                    }

                    val firstVisiblePosition = layoutManager.findFirstVisibleItemPosition()
                    if (firstVisiblePosition <= 2) {
                        viewModel.loadOlderMessages()
                    }
                }
            }
        )
    }

    private fun setupComposer() {
        composerInput.doAfterTextChanged { editable ->
            viewModel.onMessageDraftChanged(editable?.toString().orEmpty())
        }

        sendButton.setOnClickListener {
            viewModel.sendMessage()
        }

        backButton.setOnClickListener {
            viewModel.closeSelectedChannel()
        }

        retryButton.setOnClickListener {
            viewModel.retryCurrentMessages()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val username = (state.authState as? AuthAuthorizedState)?.username.orEmpty()
                    adapter.currentUsername = username
                    backButton.isVisible = requireActivity().findViewById<View?>(R.id.channelContainer) == null
                    render(state.currentMessageState)
                }
            }
        }
    }

    private fun render(state: MessageListUiState) {
        titleView.text = state.channelName
        messagesView.contentDescription = getString(
            R.string.message_list_content_description,
            state.channelName
        )

        progressBar.isVisible = state.isInitialLoading && state.messages.isEmpty()
        errorView.isVisible = state.initialErrorResId != null && state.messages.isEmpty()
        retryButton.isVisible = state.initialErrorResId != null && state.messages.isEmpty()
        emptyView.isVisible =
            !state.isInitialLoading &&
                state.initialErrorResId == null &&
                state.messages.isEmpty()

        errorView.text = state.initialErrorResId?.let(::getString).orEmpty()
        emptyView.setText(R.string.messages_empty)
        pagingView.isVisible = state.isPaging || state.pagingErrorResId != null
        pagingView.text = when {
            state.isPaging -> getString(R.string.messages_loading_more)
            state.pagingErrorResId != null -> getString(state.pagingErrorResId)
            else -> ""
        }

        sendErrorView.isVisible = state.sendErrorResId != null
        sendErrorView.text = state.sendErrorResId?.let(::getString).orEmpty()

        if (composerInput.text?.toString() != state.draft) {
            composerInput.setText(state.draft)
            composerInput.setSelection(composerInput.text?.length ?: 0)
        }

        sendButton.isEnabled = state.draft.trim().isNotEmpty() && !state.isSending

        val shouldScrollToBottom = lastScrollVersion != state.scrollToBottomVersion
        lastScrollVersion = state.scrollToBottomVersion

        adapter.submitList(state.messages) {
            if (shouldScrollToBottom && state.messages.isNotEmpty()) {
                messagesView.scrollToPosition(state.messages.lastIndex)
            }
        }
    }

    private fun openImage(link: String) {
        viewModel.openImage(link)
    }
}
