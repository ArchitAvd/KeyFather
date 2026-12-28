package com.keyfather.app.vault.storage

import com.keyfather.app.vault.Credential
import java.io.IOException
import javax.crypto.Cipher

/** An unlock waiting for the user to authenticate. [cipher] is what the phone's prompt approves. */
class UnlockRequest internal constructor(
    val cipher: Cipher,
    /** The file to open, or null to create a new vault. */
    internal val file: ByteArray?,
)

/** The encrypted logins on the phone. The key is in memory only between [open] and [close]. */
class VaultStore(
    private val file: VaultFile,
    private val phoneKey: PhoneKey,
) {
    private class OpenVault(
        val header: VaultHeader,
        val key: ByteArray,
        /** The file as last read or written here. Null for a vault that is not written yet. */
        var file: ByteArray?,
    )

    private var openVault: OpenVault? = null

    fun exists(): Boolean = file.read() != null

    fun prepareUnlock(): UnlockRequest {
        val bytes = file.read()
        val cipher =
            if (bytes == null) {
                phoneKey.wrapCipher()
            } else {
                phoneKey.unwrapCipher(VaultHeader.parse(bytes).wrapIv)
            }
        return UnlockRequest(cipher, bytes)
    }

    /** Works only after the user has authenticated for [request]. Returns the saved logins. */
    fun open(request: UnlockRequest): List<Credential> {
        close()
        return if (request.file == null) create(request.cipher) else load(request.file, request.cipher)
    }

    private fun create(cipher: Cipher): List<Credential> {
        // Never replace a vault that appeared since the request was made.
        if (file.read() != null) throw IOException("A vault already exists")
        val key = newVaultKey()
        openVault = OpenVault(VaultHeader.wrapKey(key, cipher), key, file = null)
        try {
            save(emptyList())
        } catch (e: Exception) {
            close()
            throw e
        }
        return emptyList()
    }

    private fun load(
        bytes: ByteArray,
        cipher: Cipher,
    ): List<Credential> {
        val header = VaultHeader.parse(bytes)
        val key = header.unwrapKey(cipher)
        val json = openVault(bytes, key)
        val logins =
            try {
                decodeLogins(json)
            } finally {
                json.fill(0)
            }
        openVault = OpenVault(header, key, bytes)
        return logins
    }

    /** Replaces everything saved with [logins]. Fails if the file was changed by anything else in the meantime. */
    fun save(logins: List<Credential>) {
        val vault = checkNotNull(openVault) { "The vault is locked" }
        if (!file.read().contentEquals(vault.file)) throw IOException("The vault was changed elsewhere")
        val json = encodeLogins(logins)
        try {
            val sealed = sealVault(vault.header, vault.key, json)
            file.write(sealed)
            vault.file = sealed
        } finally {
            json.fill(0)
        }
    }

    fun close() {
        openVault?.key?.fill(0)
        openVault = null
    }

    /** Deletes every saved login for good. */
    fun deleteAll() {
        close()
        file.delete()
        phoneKey.delete()
    }
}
