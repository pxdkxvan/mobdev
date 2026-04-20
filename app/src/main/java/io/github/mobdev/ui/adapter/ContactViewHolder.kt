package io.github.mobdev.ui.adapter

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import io.github.mobdev.R
import io.github.mobdev.data.Contact

class ContactViewHolder(
    itemView: View,
    private val onContactClick: (Contact) -> Unit
) : RecyclerView.ViewHolder(itemView) {

    private val nameView: TextView = itemView.findViewById(R.id.tvContactName)

    fun bind(contact: Contact) {
        nameView.text =
            contact.name?.takeUnless(String::isBlank)
                ?: itemView.context.getString(R.string.unknown_contact_name)

        itemView.setOnClickListener {
            onContactClick(contact)
        }
    }
}
