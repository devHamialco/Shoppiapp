package com.example.shoppiapp.domain.security

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordHashResult(
    val hashHex: String,
    val saltHex: String
)

object PasswordHasher {
    private const val PRIMARY_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val FALLBACK_ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    fun hashPassword(password: String): PasswordHashResult {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val algorithm = resolveAlgorithm()
        val derived = deriveKey(password.toCharArray(), salt, algorithm)
        return PasswordHashResult(
            hashHex = "$algorithm:${derived.toHexString()}",
            saltHex = salt.toHexString()
        )
    }

    fun verifyPassword(
        candidatePassword: String,
        storedHash: String,
        storedSaltHex: String
    ): Boolean {
        val parts = storedHash.split(':', limit = 2)
        val algorithm = if (parts.size == 2) parts[0] else PRIMARY_ALGORITHM
        val expectedHashHex = if (parts.size == 2) parts[1] else storedHash
        val salt = storedSaltHex.hexToByteArray() ?: return false
        val expectedBytes = expectedHashHex.hexToByteArray() ?: return false
        val candidateBytes = try {
            deriveKey(candidatePassword.toCharArray(), salt, algorithm)
        } catch (_: NoSuchAlgorithmException) {
            return false
        }
        return MessageDigest.isEqual(candidateBytes, expectedBytes)
    }

    private fun resolveAlgorithm(): String {
        return try {
            SecretKeyFactory.getInstance(PRIMARY_ALGORITHM)
            PRIMARY_ALGORITHM
        } catch (_: NoSuchAlgorithmException) {
            FALLBACK_ALGORITHM
        }
    }

    private fun deriveKey(passwordChars: CharArray, salt: ByteArray, algorithm: String): ByteArray {
        val spec = PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(algorithm)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            passwordChars.fill('\u0000')
        }
    }

    private fun ByteArray.toHexString(): String =
        joinToString(separator = "") { byte -> "%02x".format(byte) }

    private fun String.hexToByteArray(): ByteArray? {
        if (length % 2 != 0) return null
        val output = ByteArray(length / 2)
        for (i in indices step 2) {
            val hi = Character.digit(this[i], 16)
            val lo = Character.digit(this[i + 1], 16)
            if (hi == -1 || lo == -1) return null
            output[i / 2] = ((hi shl 4) + lo).toByte()
        }
        return output
    }
}
