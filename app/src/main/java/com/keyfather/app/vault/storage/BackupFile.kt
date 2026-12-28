package com.keyfather.app.vault.storage

import com.keyfather.app.vault.Credential
import java.nio.ByteBuffer
import java.security.SecureRandom
import java.text.Normalizer
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Far more than any real vault needs. Keeps a wrongly chosen file from filling the memory. */
const val MAX_BACKUP_BYTES = 10 * 1024 * 1024

private val MARKER = "KEYFATHER".encodeToByteArray()
private const val VERSION: Byte = 1

/** Makes each guess at the passphrase slow. The file stores it, so it can be raised later. */
private const val ITERATIONS = 600_000

/** A changed file must not be able to keep the phone busy for minutes. */
private const val MAX_ITERATIONS = 5_000_000
private const val SALT_BYTES = 16
private const val IV_BYTES = 12
private const val KEY_BITS = 256
private val HEADER_BYTES = MARKER.size + 1 + Int.SIZE_BYTES + SALT_BYTES + IV_BYTES

enum class BackupProblem {
    NOT_A_BACKUP,
    NEWER_VERSION,

    /** These two look the same: either way the contents fail their check. */
    WRONG_PASSPHRASE_OR_DAMAGED,
}

class BackupException(
    val problem: BackupProblem,
) : Exception(problem.name)

/**
 * Builds an exported file: `marker | version | iterations | salt | IV | encrypted logins`.
 * Its key comes from [passphrase] alone, so that it opens on any phone. Slow on purpose.
 */
fun sealBackup(
    logins: List<Credential>,
    passphrase: String,
    iterations: Int = ITERATIONS,
): ByteArray {
    val random = SecureRandom()
    val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
    val iv = ByteArray(IV_BYTES).also(random::nextBytes)
    val header =
        ByteBuffer
            .allocate(HEADER_BYTES)
            .put(MARKER)
            .put(VERSION)
            .putInt(iterations)
            .put(salt)
            .put(iv)
            .array()
    val json = encodeLogins(logins)
    try {
        return header + backupCipher(Cipher.ENCRYPT_MODE, passphrase, salt, iterations, iv, header).doFinal(json)
    } finally {
        json.fill(0)
    }
}

/** Throws [BackupException] if [file] cannot be opened with [passphrase]. Slow on purpose. */
fun openBackup(
    file: ByteArray,
    passphrase: String,
    minIterations: Int = ITERATIONS,
): List<Credential> {
    checkBackup(file)
    val header = file.copyOf(HEADER_BYTES)
    val fields = ByteBuffer.wrap(header, MARKER.size + 1, HEADER_BYTES - MARKER.size - 1)
    val iterations = fields.getInt()
    val salt = ByteArray(SALT_BYTES).also(fields::get)
    val iv = ByteArray(IV_BYTES).also(fields::get)
    if (iterations !in minIterations..MAX_ITERATIONS) {
        throw BackupException(BackupProblem.WRONG_PASSPHRASE_OR_DAMAGED)
    }
    val json =
        try {
            backupCipher(Cipher.DECRYPT_MODE, passphrase, salt, iterations, iv, header)
                .doFinal(file, HEADER_BYTES, file.size - HEADER_BYTES)
        } catch (_: AEADBadTagException) {
            throw BackupException(BackupProblem.WRONG_PASSPHRASE_OR_DAMAGED)
        }
    try {
        return decodeLogins(json)
    } catch (_: VaultDamagedException) {
        // The contents passed their check, so Keyfather wrote them, but in a way this version does not know.
        throw BackupException(BackupProblem.NEWER_VERSION)
    } finally {
        json.fill(0)
    }
}

/** Quick checks that need no passphrase. Throws [BackupException] if [file] cannot be an exported file. */
fun checkBackup(file: ByteArray) {
    if (file.size <= MARKER.size || !file.copyOf(MARKER.size).contentEquals(MARKER)) {
        throw BackupException(BackupProblem.NOT_A_BACKUP)
    }
    if (file[MARKER.size] != VERSION) throw BackupException(BackupProblem.NEWER_VERSION)
    if (file.size < HEADER_BYTES + GCM_TAG_BITS / 8 || file.size > MAX_BACKUP_BYTES) {
        throw BackupException(BackupProblem.WRONG_PASSPHRASE_OR_DAMAGED)
    }
}

private fun backupCipher(
    mode: Int,
    passphrase: String,
    salt: ByteArray,
    iterations: Int,
    iv: ByteArray,
    header: ByteArray,
): Cipher {
    // Keyboards can write the same accented letter in two ways. Both have to give the same key.
    val characters = Normalizer.normalize(passphrase, Normalizer.Form.NFC).toCharArray()
    val spec = PBEKeySpec(characters, salt, iterations, KEY_BITS)
    val key =
        try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            characters.fill('\u0000')
        }
    return Cipher.getInstance(AES_GCM).apply {
        init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
        key.fill(0)
        // Not secret, but no part of it can then be changed unnoticed.
        updateAAD(header)
    }
}
