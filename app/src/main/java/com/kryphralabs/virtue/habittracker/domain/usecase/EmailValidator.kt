package com.kryphralabs.virtue.habittracker.domain.usecase

internal object EmailValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$")

    fun isValid(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isEmpty() || trimmed.length > 254) return false
        if (trimmed.contains("..")) return false
        val localPart = trimmed.substringBefore('@')
        if (localPart.isEmpty() || localPart.length > 64 || localPart.startsWith('.') || localPart.endsWith('.')) {
            return false
        }
        return EMAIL_REGEX.matches(trimmed)
    }
}
