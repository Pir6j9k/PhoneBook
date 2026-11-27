package com.example.phonebook.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.phonebook.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: ContactsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // При выборе контакта открывается его карточка
        val adapter = ContactAdapter { contact ->

            val intent = Intent(
                this,
                ContactDetailActivity::class.java
            )

            intent.putExtra("contact_id", contact.id)

            startActivity(intent)
        }

        binding.contactsRecycler.layoutManager =
            LinearLayoutManager(this)

        binding.contactsRecycler.adapter = adapter

        // Поиск при каждом изменении текста
        binding.searchInput.doAfterTextChanged { text ->

            viewModel.search(
                text?.toString().orEmpty()
            )
        }

        // Открытие экрана добавления
        binding.addButton.setOnClickListener {

            startActivity(
                Intent(this, ContactEditActivity::class.java)
            )
        }

        // Наблюдение за списком контактов
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.contacts.collect { contacts ->

                    adapter.submitList(contacts)

                    binding.emptyText.visibility =
                        if (contacts.isEmpty())
                            android.view.View.VISIBLE
                        else
                            android.view.View.GONE
                }
            }
        }
    }
}