package com.keyfather.app.vault.storage

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import java.security.KeyStore
import java.security.UnrecoverableKeyException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** The phone key is gone for good, for example because the screen lock was removed. */
class PhoneKeyLostException : Exception()

/** The key that protects the vault key. Its ciphers work only once the user has authenticated. */
interface PhoneKey {
    /** For a new vault. Creates the key if there is no usable one. */
    fun wrapCipher(): Cipher

    /** For an existing vault. Throws [PhoneKeyLostException] rather than ever making a new key. */
    fun unwrapCipher(iv: ByteArray): Cipher

    fun delete()
}

/** Kept in the phone's secure hardware. The key itself can never be read, even by this app. */
class KeystorePhoneKey : PhoneKey {
    private val keyStore by lazy { KeyStore.getInstance(PROVIDER).apply { load(null) } }

    override fun wrapCipher(): Cipher {
        val key =
            try {
                existingKey()
            } catch (_: PhoneKeyLostException) {
                null
            }
        if (key != null) {
            try {
                return encryptCipher(key)
            } catch (_: KeyPermanentlyInvalidatedException) {
                // Replaced below. No vault depends on it.
            }
        }
        return encryptCipher(createKey())
    }

    override fun unwrapCipher(iv: ByteArray): Cipher {
        val key = existingKey() ?: throw PhoneKeyLostException()
        return try {
            Cipher.getInstance(AES_GCM).apply {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            }
        } catch (_: KeyPermanentlyInvalidatedException) {
            throw PhoneKeyLostException()
        }
    }

    override fun delete() = keyStore.deleteEntry(ALIAS)

    private fun existingKey(): SecretKey? =
        try {
            keyStore.getKey(ALIAS, null) as SecretKey?
        } catch (e: UnrecoverableKeyException) {
            // Other causes can be temporary, so they must not be reported as a lost key.
            if (e.cause is KeyPermanentlyInvalidatedException) throw PhoneKeyLostException()
            throw e
        }

    private fun encryptCipher(key: SecretKey) = Cipher.getInstance(AES_GCM).apply { init(Cipher.ENCRYPT_MODE, key) }

    private fun createKey(): SecretKey =
        try {
            generateKey(strongBox = true)
        } catch (_: StrongBoxUnavailableException) {
            // Most phones lack this separate security chip. The normal secure hardware is used instead.
            generateKey(strongBox = false)
        }

    private fun generateKey(strongBox: Boolean): SecretKey {
        val spec =
            KeyGenParameterSpec
                .Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true)
                // 0 means every single use needs its own authentication.
                .setUserAuthenticationParameters(
                    0,
                    KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL,
                ).setIsStrongBoxBacked(strongBox)
                .build()
        return KeyGenerator
            .getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
            .apply { init(spec) }
            .generateKey()
    }

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
        const val ALIAS = "vault"
    }
}
