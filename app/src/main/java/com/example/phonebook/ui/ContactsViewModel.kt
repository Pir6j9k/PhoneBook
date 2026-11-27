package com.example.phonebook.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.phonebook.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ContactsViewModel(
    application: Application,
    private val state: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = ContactRepository(
        AppDatabase.getDatabase(application).contactDao()
    )

    // Поисковый запрос сохраняется при пересоздании экрана
    private val searchQuery = state.getStateFlow("query", "")

    // Объединяем список контактов и поисковый запрос
    val contacts = combine(
        repository.contacts,
        searchQuery
    ) { contacts, query ->

        val value = query.trim()
        val digits = value.filter { it.isDigit() }

        contacts.filter { contact ->

            val nameMatches = contact.name.contains(
                value,
                ignoreCase = true
            )

            val phoneMatches = digits.isNotEmpty() &&
                    value.all {
                        it.isDigit() || it in "+-() "
                    } &&
                    contact.phone
                        .filter { it.isDigit() }
                        .contains(digits)

            nameMatches || phoneMatches
        }

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun search(query: String) {
        state["query"] = query
    }

    fun getContact(id: Long): Flow<Contact?> {
        return repository.getContact(id)
    }

    // Сохраняем контакт, затем сообщаем результат экрану
    fun save(
        contact: Contact,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.save(contact)
                onResult(true)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun delete(
        contact: Contact,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.delete(contact)
                onResult(true)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }
}