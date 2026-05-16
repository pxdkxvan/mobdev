package io.github.mobdev.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.mobdev.R
import io.github.mobdev.constants.ApiConstants
import io.github.mobdev.data.auth.AuthRepository
import io.github.mobdev.data.chat.ChatRepository
import io.github.mobdev.data.common.InvalidCredentialsException
import io.github.mobdev.data.common.RemoteServiceException
import io.github.mobdev.data.common.UnauthorizedException
import io.github.mobdev.data.session.SessionRepository
import io.github.mobdev.model.ChatMessage
import io.github.mobdev.network.NetworkModule
import io.github.mobdev.ui.main.state.AppUiState
import io.github.mobdev.ui.main.state.AuthAuthorizedState
import io.github.mobdev.ui.main.state.AuthLoadingState
import io.github.mobdev.ui.main.state.AuthLoggedOutState
import io.github.mobdev.ui.main.state.ChannelListEmptyState
import io.github.mobdev.ui.main.state.ChannelListErrorState
import io.github.mobdev.ui.main.state.ChannelListLoadedState
import io.github.mobdev.ui.main.state.ChannelListLoadingState
import io.github.mobdev.ui.main.state.ChannelListUiState
import io.github.mobdev.ui.main.state.MessageListUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionRepository = SessionRepository(application.applicationContext)
    private val chatApi = NetworkModule.createApi(sessionRepository)
    private val authRepository = AuthRepository(chatApi)
    private val chatRepository = ChatRepository(chatApi)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val messageCache = mutableMapOf<String, MessageListUiState>()
    private var channelsJob: Job? = null
    private var loginJob: Job? = null

    init {
        restoreSession()
    }

    fun onUsernameChanged(username: String) {
        updateLoggedOutState { state ->
            state.copy(
                username = username,
                usernameErrorResId = null,
                generalErrorResId = null
            )
        }
    }

    fun onPasswordChanged(password: String) {
        updateLoggedOutState { state ->
            state.copy(
                password = password,
                passwordErrorResId = null,
                generalErrorResId = null
            )
        }
    }

    fun submitLogin() {
        val authState = _uiState.value.authState as? AuthLoggedOutState ?: return
        val username = authState.username.trim()
        val password = authState.password.trim()

        val usernameError = username.isBlank()
        val passwordError = password.isBlank()

        if (usernameError || passwordError) {
            updateLoggedOutState { state ->
                state.copy(
                    username = username,
                    password = password,
                    usernameErrorResId = if (usernameError) R.string.field_required else null,
                    passwordErrorResId = if (passwordError) R.string.field_required else null,
                    generalErrorResId = null
                )
            }
            return
        }

        performLogin(
            username = username,
            password = password
        )
    }

    fun refreshChannels(forceRefresh: Boolean = true) {
        _uiState.value.authState as? AuthAuthorizedState ?: return
        val currentState = _uiState.value.channelListState

        if (!forceRefresh && currentState !is ChannelListLoadingState) {
            return
        }

        if (channelsJob?.isActive == true) {
            return
        }

        val hasContent =
            currentState is ChannelListLoadedState || currentState is ChannelListEmptyState

        _uiState.update { state ->
            state.copy(
                channelListState = if (hasContent) state.channelListState else ChannelListLoadingState,
                isChannelsRefreshing = hasContent
            )
        }

        channelsJob = viewModelScope.launch {
            try {
                val channels = chatRepository.getChannels()

                val nextSelectedChannel =
                    _uiState.value.selectedChannel?.takeIf { selected ->
                        channels.contains(selected)
                    }

                val nextMessageState =
                    nextSelectedChannel?.let { channel ->
                        messageCache[channel] ?: MessageListUiState(channelName = channel)
                    } ?: MessageListUiState()

                _uiState.update { state ->
                    state.copy(
                        channelListState = when {
                            channels.isEmpty() -> ChannelListEmptyState
                            else -> ChannelListLoadedState(channels)
                        },
                        isChannelsRefreshing = false,
                        selectedChannel = nextSelectedChannel,
                        currentMessageState = nextMessageState
                    )
                }

                if (nextSelectedChannel != null && nextMessageState.messages.isEmpty() && !nextMessageState.isInitialLoading) {
                    loadMessages(nextSelectedChannel, forceRefresh = false)
                }
            } catch (exception: UnauthorizedException) {
                onUnauthorized()
            } catch (_: IOException) {
                _uiState.update { state ->
                    state.copy(
                        channelListState = if (hasContent) state.channelListState else ChannelListErrorState,
                        isChannelsRefreshing = false
                    )
                }
            } catch (_: RemoteServiceException) {
                _uiState.update { state ->
                    state.copy(
                        channelListState = if (hasContent) state.channelListState else ChannelListErrorState,
                        isChannelsRefreshing = false
                    )
                }
            }
        }
    }

    fun selectChannel(channelName: String) {
        val normalizedChannelName = normalizeChannelName(channelName)
        val messageState = messageCache[normalizedChannelName] ?: MessageListUiState(
            channelName = normalizedChannelName,
            isInitialLoading = true
        )

        _uiState.update { state ->
            state.copy(
                selectedChannel = normalizedChannelName,
                selectedImagePath = null,
                currentMessageState = messageState.copy(channelName = normalizedChannelName)
            )
        }

        if (messageState.messages.isEmpty() && !messageState.isInitialLoading) {
            loadMessages(normalizedChannelName, forceRefresh = false)
        } else if (messageState.messages.isEmpty() && messageState.isInitialLoading) {
            loadMessages(normalizedChannelName, forceRefresh = false)
        }
    }

    fun closeSelectedChannel() {
        _uiState.update { state ->
            state.copy(
                selectedChannel = null,
                selectedImagePath = null,
                currentMessageState = MessageListUiState()
            )
        }
    }

    fun retryCurrentMessages() {
        val channelName = _uiState.value.selectedChannel ?: return
        loadMessages(channelName, forceRefresh = true)
    }

    fun onMessageDraftChanged(text: String) {
        val channelName = _uiState.value.selectedChannel ?: return
        updateMessageState(channelName) { state ->
            state.copy(
                draft = text,
                sendErrorMessage = null
            )
        }
    }

    fun loadOlderMessages() {
        val channelName = _uiState.value.selectedChannel ?: return
        val currentState = currentMessageState(channelName)

        if (currentState.isInitialLoading || currentState.isPaging || !currentState.canLoadMore) {
            return
        }

        val oldestMessageId = currentState.messages.firstOrNull()?.numericId?.toString() ?: return

        updateMessageState(channelName) { state ->
            state.copy(
                isPaging = true,
                pagingErrorResId = null
            )
        }

        viewModelScope.launch {
            try {
                val messages = chatRepository.getMessages(
                    channelName = channelName,
                    limit = ApiConstants.PAGE_SIZE,
                    lastKnownId = oldestMessageId,
                    reverse = true
                )

                updateMessageState(channelName) { state ->
                    val mergedMessages = (messages + state.messages).distinctBy(ChatMessage::id)
                    state.copy(
                        messages = mergedMessages,
                        isPaging = false,
                        canLoadMore = messages.isNotEmpty(),
                        pagingErrorResId = null
                    )
                }
            } catch (exception: UnauthorizedException) {
                onUnauthorized()
            } catch (_: IOException) {
                updateMessageState(channelName) { state ->
                    state.copy(
                        isPaging = false,
                        pagingErrorResId = R.string.messages_load_more_error
                    )
                }
            } catch (_: RemoteServiceException) {
                updateMessageState(channelName) { state ->
                    state.copy(
                        isPaging = false,
                        pagingErrorResId = R.string.messages_load_more_error
                    )
                }
            }
        }
    }

    fun sendMessage() {
        val authState = _uiState.value.authState as? AuthAuthorizedState ?: return
        val channelName = _uiState.value.selectedChannel ?: return
        val messageState = currentMessageState(channelName)
        val text = messageState.draft.trim()

        if (text.isBlank() || messageState.isSending) {
            return
        }

        updateMessageState(channelName) { state ->
            state.copy(
                isSending = true,
                sendErrorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val sentMessage = chatRepository.sendTextMessage(
                    username = authState.username,
                    channelName = channelName,
                    text = text
                )

                updateMessageState(channelName) { state ->
                    val updatedMessages = (state.messages + sentMessage).distinctBy(ChatMessage::id)
                    state.copy(
                        messages = updatedMessages,
                        draft = "",
                        isSending = false,
                        sendErrorMessage = null,
                        scrollToBottomVersion = state.scrollToBottomVersion + 1
                    )
                }
            } catch (exception: UnauthorizedException) {
                onUnauthorized()
            } catch (_: IOException) {
                updateMessageState(channelName) { state ->
                    state.copy(
                        isSending = false,
                        sendErrorMessage = getApplication<Application>().getString(
                            R.string.messages_send_error
                        )
                    )
                }
            } catch (exception: RemoteServiceException) {
                updateMessageState(channelName) { state ->
                    state.copy(
                        isSending = false,
                        sendErrorMessage = messageForRemoteError(
                            code = exception.code,
                            serverMessage = exception.serverMessage,
                            fallbackResId = R.string.messages_send_error
                        )
                    )
                }
            }
        }
    }

    fun openImage(link: String) {
        _uiState.update { state ->
            state.copy(selectedImagePath = link)
        }
    }

    fun closeImage() {
        _uiState.update { state ->
            state.copy(selectedImagePath = null)
        }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut) {
            return
        }

        _uiState.update { state ->
            state.copy(isLoggingOut = true)
        }

        viewModelScope.launch {
            authRepository.logout()
            clearLocalSession()
        }
    }

    fun handleBack(): Boolean {
        val state = _uiState.value

        if (state.selectedImagePath != null) {
            closeImage()
            return true
        }

        if (state.selectedChannel != null) {
            closeSelectedChannel()
            return true
        }

        return false
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val session = sessionRepository.loadStoredSession()

            if (session == null) {
                _uiState.value = AppUiState(
                    authState = AuthLoggedOutState(),
                    channelListState = ChannelListLoadingState
                )
                return@launch
            }

            _uiState.value = AppUiState(
                authState = AuthLoggedOutState(
                    username = session.username,
                    password = session.password,
                    isLoading = true
                ),
                channelListState = ChannelListLoadingState
            )

            performLogin(
                username = session.username,
                password = session.password
            )
        }
    }

    private fun performLogin(
        username: String,
        password: String
    ) {
        if (loginJob?.isActive == true) {
            return
        }

        updateLoggedOutState { state ->
            state.copy(
                username = username,
                password = password,
                isLoading = true,
                usernameErrorResId = null,
                passwordErrorResId = null,
                generalErrorResId = null
            )
        }

        loginJob = viewModelScope.launch {
            try {
                val token = authRepository.login(
                    username = username,
                    password = password
                )

                sessionRepository.saveSession(
                    username = username,
                    password = password,
                    token = token
                )

                messageCache.clear()
                _uiState.value = AppUiState(
                    authState = AuthAuthorizedState(username),
                    channelListState = ChannelListLoadingState
                )

                refreshChannels(forceRefresh = false)
            } catch (_: InvalidCredentialsException) {
                _uiState.update { state ->
                    state.copy(
                        authState = AuthLoggedOutState(
                            username = username,
                            password = password,
                            generalErrorResId = R.string.login_invalid_credentials
                        )
                    )
                }
            } catch (_: IOException) {
                _uiState.update { state ->
                    state.copy(
                        authState = AuthLoggedOutState(
                            username = username,
                            password = password,
                            generalErrorResId = R.string.login_network_error
                        )
                    )
                }
            } catch (_: RemoteServiceException) {
                _uiState.update { state ->
                    state.copy(
                        authState = AuthLoggedOutState(
                            username = username,
                            password = password,
                            generalErrorResId = R.string.login_unknown_error
                        )
                    )
                }
            }
        }
    }

    private fun loadMessages(
        channelName: String,
        forceRefresh: Boolean
    ) {
        val currentState = currentMessageState(channelName)

        if (!forceRefresh && (currentState.isInitialLoading || currentState.messages.isNotEmpty())) {
            return
        }

        updateMessageState(channelName) { state ->
            state.copy(
                channelName = channelName,
                isInitialLoading = true,
                initialErrorResId = null,
                pagingErrorResId = null,
                sendErrorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val messages = chatRepository.getMessages(channelName = channelName)

                updateMessageState(channelName) { state ->
                    state.copy(
                        messages = messages,
                        isInitialLoading = false,
                        canLoadMore = messages.isNotEmpty(),
                        initialErrorResId = null,
                        scrollToBottomVersion = state.scrollToBottomVersion + 1
                    )
                }
            } catch (exception: UnauthorizedException) {
                onUnauthorized()
            } catch (_: IOException) {
                updateMessageState(channelName) { state ->
                    state.copy(
                        isInitialLoading = false,
                        initialErrorResId = R.string.messages_error
                    )
                }
            } catch (_: RemoteServiceException) {
                updateMessageState(channelName) { state ->
                    state.copy(
                        isInitialLoading = false,
                        initialErrorResId = R.string.messages_error
                    )
                }
            }
        }
    }

    private fun currentMessageState(channelName: String) =
        messageCache[channelName] ?: MessageListUiState(channelName = channelName)

    private fun updateLoggedOutState(transform: (AuthLoggedOutState) -> AuthLoggedOutState) {
        _uiState.update { state ->
            val authState = state.authState as? AuthLoggedOutState ?: AuthLoggedOutState()
            state.copy(authState = transform(authState))
        }
    }

    private fun updateMessageState(
        channelName: String,
        transform: (MessageListUiState) -> MessageListUiState
    ) {
        val updatedState = transform(currentMessageState(channelName))
        messageCache[channelName] = updatedState

        _uiState.update { state ->
            state.copy(
                currentMessageState = if (state.selectedChannel == channelName) {
                    updatedState
                } else {
                    state.currentMessageState
                }
            )
        }
    }

    private fun onUnauthorized() {
        viewModelScope.launch {
            sessionRepository.clearToken()
            clearLocalSession(R.string.session_expired)
        }
    }

    private suspend fun clearLocalSession(errorResId: Int? = null) {
        sessionRepository.clearSession()
        messageCache.clear()

        val previousState = _uiState.value
        val username = when (val authState = previousState.authState) {
            is AuthAuthorizedState -> authState.username
            is AuthLoggedOutState -> authState.username
            AuthLoadingState -> ""
        }

        _uiState.value = AppUiState(
            authState = AuthLoggedOutState(
                username = username,
                generalErrorResId = errorResId
            ),
            channelListState = ChannelListLoadingState
        )
    }

    private fun normalizeChannelName(channelName: String): String {
        val normalized = channelName.trim()
        if (normalized.isBlank()) {
            return normalized
        }

        return if (normalized.endsWith("@channel")) {
            normalized
        } else {
            "$normalized@channel"
        }
    }

    private fun messageForRemoteError(
        code: Int?,
        serverMessage: String?,
        fallbackResId: Int
    ): String {
        val cleanServerMessage = serverMessage?.takeUnless(String::isBlank)

        return when {
            cleanServerMessage != null && code != null -> "HTTP $code: $cleanServerMessage"
            cleanServerMessage != null -> cleanServerMessage
            code != null -> "HTTP $code"
            else -> getApplication<Application>().getString(fallbackResId)
        }
    }
}
