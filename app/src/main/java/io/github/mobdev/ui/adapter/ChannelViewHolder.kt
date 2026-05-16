package io.github.mobdev.ui.adapter

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import io.github.mobdev.R

class ChannelViewHolder(
    itemView: View,
    private val onChannelClick: (String) -> Unit
) : RecyclerView.ViewHolder(itemView) {

    private val channelNameView: TextView = itemView.findViewById(R.id.tvChannelName)

    fun bind(
        channelName: String,
        isSelected: Boolean
    ) {
        channelNameView.text = channelName
        itemView.contentDescription = itemView.context.getString(
            R.string.channel_item_content_description,
            channelName
        )
        itemView.setBackgroundResource(
            if (isSelected) {
                R.drawable.bg_channel_selected
            } else {
                R.drawable.bg_channel_unselected
            }
        )
        itemView.setOnClickListener {
            onChannelClick(channelName)
        }
    }
}
