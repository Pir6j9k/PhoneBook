package com.example.phonebook.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.phonebook.R
import com.example.phonebook.data.Contact
import com.example.phonebook.databinding.ActivityContactEditBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ContactEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContactEditBinding

    private val viewModel: ContactsViewModel by viewModels()

    private var contactId: Long = 0
    private var photoUri: String? = null

    // Регистрация Photo Picker до запуска экрана
    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {

            try {

                // Сохраняем право чтения фотографии
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                photoUri = uri.toString()

                binding.contactPhoto.setImageURI(uri)

            } catch (e: SecurityException) {
                showMessage(R.string.photo_access_error)
            }

        } else {
            showMessage(R.string.photo_cancelled)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        binding = ActivityContactEditBinding.inflate(
            layoutInflater
        )

        setContentView(binding.root)

        contactId = intent.getLongExtra("contact_id", 0)

        // Восстановление выбранной фотографии
        photoUri = savedInstanceState?.getString("photo_uri")

        binding.titleText.setText(
            if (contactId == 0L)
                R.string.new_contact
            else
                R.string.edit_contact
        )

        // Форматирование телефона
        binding.phoneInput.addTextChangedListener(
            PhoneFormatWatcher(binding.phoneInput)
        )

        // Проверка электронной почты
        binding.emailInput.doAfterTextChanged { text ->

            val email = text?.toString().orEmpty().trim()

            binding.emailLayout.error =
                if (
                    email.isNotEmpty() &&
                    !Patterns.EMAIL_ADDRESS.matcher(email).matches()
                ) {
                    getString(R.string.invalid_email)
                } else {
                    null
                }
        }

        // Проверка имени
        binding.nameInput.doAfterTextChanged { text ->

            if (!text.isNullOrBlank()) {
                binding.nameLayout.error = null
            }
        }

        // Заполняем форму только при первом открытии
        if (contactId != 0L && savedInstanceState == null) {

            binding.saveButton.isEnabled = false

            lifecycleScope.launch {

                val contact = viewModel
                    .getContact(contactId)
                    .first()

                if (contact == null) {
                    finish()
                    return@launch
                }

                binding.nameInput.setText(contact.name)
                binding.phoneInput.setText(contact.phone)
                binding.emailInput.setText(contact.email)
                binding.addressInput.setText(contact.address)

                photoUri = contact.photoUri

                displayPhoto()
                binding.saveButton.isEnabled = true
            }
        } else {
            displayPhoto()
        }

        binding.photoButton.setOnClickListener {

            photoPicker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts
                        .PickVisualMedia.ImageOnly
                )
            )
        }

        binding.saveButton.setOnClickListener {
            saveContact()
        }
    }

    private fun saveContact() {

        val name = binding.nameInput.text
            ?.toString().orEmpty().trim()

        val phone = binding.phoneInput.text
            ?.toString().orEmpty().trim()

        val email = binding.emailInput.text
            ?.toString().orEmpty().trim()

        val address = binding.addressInput.text
            ?.toString().orEmpty().trim()

        var valid = true

        // Имя обязательно
        if (name.isBlank()) {

            binding.nameLayout.error =
                getString(R.string.name_required)

            valid = false

        } else {
            binding.nameLayout.error = null
        }

        // Проверяем полный формат телефона
        val phonePattern = Regex(
            """\+7 \(\d{3}\) \d{3}-\d{2}-\d{2}"""
        )

        if (!phonePattern.matches(phone)) {

            binding.phoneLayout.error =
                getString(R.string.invalid_phone)

            valid = false

        } else {
            binding.phoneLayout.error = null
        }

        // Email необязателен, но должен быть корректным
        if (
            email.isNotEmpty() &&
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {

            binding.emailLayout.error =
                getString(R.string.invalid_email)

            valid = false

        } else {
            binding.emailLayout.error = null
        }

        if (!valid) return

        val contact = Contact(
            id = contactId,
            name = name,
            phone = phone,
            email = email,
            address = address,
            photoUri = photoUri
        )

        // Защита от повторного нажатия
        binding.saveButton.isEnabled = false

        viewModel.save(contact) { success ->

            if (success) {
                showMessage(R.string.contact_saved)
                finish()
            } else {
                binding.saveButton.isEnabled = true
                showMessage(R.string.storage_error)
            }
        }
    }

    private fun displayPhoto() {

        photoUri?.let {

            try {
                binding.contactPhoto.setImageURI(Uri.parse(it))
            } catch (e: SecurityException) {
                showMessage(R.string.photo_access_error)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {

        outState.putString("photo_uri", photoUri)

        super.onSaveInstanceState(outState)
    }

    private fun showMessage(message: Int) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}