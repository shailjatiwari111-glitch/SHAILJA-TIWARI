package com.example.data.local

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic password hashing (PBKDF2-HMAC-SHA256) and strict input sanitization utilities.
 */
object PasswordHasher {
  private const val PBKDF2_SHA256_PREFIX = "pbkdf2_sha256"
  private const val PBKDF2_SHA1_PREFIX = "pbkdf2_sha1"
  private const val PBKDF2_ITERATIONS = 100_000
  private const val KEY_LENGTH_BITS = 256

  const val MAX_EMAIL_LENGTH = 254
  const val MIN_PASSWORD_LENGTH = 6
  const val MAX_PASSWORD_LENGTH = 128
  const val MAX_DISPLAY_NAME_LENGTH = 80
  const val MAX_BIO_LENGTH = 280
  const val MAX_POST_LENGTH = 500
  const val MAX_SHORT_TEXT_LENGTH = 120

  private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
  private val TAG_ALLOWED_REGEX = Regex("[^a-zA-Z0-9_]")
  private val CONTROL_CHARS_REGEX = Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F]")

  fun generateSalt(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return bytes.joinToString("") { "%02x".format(it) }
  }

  /**
   * Derives a 256-bit key using PBKDF2WithHmacSHA256 (100,000 iterations), falling back safely
   * to PBKDF2WithHmacSHA1 only on older Android API 24-25 JVMs without HmacSHA256 support.
   */
  fun hashPassword(password: String, salt: String): String {
    val safePassword = password.take(MAX_PASSWORD_LENGTH).toCharArray()
    val saltBytes = salt.toByteArray(Charsets.UTF_8)
    val spec = PBEKeySpec(safePassword, saltBytes, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
      val derived = factory.generateSecret(spec).encoded
      "$PBKDF2_SHA256_PREFIX$$PBKDF2_ITERATIONS$${derived.toHex()}"
    } catch (_: NoSuchAlgorithmException) {
      val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
      val derived = factory.generateSecret(spec).encoded
      "$PBKDF2_SHA1_PREFIX$$PBKDF2_ITERATIONS$${derived.toHex()}"
    } finally {
      spec.clearPassword()
      safePassword.fill('\u0000')
    }
  }

  /**
   * Verifies PBKDF2 hashes and retains constant-time backward compatibility for legacy SHA-256 hashes.
   */
  fun verifyPassword(password: String, salt: String, expectedHash: String): Boolean {
    if (password.isBlank() || password.length > MAX_PASSWORD_LENGTH || salt.isBlank() || expectedHash.isBlank()) {
      return false
    }
    val parts = expectedHash.split("$")
    val computed: String = if (parts.size == 3 && (parts[0] == PBKDF2_SHA256_PREFIX || parts[0] == PBKDF2_SHA1_PREFIX)) {
      val algorithm = if (parts[0] == PBKDF2_SHA256_PREFIX) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"
      val iterations = parts[1].toIntOrNull()?.coerceIn(10_000, 300_000) ?: PBKDF2_ITERATIONS
      val safePassword = password.toCharArray()
      val spec = PBEKeySpec(safePassword, salt.toByteArray(Charsets.UTF_8), iterations, KEY_LENGTH_BITS)
      try {
        val factory = SecretKeyFactory.getInstance(algorithm)
        val derived = factory.generateSecret(spec).encoded
        "${parts[0]}$$iterations$${derived.toHex()}"
      } catch (_: Exception) {
        return false
      } finally {
        spec.clearPassword()
        safePassword.fill('\u0000')
      }
    } else {
      legacySha256Hash(password, salt)
    }

    return MessageDigest.isEqual(
      computed.toByteArray(Charsets.UTF_8),
      expectedHash.toByteArray(Charsets.UTF_8)
    )
  }

  fun needsHashUpgrade(storedHash: String): Boolean = !storedHash.startsWith("$PBKDF2_SHA256_PREFIX$")

  private fun legacySha256Hash(password: String, salt: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val input = "$salt:$password".toByteArray(Charsets.UTF_8)
    var hash = digest.digest(input)
    repeat(999) {
      digest.reset()
      hash = digest.digest(hash)
    }
    return hash.toHex()
  }

  private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

  fun isValidEmail(email: String): Boolean {
    val trimmed = email.trim()
    return trimmed.length <= MAX_EMAIL_LENGTH && EMAIL_REGEX.matches(trimmed)
  }

  fun isValidPassword(password: String): Boolean =
    password.length in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH &&
      !CONTROL_CHARS_REGEX.containsMatchIn(password)

  fun sanitizeText(raw: String, maxLength: Int = MAX_POST_LENGTH): String {
    return CONTROL_CHARS_REGEX.replace(raw, "")
      .trim()
      .take(maxLength)
  }

  fun sanitizeGamerTag(raw: String): String {
    val cleaned = raw.trim().removePrefix("@").replace(" ", "_")
      .let { TAG_ALLOWED_REGEX.replace(it, "") }
      .lowercase()
      .take(30)
      .ifBlank { "advocate" }
    return "@$cleaned"
  }

  fun sanitizeAvatarEmoji(raw: String): String {
    val cleaned = sanitizeText(raw, 8)
    return if (cleaned == "🦉" || cleaned.isBlank()) "⚖️" else cleaned
  }
}
