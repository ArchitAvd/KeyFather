package com.keyfather.app.vault

/** What a saved login belongs to. */
sealed interface EntryTarget {
    /** The name shown in the list. */
    val name: String

    data class App(
        val label: String,
        /** The id in [AppCatalog], or null for an app the user named themselves. */
        val appId: String? = null,
    ) : EntryTarget {
        override val name: String get() = label
    }

    data class Website(
        val address: String,
    ) : EntryTarget {
        override val name: String
            get() =
                address
                    .substringAfter("://")
                    .removePrefix("www.")
                    .trimEnd('/')
    }
}

/** A saved login. In memory only while the vault is open; on disk it is always encrypted. */
data class Credential(
    val id: Long,
    val target: EntryTarget,
    val username: String,
    val password: String,
)

/** All the accounts saved for one app or website. */
data class EntryGroup(
    val key: String,
    val target: EntryTarget,
    val accounts: List<Credential>,
)

/**
 * Puts logins for the same app, or the same website, together. Names are compared without
 * case, and an app and a website are never merged. Groups keep the order they were first added.
 */
fun groupByTarget(entries: List<Credential>): List<EntryGroup> =
    entries
        .groupBy { entry ->
            val type = if (entry.target is EntryTarget.App) "app" else "website"
            "$type:${entry.target.name.lowercase()}"
        }.map { (key, accounts) ->
            // A name typed under "Other" still gets the logo if the same app was also picked from the list.
            val withLogo = accounts.firstOrNull { (it.target as? EntryTarget.App)?.appId != null }
            EntryGroup(key, (withLogo ?: accounts.first()).target, accounts)
        }

enum class SortOrder(
    val label: String,
) {
    DATE_ADDED("Date added"),
    NAME("A to Z"),
}

/** Expects [groups] in the order they were added, as [groupByTarget] returns them. */
fun sortGroups(
    groups: List<EntryGroup>,
    order: SortOrder,
): List<EntryGroup> =
    when (order) {
        SortOrder.DATE_ADDED -> groups
        SortOrder.NAME -> groups.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.target.name })
    }
