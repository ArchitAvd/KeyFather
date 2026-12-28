package com.keyfather.app.backup

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.keyfather.app.vault.storage.MAX_BACKUP_BYTES
import java.io.IOException

/** A file the user chose outside the app. All of these can be slow, for example for a file in the cloud. */
interface BackupDocument {
    fun read(): ByteArray

    /** Leaves no half-written file behind if it fails. */
    fun write(bytes: ByteArray)

    /** Removes the empty file that Android makes before anything is written. */
    fun deleteIfEmpty()
}

class UriBackupDocument(
    context: Context,
    private val uri: Uri,
) : BackupDocument {
    private val resolver = context.applicationContext.contentResolver

    override fun read(): ByteArray =
        storage {
            // One byte more than allowed, so that a file that is too big is noticed.
            resolver.openInputStream(uri)?.use { it.readNBytes(MAX_BACKUP_BYTES + 1) }
        }

    override fun write(bytes: ByteArray) {
        var opened = false
        try {
            storage {
                resolver.openOutputStream(uri, "wt")?.use {
                    opened = true
                    it.write(bytes)
                }
            }
        } catch (e: IOException) {
            // Until it was opened, the file can still be an older backup the user chose to replace.
            if (opened) delete() else deleteIfEmpty()
            throw e
        }
    }

    override fun deleteIfEmpty() {
        val empty =
            try {
                storage { resolver.openInputStream(uri)?.use { it.read() == -1 } }
            } catch (_: IOException) {
                false
            }
        if (empty) delete()
    }

    private fun delete() {
        try {
            storage { DocumentsContract.deleteDocument(resolver, uri) }
        } catch (_: IOException) {
            // Nothing more can be done, and the failed export is already reported.
        }
    }

    /** The app behind the file can fail in its own ways. They all mean that the file could not be used. */
    private fun <T : Any> storage(action: () -> T?): T =
        try {
            action() ?: throw IOException("The file could not be opened")
        } catch (e: RuntimeException) {
            throw IOException(e)
        }
}
