package `in`.visheshraghuvanshi.gitaverse.data.backup

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Password protection for backup files (format version 2). The ordinary backup JSON is encrypted with AES-256-GCM,
 * whose key is derived from the password with PBKDF2-HMAC-SHA256 and a random salt; GCM also detects a wrong password
 * or a changed file. The result is a small JSON envelope, so the file is still recognisably a GitaVerse backup:
 *
 * { "app": "GitaVerse", "version": 2, "kdf": "PBKDF2WithHmacSHA256", "iterations": 200000,
 *   "salt": "...", "iv": "...", "data": "..." }   (base64)
 *
 * Nothing about the password is stored. Forgetting it means the file cannot be opened, by anyone.
 */
object BackupCrypto {
    const val FORMAT_VERSION = 2
    const val ITERATIONS = 200_000
    private const val KDF = "PBKDF2WithHmacSHA256"
    private const val CIPHER = "AES/GCM/NoPadding"
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12

    @Serializable
    private data class Envelope(
        val app: String = "",
        val version: Int = 0,
        val kdf: String = "",
        val iterations: Int = 0,
        val salt: String = "",
        val iv: String = "",
        val data: String = "",
    )

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true }
    private val random = SecureRandom()

    /** Wraps a plain backup ([BackupCodec.encode]) with [password]. Slow on purpose (about a second): run it off the UI. */
    fun encrypt(plain: String, password: CharArray, iterations: Int = ITERATIONS): String {
        require(password.isNotEmpty()) { "A password is needed" }
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance(CIPHER)
        cipher.init(Cipher.ENCRYPT_MODE, key(password, salt, iterations), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(header(iterations))
        val sealed = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val b64 = Base64.getEncoder()
        return json.encodeToString(
            Envelope.serializer(),
            Envelope(BackupCodec.APP, FORMAT_VERSION, KDF, iterations, b64.encodeToString(salt), b64.encodeToString(iv), b64.encodeToString(sealed)),
        )
    }

    /** True when [text] is a password-protected GitaVerse backup (whatever the password). */
    fun isEncrypted(text: String): Boolean = envelope(text) != null

    sealed interface Result {
        data class Opened(val plain: String) : Result
        data object WrongPassword : Result
        data object NotABackup : Result
    }

    /** Opens a protected backup. A wrong password and a changed file look the same to GCM, both are [Result.WrongPassword]. */
    fun decrypt(text: String, password: CharArray): Result {
        val e = envelope(text) ?: return Result.NotABackup
        return try {
            val b64 = Base64.getDecoder()
            val cipher = Cipher.getInstance(CIPHER)
            cipher.init(Cipher.DECRYPT_MODE, key(password, b64.decode(e.salt), e.iterations), GCMParameterSpec(TAG_BITS, b64.decode(e.iv)))
            cipher.updateAAD(header(e.iterations))
            Result.Opened(String(cipher.doFinal(b64.decode(e.data)), Charsets.UTF_8))
        } catch (_: AEADBadTagException) {
            Result.WrongPassword
        } catch (_: IllegalArgumentException) {
            Result.NotABackup // broken base64
        }
    }

    private fun envelope(text: String): Envelope? {
        val e = runCatching { json.decodeFromString(Envelope.serializer(), text) }.getOrNull() ?: return null
        val sane = e.app == BackupCodec.APP && e.version == FORMAT_VERSION && e.kdf == KDF &&
            e.iterations in 10_000..10_000_000 && e.salt.isNotEmpty() && e.iv.isNotEmpty() && e.data.isNotEmpty()
        return e.takeIf { sane }
    }

    /** The settings that must not be swapped are authenticated along with the data. */
    private fun header(iterations: Int) = "${BackupCodec.APP}|$FORMAT_VERSION|$KDF|$iterations".toByteArray(Charsets.UTF_8)

    private fun key(password: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, iterations, KEY_BITS)
        try {
            val bytes = SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded
            return SecretKeySpec(bytes, "AES")
        } finally {
            spec.clearPassword()
        }
    }
}
