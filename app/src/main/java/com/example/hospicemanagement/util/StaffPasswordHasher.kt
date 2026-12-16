package com.example.hospicemanagement.util

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Salted PBKDF2 password hashes for the local coursework prototype. */
object StaffPasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    data class PasswordHash(val salt: String, val hash: String)

    fun create(password: String): PasswordHash {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return PasswordHash(Base64.encodeToString(salt, Base64.NO_WRAP), derive(password, salt))
    }

    fun matches(password: String, salt: String, expectedHash: String): Boolean = try {
        val saltBytes = Base64.decode(salt, Base64.NO_WRAP)
        val actual = Base64.decode(derive(password, saltBytes), Base64.NO_WRAP)
        MessageDigest.isEqual(actual, Base64.decode(expectedHash, Base64.NO_WRAP))
    } catch (_: Exception) { false }

    private fun derive(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } finally { spec.clearPassword() }
    }
}
