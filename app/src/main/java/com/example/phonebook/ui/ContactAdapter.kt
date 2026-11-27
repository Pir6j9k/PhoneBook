package com.example.phonebook.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.phonebook.data.Contact
import com.example.phonebook.databinding.ItemContactBinding

class ContactAdapter(
    private val onClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactAdapter.ContactHolder>(
    DiffCallback()
) {

    class ContactHolder(
        val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ContactHolder {

        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ContactHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ContactHolder,
        position: Int
    ) {

        val contact = getItem(position)

        holder.binding.nameText.text = contact.name
        holder.binding.phoneText.text = contact.phone

        holder.binding.root.setOnClickListener {
            onClick(contact)
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Contact>() {

        override fun areItemsTheSame(
            oldItem: Contact,
            newItem: Contact
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: Contact,
            newItem: Contact
        ): Boolean {
            return oldItem == newItem
        }
    }
}