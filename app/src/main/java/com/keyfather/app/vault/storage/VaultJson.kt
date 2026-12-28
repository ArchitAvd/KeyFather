package com.keyfather.app.vault.storage

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.LoginLink
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

// Separate from the app's own types, so those can change without breaking saved files.

@Serializable
private data class StoredVault(
    val logins: List<StoredLogin>,
)

@Serializable
private data class StoredLogin(
    val id: Long,
    val kind: StoredKind,
    /** The app's label, or the website's address. */
    val target: String,
    val appId: String? = null,
    val username: String,
    val password: String,
    /** Not in files from before autofill. */
    val links: List<StoredLink> = emptyList(),
    /** Left out when empty. */
    val note: String = "",
    /** Only read, for [StoredKind.WIFI]. */
    val wifi: JsonElement? = null,
)

/** An app if it has a [packageName], otherwise a website. */
@Serializable
private data class StoredLink(
    val host: String? = null,
    val packageName: String? = null,
    val certificate: String? = null,
)

@Serializable
private enum class StoredKind {
    @SerialName("app")
    APP,

    @SerialName("website")
    WEBSITE,

    /** From a test version that could save Wi-Fi networks. They are skipped, so that the logins still open. */
    @SerialName("wifi")
    WIFI,
}

fun encodeLogins(logins: List<Credential>): ByteArray = Json.encodeToString(StoredVault(logins.map { it.toStored() })).encodeToByteArray()

fun decodeLogins(json: ByteArray): List<Credential> =
    try {
        Json.decodeFromString<StoredVault>(json.decodeToString()).logins.mapNotNull { it.toCredential() }
    } catch (_: IllegalArgumentException) {
        // The original error is dropped on purpose: its message can quote the logins.
        throw VaultDamagedException("Unreadable logins")
    }

private fun Credential.toStored(): StoredLogin {
    val links = links.map { it.toStored() }
    return when (val target = target) {
        is EntryTarget.App -> StoredLogin(id, StoredKind.APP, target.label, target.appId, username, password, links, note)
        is EntryTarget.Website -> StoredLogin(id, StoredKind.WEBSITE, target.address, null, username, password, links, note)
    }
}

private fun LoginLink.toStored() =
    when (this) {
        is LoginLink.App -> StoredLink(claimedHost, packageName, certificate)
        is LoginLink.Website -> StoredLink(host)
    }

private fun StoredLink.toLink(): LoginLink =
    if (packageName != null) {
        LoginLink.App(packageName, requireNotNull(certificate), host)
    } else {
        LoginLink.Website(requireNotNull(host))
    }

private fun StoredLogin.toCredential(): Credential? {
    val target =
        when (kind) {
            StoredKind.APP -> EntryTarget.App(target, appId)
            StoredKind.WEBSITE -> EntryTarget.Website(target)
            StoredKind.WIFI -> return null
        }
    return Credential(id, target, username, password, links.map { it.toLink() }, note)
}
