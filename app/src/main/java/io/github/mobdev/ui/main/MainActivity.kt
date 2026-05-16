package io.github.mobdev.ui.main

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import io.github.mobdev.R
import io.github.mobdev.ui.auth.LoginFragment
import io.github.mobdev.ui.channels.ChannelListFragment
import io.github.mobdev.ui.image.ImageViewerFragment
import io.github.mobdev.ui.main.state.AuthAuthorizedState
import io.github.mobdev.ui.main.state.AppUiState
import io.github.mobdev.ui.messages.MessageListFragment
import io.github.mobdev.ui.placeholder.ChatPlaceholderFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    private lateinit var authContainer: FrameLayout
    private var singlePaneContainer: FrameLayout? = null
    private var overlayContainer: FrameLayout? = null
    private var twoPaneLayout: LinearLayout? = null
    private var channelContainer: FrameLayout? = null
    private var detailContainer: FrameLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        observeUiState()
        setupBackHandler()
    }

    private fun bindViews() {
        authContainer = findViewById(R.id.authContainer)
        singlePaneContainer = findViewById(R.id.singlePaneContainer)
        overlayContainer = findViewById(R.id.overlayContainer)
        twoPaneLayout = findViewById(R.id.twoPaneLayout)
        channelContainer = findViewById(R.id.channelContainer)
        detailContainer = findViewById(R.id.detailContainer)
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!viewModel.handleBack()) {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            }
        )
    }

    private fun render(state: AppUiState) {
        val isAuthorized = state.authState is AuthAuthorizedState
        val isTwoPane = isTwoPane()

        authContainer.isVisible = !isAuthorized
        singlePaneContainer?.isVisible = isAuthorized && !isTwoPane
        twoPaneLayout?.isVisible = isAuthorized && isTwoPane
        overlayContainer?.isVisible = state.selectedImagePath != null

        if (!isAuthorized) {
            ensureFragment(
                containerId = R.id.authContainer,
                tag = LOGIN_TAG
            ) { LoginFragment() }
        } else if (supportFragmentManager.findFragmentById(R.id.authContainer) != null) {
            removeFragmentById(R.id.authContainer)
        }

        if (isAuthorized) {
            if (isTwoPane) {
                ensureFragment(
                    containerId = R.id.channelContainer,
                    tag = CHANNELS_TAG
                ) { ChannelListFragment() }

                val detailTag = when {
                    state.selectedChannel == null -> PLACEHOLDER_TAG
                    else -> MESSAGES_TAG
                }

                ensureFragment(
                    containerId = R.id.detailContainer,
                    tag = detailTag
                ) {
                    when (detailTag) {
                        PLACEHOLDER_TAG -> ChatPlaceholderFragment()
                        else -> MessageListFragment()
                    }
                }
            } else {
                val singlePaneTag = if (state.selectedChannel == null) {
                    CHANNELS_TAG
                } else {
                    MESSAGES_TAG
                }

                ensureFragment(
                    containerId = R.id.singlePaneContainer,
                    tag = singlePaneTag
                ) {
                    when (singlePaneTag) {
                        CHANNELS_TAG -> ChannelListFragment()
                        else -> MessageListFragment()
                    }
                }
            }
        }

        if (state.selectedImagePath != null) {
            ensureFragment(
                containerId = R.id.overlayContainer,
                tag = IMAGE_TAG
            ) { ImageViewerFragment() }
        } else {
            removeFragmentById(R.id.overlayContainer)
        }
    }

    private fun ensureFragment(
        containerId: Int,
        tag: String,
        createFragment: () -> Fragment
    ) {
        val currentFragment = supportFragmentManager.findFragmentById(containerId)
        if (currentFragment?.tag == tag) {
            return
        }

        supportFragmentManager.commit {
            replace(containerId, createFragment(), tag)
        }
    }

    private fun removeFragmentById(containerId: Int) {
        val fragment = supportFragmentManager.findFragmentById(containerId) ?: return
        supportFragmentManager.commit {
            remove(fragment)
        }
    }

    private fun isTwoPane() = resources.getBoolean(R.bool.is_two_pane)

    companion object {
        private const val LOGIN_TAG = "login"
        private const val CHANNELS_TAG = "channels"
        private const val MESSAGES_TAG = "messages"
        private const val IMAGE_TAG = "image"
        private const val PLACEHOLDER_TAG = "placeholder"
    }
}
