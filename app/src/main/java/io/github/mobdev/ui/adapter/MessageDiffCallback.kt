package io.github.mobdev.ui.adapter

import androidx.recyclerview.widget.DiffUtil
import io.github.mobdev.model.ChatMessage

class MessageDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {

    override fun areItemsTheSame(
        oldItem: ChatMessage,
        newItem: ChatMessage
    ) = oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: ChatMessage,
        newItem: ChatMessage
    ) = oldItem == newItem
}
