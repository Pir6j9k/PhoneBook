package com.example.phonebook.data

import kotlinx.coroutines.flow.Flow

class ContactRepository(
    private val dao: ContactDao
) {

    val contacts = dao.getAll()

    fun getContact(id: Long): Flow<Contact?> {
        return dao.getById(id)
    }

    suspend fun save(contact: Contact) {
        dao.save(contact)
    }

    suspend fun delete(contact: Contact) {
        dao.delete(contact)
    }
}