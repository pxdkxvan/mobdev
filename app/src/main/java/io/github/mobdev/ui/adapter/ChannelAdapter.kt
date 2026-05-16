package io.github.mobdev.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import io.github.mobdev.R

class ChannelAdapter(
    private val onChannelClick: (String) -> Unit
) : ListAdapter<String, ChannelViewHolder>(ChannelDiffCallback()) {

    var selectedChannel: String? = null
        set(value) {
            val previousValue = field
            field = value
            val previousPosition =
                currentList.indexOfFirst { channel -> channel == previousValue }
            val currentPosition =
                currentList.indexOfFirst { channel -> channel == value }

            if (previousPosition >= 0) {
                notifyItemChanged(previousPosition)
            }

            if (currentPosition >= 0 && currentPosition != previousPosition) {
                notifyItemChanged(currentPosition)
            }
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel, parent, false)
        return ChannelViewHolder(view, onChannelClick)
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        val channelName = getItem(position)
        holder.bind(
            channelName = channelName,
            isSelected = channelName == selectedChannel
        )
    }
}
