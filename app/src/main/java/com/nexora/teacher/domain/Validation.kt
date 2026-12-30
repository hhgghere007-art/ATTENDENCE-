package com.nexora.teacher.domain

object Validation {
    /** Returns an error message, or null when the input is valid. */
    fun student(name: String, roll: String, classId: Long?, phone: String): String? = when {
        name.isBlank() -> "Enter the student name"
        (roll.trim().toIntOrNull() ?: 0) <= 0 -> "Roll must be a positive number"
        classId == null -> "Select a class"
        phone.isNotBlank() && !phone.trim().matches(Regex("\\+?[0-9]{6,15}")) -> "Invalid phone number"
        else -> null
    }
}
