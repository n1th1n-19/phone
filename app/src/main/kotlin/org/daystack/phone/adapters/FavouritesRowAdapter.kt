package org.daystack.phone.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import org.daystack.commons.extensions.applyColorFilter
import org.daystack.commons.helpers.SimpleContactsHelper
import org.daystack.commons.models.contacts.Contact
import org.daystack.phone.databinding.ItemFavouriteBinding

/** The horizontal row of starred contacts on Home. Tap places a call to the contact's main number. */
class FavouritesRowAdapter(
    private var contacts: List<Contact>,
    private var textColor: Int,
    private val onClick: (Contact) -> Unit,
) : RecyclerView.Adapter<FavouritesRowAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFavouriteBinding) : RecyclerView.ViewHolder(binding.root)

    fun update(newContacts: List<Contact>, newTextColor: Int) {
        contacts = newContacts
        textColor = newTextColor
        @Suppress("NotifyDataSetChanged")
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemFavouriteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = contacts.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val contact = contacts[position]
        val name = contact.getNameToDisplay()
        holder.binding.apply {
            favouriteName.text = name.substringBefore(' ')
            favouriteName.setTextColor(textColor)
            favouriteCallBadge.applyColorFilter(textColor)
            SimpleContactsHelper(root.context).loadContactImage(contact.photoUri, favouriteAvatar, name)
            favouriteItem.contentDescription = name
            favouriteItem.setOnClickListener { onClick(contact) }
        }
    }
}
