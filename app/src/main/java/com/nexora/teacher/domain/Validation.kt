package com.nexora.teacher.domain

import com.nexora.teacher.R

object Validation {
    /** Returns a string resource id for the error, or null when the input is valid. */
    fun student(name: String, roll: String, classId: Long?, phone: String): Int? = when {
        name.isBlank() -> R.string.error_name_required
        (roll.trim().toIntOrNull() ?: 0) <= 0 -> R.string.error_roll_positive
        classId == null -> R.string.error_select_class
        phone.isNotBlank() && !phone.trim().matches(Regex("\\+?[0-9]{6,15}")) -> R.string.error_invalid_phone
        else -> null
    }
}
