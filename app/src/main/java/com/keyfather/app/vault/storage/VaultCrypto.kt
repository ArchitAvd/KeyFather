package com.keyfather.app.vault.storage

import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

const val AES_GCM = "AES/GCM/NoPadding"
const val GCM_TAG_BITS = 128

private const val VERSION: Byte = 1
private const val IV_BYTES = 12
private const val KEY_BYTES = 32
private const val TAG_BYTES = GCM_TAG_BITS / 8
private const val HEADER_BYTES = 1 + IV_BYTES + KEY_BYTES + TAG_BYTES

/** The file cannot be read: it was changed, cut short, or written by a newer app. */
class VaultDamagedException(
    message: String,
) : Exception(message)

/**
 * The start of the vault file: `version | wrap IV | wrapped vault key`.
 * The vault key encrypts the logins, and is itself encrypted ("wrapped") by the phone key.
 */
class VaultHeader private constructor(
    val bytes: ByteArray,
) {
    val wrapIv: ByteArray get() = bytes.copyOfRange(1, 1 + IV_BYTES)

    /** Needs a decrypt cipher made with [wrapIv], after the user has authenticated. */
    fun unwrapKey(cipher: Cipher): ByteArray {
        val key = decrypt(cipher, bytes.copyOfRange(1 + IV_BYTES, HEADER_BYTES))
        if (key.size != KEY_BYTES) throw VaultDamagedException("Wrong key size")
        return key
    }

    companion object {
        /** Needs an encrypt cipher from the phone key, after the user has authenticated. */
        fun wrapKey(
            vaultKey: ByteArray,
            cipher: Cipher,
        ): VaultHeader {
            val wrapped = cipher.doFinal(vaultKey)
            check(cipher.iv.size == IV_BYTES)
            return VaultHeader(byteArrayOf(VERSION) + cipher.iv + wrapped)
        }

        fun parse(file: ByteArray): VaultHeader {
            if (file.isEmpty()) throw VaultDamagedException("Empty file")
            if (file[0] != VERSION) throw VaultDamagedException("Unknown version")
            if (file.size < HEADER_BYTES + IV_BYTES + TAG_BYTES) throw VaultDamagedException("File cut short")
            return VaultHeader(file.copyOf(HEADER_BYTES))
        }
    }
}

fun newVaultKey(): ByteArray = ByteArray(KEY_BYTES).also(SecureRandom()::nextBytes)

/** Builds the whole file: `header | data IV | encrypted data`. The IV is new every time. */
fun sealVault(
    header: VaultHeader,
    vaultKey: ByteArray,
    data: ByteArray,
): ByteArray {
    val cipher = Cipher.getInstance(AES_GCM)
    val iv = ByteArray(IV_BYTES).also(SecureRandom()::nextBytes)
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(vaultKey, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
    // Not secret, but ties the data to this header so that neither can be swapped.
    cipher.updateAAD(header.bytes)
    return header.bytes + iv + cipher.doFinal(data)
}

fun openVault(
    file: ByteArray,
    vaultKey: ByteArray,
): ByteArray {
    val header = VaultHeader.parse(file)
    val dataStart = HEADER_BYTES + IV_BYTES
    val cipher = Cipher.getInstance(AES_GCM)
    cipher.init(
        Cipher.DECRYPT_MODE,
        SecretKeySpec(vaultKey, "AES"),
        GCMParameterSpec(GCM_TAG_BITS, file, HEADER_BYTES, IV_BYTES),
    )
    cipher.updateAAD(header.bytes)
    return decrypt(cipher, file.copyOfRange(dataStart, file.size))
}

private fun decrypt(
    cipher: Cipher,
    data: ByteArray,
): ByteArray =
    try {
        cipher.doFinal(data)
    } catch (_: AEADBadTagException) {
        throw VaultDamagedException("Wrong key or changed data")
    }
