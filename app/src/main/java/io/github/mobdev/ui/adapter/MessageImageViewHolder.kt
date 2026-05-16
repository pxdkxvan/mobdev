package io.github.mobdev.ui.adapter

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import io.github.mobdev.R
import io.github.mobdev.model.ChatMessage
import io.github.mobdev.model.MessageContent
import io.github.mobdev.util.ImageUrlFactory
import io.github.mobdev.util.TimeFormatter

class MessageImageViewHolder(
    itemView: View,
    private val onImageClick: (String) -> Unit
) : RecyclerView.ViewHolder(itemView) {

    private val authorView: TextView = itemView.findViewById(R.id.tvMessageAuthor)
    private val timeView: TextView = itemView.findViewById(R.id.tvMessageTime)
    private val imageView: ImageView = itemView.findViewById(R.id.ivMessageImage)

    fun bind(
        message: ChatMessage,
        displayAuthor: String
    ) {
        val imageLink = (message.content as MessageContent.Image).link

        authorView.text = displayAuthor
        timeView.text = TimeFormatter.format(message.time)
        imageView.load(ImageUrlFactory.thumbUrl(imageLink)) {
            crossfade(true)
        }
        imageView.setOnClickListener {
            onImageClick(imageLink)
        }
    }
}
