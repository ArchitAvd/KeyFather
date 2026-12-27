package com.keyfather.app.vault.storage

import java.io.IOException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class FakeVaultFile : VaultFile {
    var bytes: ByteArray? = null
    var failWrites = false

    override fun read() = bytes?.copyOf()

    override fun write(bytes: ByteArray) {
        if (failWrites) throw IOException("Disk full")
        this.bytes = bytes.copyOf()
    }

    override fun delete() {
        bytes = null
    }
}

/** An ordinary AES key, in place of one in the phone's secure hardware. */
class FakePhoneKey : PhoneKey {
    var key: SecretKey? = null

    override fun wrapCipher(): Cipher {
        val key = key ?: newKey().also { key = it }
        return Cipher.getInstance(AES_GCM).apply { init(Cipher.ENCRYPT_MODE, key) }
    }

    override fun unwrapCipher(iv: ByteArray): Cipher {
        val key = key ?: throw PhoneKeyLostException()
        return Cipher.getInstance(AES_GCM).apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        }
    }

    override fun delete() {
        key = null
    }

    companion object {
        fun newKey(): SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    }
}
