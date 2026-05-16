package io.github.mobdev.ui.adapter

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import io.github.mobdev.R
import io.github.mobdev.model.ChatMessage
import io.github.mobdev.model.MessageContent
import io.github.mobdev.util.TimeFormatter

class MessageTextViewHolder(
    itemView: View
) : RecyclerView.ViewHolder(itemView) {

    private val authorView: TextView = itemView.findViewById(R.id.tvMessageAuthor)
    private val timeView: TextView = itemView.findViewById(R.id.tvMessageTime)
    private val messageView: TextView = itemView.findViewById(R.id.tvMessageText)

    fun bind(
        message: ChatMessage,
        displayAuthor: String
    ) {
        authorView.text = displayAuthor
        timeView.text = TimeFormatter.format(message.time)
        messageView.text = (message.content as MessageContent.Text).text
    }
}
