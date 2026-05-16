package io.github.mobdev.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import io.github.mobdev.R
import io.github.mobdev.model.ChatMessage
import io.github.mobdev.model.MessageContent

class MessageAdapter(
    private val onImageClick: (String) -> Unit
) : ListAdapter<ChatMessage, RecyclerView.ViewHolder>(MessageDiffCallback()) {

    var currentUsername: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            VIEW_TYPE_TEXT_OUTGOING -> MessageTextViewHolder(
                inflater.inflate(R.layout.item_message_text_outgoing, parent, false)
            )

            VIEW_TYPE_IMAGE_INCOMING -> MessageImageViewHolder(
                inflater.inflate(R.layout.item_message_image_incoming, parent, false),
                onImageClick
            )

            VIEW_TYPE_IMAGE_OUTGOING -> MessageImageViewHolder(
                inflater.inflate(R.layout.item_message_image_outgoing, parent, false),
                onImageClick
            )

            else -> MessageTextViewHolder(
                inflater.inflate(R.layout.item_message_text_incoming, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        val displayAuthor = if (message.from == currentUsername) {
            holder.itemView.context.getString(R.string.message_author_you)
        } else {
            message.from
        }

        when (holder) {
            is MessageTextViewHolder -> holder.bind(message, displayAuthor)
            is MessageImageViewHolder -> holder.bind(message, displayAuthor)
        }
    }

    override fun getItemViewType(position: Int): Int {
        val message = getItem(position)
        val isOutgoing = message.from == currentUsername

        return when (message.content) {
            is MessageContent.Image -> {
                if (isOutgoing) VIEW_TYPE_IMAGE_OUTGOING else VIEW_TYPE_IMAGE_INCOMING
            }

            is MessageContent.Text -> {
                if (isOutgoing) VIEW_TYPE_TEXT_OUTGOING else VIEW_TYPE_TEXT_INCOMING
            }
        }
    }

    companion object {
        private const val VIEW_TYPE_TEXT_INCOMING = 0
        private const val VIEW_TYPE_TEXT_OUTGOING = 1
        private const val VIEW_TYPE_IMAGE_INCOMING = 2
        private const val VIEW_TYPE_IMAGE_OUTGOING = 3
    }
}
