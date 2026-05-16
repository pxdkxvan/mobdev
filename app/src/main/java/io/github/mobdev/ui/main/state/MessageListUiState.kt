package io.github.mobdev.ui.main.state

import io.github.mobdev.model.ChatMessage

data class MessageListUiState(
    val channelName: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val draft: String = "",
    val isInitialLoading: Boolean = false,
    val isPaging: Boolean = false,
    val isSending: Boolean = false,
    val canLoadMore: Boolean = true,
    val initialErrorResId: Int? = null,
    val pagingErrorResId: Int? = null,
    val sendErrorMessage: String? = null,
    val scrollToBottomVersion: Int = 0
)
