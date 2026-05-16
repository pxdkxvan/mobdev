package io.github.mobdev.ui.adapter

import androidx.recyclerview.widget.DiffUtil

class ChannelDiffCallback : DiffUtil.ItemCallback<String>() {

    override fun areItemsTheSame(
        oldItem: String,
        newItem: String
    ) = oldItem == newItem

    override fun areContentsTheSame(
        oldItem: String,
        newItem: String
    ) = oldItem == newItem
}
