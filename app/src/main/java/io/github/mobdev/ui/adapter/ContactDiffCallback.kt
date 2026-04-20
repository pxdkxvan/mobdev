package io.github.mobdev.ui.adapter

import androidx.recyclerview.widget.DiffUtil
import io.github.mobdev.data.Contact

class ContactDiffCallback : DiffUtil.ItemCallback<Contact>() {

    override fun areItemsTheSame(
        oldItem: Contact,
        newItem: Contact
    ) = oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: Contact,
        newItem: Contact
    ) = oldItem == newItem
}
