package com.keyfather.app.vault.storage

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

interface VaultFile {
    /** The file's contents, or null if there is no file yet. */
    fun read(): ByteArray?

    fun write(bytes: ByteArray)

    fun delete()
}

/** In the app's private storage. A write that is interrupted leaves the old file in place. */
class PrivateVaultFile(
    context: Context,
) : VaultFile {
    private val file = AtomicFile(File(context.applicationContext.filesDir, "vault.bin"))

    override fun read(): ByteArray? =
        try {
            file.readFully()
        } catch (e: FileNotFoundException) {
            // Also thrown when a file is there but cannot be opened, which must not look like a new vault.
            if (file.baseFile.exists()) throw e
            null
        }

    override fun write(bytes: ByteArray) {
        val stream = file.startWrite()
        try {
            stream.write(bytes)
        } catch (e: IOException) {
            file.failWrite(stream)
            throw e
        }
        file.finishWrite(stream)
        // finishWrite only logs its failures, so check that the new contents are really there.
        if (!bytes.contentEquals(read())) throw IOException("The vault was not written")
    }

    override fun delete() {
        file.delete()
        if (file.baseFile.exists()) throw IOException("The vault was not deleted")
    }
}
