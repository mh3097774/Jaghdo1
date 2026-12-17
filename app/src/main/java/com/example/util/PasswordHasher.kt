package com.example.util

import java.security.MessageDigest

object PasswordHasher {
    private const val STATIC_PEPPER = "joghd_owl_2026_salt"

    fun hash(rawPassword: String, email: String): String {
        val input = "${email.trim().lowercase()}:$rawPassword:$STATIC_PEPPER"
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(rawPassword: String, email: String, storedHash: String): Boolean {
        return hash(rawPassword, email) == storedHash
    }
}
