package com.example.phonebook.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.phonebook.R
import com.example.phonebook.data.Contact
import com.example.phonebook.databinding.ActivityContactDetailBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ContactDetailActivity : AppCompatActivity() {

    private lateinit var binding:
            ActivityContactDetailBinding

    private val viewModel: ContactsViewModel by viewModels()

    private var contact: Contact? = null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        binding = ActivityContactDetailBinding.inflate(
            layoutInflater
        )

        setContentView(binding.root)

        val contactId = intent.getLongExtra("contact_id", 0)

        if (contactId == 0L) {
            finish()
            return
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.getContact(contactId).collect {

                    contact = it

                    if (it == null) {
                        finish()
                    } else {
                        renderContact(it)
                    }
                }
            }
        }

        // Открытие приложения телефона
        binding.callButton.setOnClickListener {

            contact?.let {

                val phone = it.phone.filter { c ->
                    c.isDigit() || c == '+'
                }

                openExternal(
                    Intent(
                        Intent.ACTION_DIAL,
                        Uri.fromParts("tel", phone, null)
                    )
                )
            }
        }

        // Открытие почтового приложения
        binding.emailButton.setOnClickListener {

            contact?.let {

                if (it.email.isBlank()) {
                    showMessage(R.string.no_email)
                } else {
                    openExternal(
                        Intent(
                            Intent.ACTION_SENDTO,
                            Uri.fromParts("mailto", it.email, null)
                        )
                    )
                }
            }
        }

        // Открытие адреса на карте
        binding.mapButton.setOnClickListener {

            contact?.let {

                if (it.address.isBlank()) {
                    showMessage(R.string.no_address)
                } else {

                    val uri = Uri.parse(
                        "geo:0,0?q=${Uri.encode(it.address)}"
                    )

                    openExternal(
                        Intent(Intent.ACTION_VIEW, uri)
                    )
                }
            }
        }

        // Редактирование
        binding.editButton.setOnClickListener {

            contact?.let {

                startActivity(
                    Intent(
                        this,
                        ContactEditActivity::class.java
                    ).putExtra("contact_id", it.id)
                )
            }
        }

        // Удаление с подтверждением
        binding.deleteButton.setOnClickListener {

            contact?.let { selected ->

                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.delete_contact)
                    .setMessage(R.string.delete_confirmation)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete) { _, _ ->

                        viewModel.delete(selected) { success ->

                            if (success) finish()
                            else showMessage(R.string.storage_error)
                        }
                    }
                    .show()
            }
        }
    }

    private fun renderContact(contact: Contact) {

        binding.nameText.text = contact.name
        binding.phoneText.text = contact.phone

        binding.emailText.text = contact.email.ifBlank {
            getString(R.string.not_specified)
        }

        binding.addressText.text = contact.address.ifBlank {
            getString(R.string.not_specified)
        }

        binding.contactPhoto.setImageResource(
            android.R.drawable.ic_menu_gallery
        )

        contact.photoUri?.let { value ->

            try {
                binding.contactPhoto.setImageURI(Uri.parse(value))
            } catch (e: SecurityException) {
                showMessage(R.string.photo_access_error)
            }
        }
    }

    private fun openExternal(intent: Intent) {

        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            showMessage(R.string.no_application)
        } catch (e: SecurityException) {
            showMessage(R.string.permission_error)
        }
    }

    private fun showMessage(message: Int) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}