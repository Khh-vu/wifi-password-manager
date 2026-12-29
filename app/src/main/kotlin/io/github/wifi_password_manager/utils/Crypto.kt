package io.github.wifi_password_manager.utils

import android.security.keystore.KeyProperties
import io.github.wifi_password_manager.domain.model.ExportOption
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object Crypto {
    private const val ALGORITHM = KeyProperties.KEY_ALGORITHM_AES
    private const val BLOCK_MODE = KeyProperties.BLOCK_MODE_GCM
    private const val PADDING = KeyProperties.ENCRYPTION_PADDING_NONE
    private const val TRANSFORMATION = "$ALGORITHM/$BLOCK_MODE/$PADDING"

    private val ITERATIONS = intArrayOf(100_000, 600_000)
    private val FORMAT_VERSION = ITERATIONS.lastIndex

    private const val KEY_LENGTH = 256
    private const val HEADER_LENGTH = 1
    private const val SALT_LENGTH = 16
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128
    private const val MIN_LENGTH = HEADER_LENGTH + SALT_LENGTH + GCM_IV_LENGTH + GCM_TAG_LENGTH / 8

    class CorruptedFileException(message: String) : Exception(message)

    class UnsupportedFormatException(message: String) : Exception(message)

    private fun deriveKey(password: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH)
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, ALGORITHM)
    }

    fun encrypt(content: ByteArray, password: String, option: ExportOption): ByteArray {
        val salt = ByteArray(SALT_LENGTH).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(GCM_IV_LENGTH).also { SecureRandom().nextBytes(it) }
        val key = deriveKey(password, salt, ITERATIONS[FORMAT_VERSION])
        val header = byteArrayOf(((FORMAT_VERSION shl 4) or option.ordinal).toByte())

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        cipher.updateAAD(header)
        val encrypted = cipher.doFinal(content)

        return header + salt + iv + encrypted
    }

    fun decrypt(content: ByteArray, password: String): Pair<ExportOption, ByteArray> {
        if (content.size < MIN_LENGTH) {
            throw CorruptedFileException("File too short: ${content.size} bytes")
        }
        val header = content[0].toInt() and 0xFF
        val version = header ushr 4
        val iterations =
            ITERATIONS.getOrNull(version)
                ?: throw UnsupportedFormatException("Unsupported format version: $version")
        val salt = content.copyOfRange(HEADER_LENGTH, HEADER_LENGTH + SALT_LENGTH)
        val iv =
            content.copyOfRange(
                HEADER_LENGTH + SALT_LENGTH,
                HEADER_LENGTH + SALT_LENGTH + GCM_IV_LENGTH,
            )
        val encrypted =
            content.copyOfRange(HEADER_LENGTH + SALT_LENGTH + GCM_IV_LENGTH, content.size)
        val key = deriveKey(password, salt, iterations)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))

        if (version > 0) cipher.updateAAD(content, 0, HEADER_LENGTH)
        val decrypted = cipher.doFinal(encrypted)

        val optionIndex = header and 0x0F
        val option =
            ExportOption.entries.getOrNull(optionIndex)
                ?: throw UnsupportedFormatException("Unsupported export option: $optionIndex")
        return option to decrypted
    }
}
