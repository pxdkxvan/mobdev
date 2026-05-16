package io.github.mobdev.ui.main.state

data class AppUiState(
    val authState: AuthUiState = AuthLoadingState,
    val channelListState: ChannelListUiState = ChannelListLoadingState,
    val isChannelsRefreshing: Boolean = false,
    val isLoggingOut: Boolean = false,
    val selectedChannel: String? = null,
    val selectedImagePath: String? = null,
    val currentMessageState: MessageListUiState = MessageListUiState()
)
