package io.github.mobdev.data

import android.content.Context
import android.provider.ContactsContract
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull

class ContactRepository(
    private val context: Context
) {

    fun getContacts(): List<Contact> {

        val contacts = loadContacts()

        loadPhones(contacts)
        loadEmails(contacts)

        return contacts.values.map {
            it.copy(
                name = it.name?.takeUnless(String::isBlank),
                phoneNumber = it.phoneNumber?.takeUnless(String::isBlank),
                email = it.email?.takeUnless(String::isBlank)
            )
        }
    }

    private fun loadContacts(): MutableMap<Long, Contact> {

        val idCol = ContactsContract.Contacts._ID
        val nameCol = ContactsContract.Contacts.DISPLAY_NAME_PRIMARY

        return context.contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            arrayOf(idCol, nameCol),
            null,
            null,
            "$nameCol COLLATE LOCALIZED ASC"
        )?.use { cursor ->

            val idIndex = cursor.getColumnIndexOrThrow(idCol)
            val nameIndex = cursor.getColumnIndexOrThrow(nameCol)

            buildMap {
                while (cursor.moveToNext()) {

                    val id = cursor.getLong(idIndex)

                    val contact = Contact(
                        id = id,
                        name = cursor.getStringOrNull(nameIndex),
                        phoneNumber = null,
                        email = null
                    )

                    put(id, contact)
                }
            }.toMutableMap()
        } ?: mutableMapOf()
    }

    private fun loadPhones(contacts: MutableMap<Long, Contact>) {

        val idCol = ContactsContract.CommonDataKinds.Phone.CONTACT_ID
        val numCol = ContactsContract.CommonDataKinds.Phone.NUMBER
        val primCol = ContactsContract.CommonDataKinds.Phone.IS_PRIMARY

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(idCol, numCol, primCol),
            null,
            null,
            null
        )?.use { cursor ->

            val idIndex = cursor.getColumnIndexOrThrow(idCol)
            val numIndex = cursor.getColumnIndexOrThrow(numCol)
            val primIndex = cursor.getColumnIndexOrThrow(primCol)

            while (cursor.moveToNext()) {

                val id = cursor.getLongOrNull(idIndex) ?: continue
                val number = cursor.getStringOrNull(numIndex) ?: continue
                val isPrimary = cursor.getInt(primIndex) == 1

                contacts[id]
                    ?.takeIf { it.phoneNumber == null || isPrimary }
                    ?.let { contacts[id] = it.copy(phoneNumber = number) }
            }
        }
    }

    private fun loadEmails(contacts: MutableMap<Long, Contact>) {

        val idCol = ContactsContract.CommonDataKinds.Email.CONTACT_ID
        val mailCol = ContactsContract.CommonDataKinds.Email.ADDRESS
        val primCol = ContactsContract.CommonDataKinds.Email.IS_PRIMARY

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            arrayOf(idCol, mailCol, primCol),
            null,
            null,
            null
        )?.use { cursor ->

            val idIndex = cursor.getColumnIndexOrThrow(idCol)
            val mailIndex = cursor.getColumnIndexOrThrow(mailCol)
            val primIndex = cursor.getColumnIndexOrThrow(primCol)

            while (cursor.moveToNext()) {

                val id = cursor.getLongOrNull(idIndex) ?: continue
                val email = cursor.getStringOrNull(mailIndex) ?: continue
                val isPrimary = cursor.getInt(primIndex) == 1

                contacts[id]
                    ?.takeIf { it.email == null || isPrimary }
                    ?.let { contacts[id] = it.copy(email = email) }
            }
        }
    }
}