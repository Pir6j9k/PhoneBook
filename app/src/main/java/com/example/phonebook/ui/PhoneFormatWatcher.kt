package com.example.phonebook.ui

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

class PhoneFormatWatcher(
    private val editText: EditText
) : TextWatcher {

    // Флаг защиты от повторного вызова
    private var isFormatting = false

    override fun beforeTextChanged(
        s: CharSequence?,
        start: Int,
        count: Int,
        after: Int
    ) {}

    override fun onTextChanged(
        s: CharSequence?,
        start: Int,
        before: Int,
        count: Int
    ) {}

    override fun afterTextChanged(s: Editable?) {

        if (isFormatting || s == null) return

        isFormatting = true

        try {

            val raw = s.toString()
            var digits = raw.filter { it in '0'..'9' }

            // Позволяем очистить поле
            if (digits.isEmpty()) return

            // Убираем код страны или начальную восьмёрку
            if (
                raw.startsWith("+7") ||
                digits.startsWith("8") ||
                (digits.length == 11 && digits.startsWith("7"))
            ) {
                digits = digits.drop(1)
            }

            digits = digits.take(10)

            val result = buildString {

                append("+7")

                if (digits.isNotEmpty()) {
                    append(" (")
                    append(digits.take(3))
                }

                if (digits.length > 3) {
                    append(") ")
                    append(digits.drop(3).take(3))
                }

                if (digits.length > 6) {
                    append("-")
                    append(digits.drop(6).take(2))
                }

                if (digits.length > 8) {
                    append("-")
                    append(digits.drop(8).take(2))
                }
            }

            if (raw != result) {
                s.replace(0, s.length, result)
                editText.setSelection(s.length)
            }

        } finally {
            isFormatting = false
        }
    }
}