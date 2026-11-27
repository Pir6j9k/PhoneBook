package com.example.phonebook.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    // Получение всех контактов в алфавитном порядке
    @Query("SELECT * FROM contacts ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Contact>>

    // Получение одного контакта по идентификатору
    @Query("SELECT * FROM contacts WHERE id = :id")
    fun getById(id: Long): Flow<Contact?>

    // Добавление или обновление контакта
    @Upsert
    suspend fun save(contact: Contact)

    // Удаление контакта
    @Delete
    suspend fun delete(contact: Contact)
}