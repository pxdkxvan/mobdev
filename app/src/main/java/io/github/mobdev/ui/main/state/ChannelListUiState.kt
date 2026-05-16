package io.github.mobdev.ui.main.state

sealed interface ChannelListUiState

data object ChannelListLoadingState : ChannelListUiState

data class ChannelListLoadedState(
    val channels: List<String>
) : ChannelListUiState

data object ChannelListEmptyState : ChannelListUiState

data object ChannelListErrorState : ChannelListUiState
