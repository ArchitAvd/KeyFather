package com.keyfather.app.autofill

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.LoginLink
import java.net.IDN

/** Who signed an app, as SHA-256 fingerprints. Unlike its name, no other app can copy this. */
data class AppSignature(
    val current: String,
    /** Includes earlier ones that Android has checked the app moved on from. */
    val accepted: Set<String> = setOf(current),
)

/** Where a login is about to be filled in. */
sealed interface FillTarget {
    /** A website whose address comes from a browser that is known to tell the truth. */
    data class Website(
        val host: String,
    ) : FillTarget

    data class App(
        val packageName: String,
        /** Null if it could not be read. The app can then not be recognised next time. */
        val signature: AppSignature?,
        /** The website the app says it shows. Any app can say anything here. */
        val claimedHost: String?,
    ) : FillTarget
}

/** The browsers in `res/raw/browsers.txt`, which has a package name and a certificate fingerprint on each line. */
class TrustedBrowsers(
    lines: Sequence<String>,
) {
    private val known = lines.map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun contains(
        packageName: String,
        signature: AppSignature?,
    ) = signature != null && signature.accepted.any { "$packageName $it" in known }
}

/** Null if nothing should be filled: on a browser's own fields, and on pages without encryption. */
fun fillTarget(
    packageName: String,
    signature: AppSignature?,
    site: WebSite?,
    browsers: TrustedBrowsers,
): FillTarget? {
    val host = site?.let { hostOf(it.host) }
    if (!browsers.contains(packageName, signature)) return FillTarget.App(packageName, signature, host)
    return if (host != null && site.scheme.equals("https", ignoreCase = true)) FillTarget.Website(host) else null
}

/** True if this login was saved for [target], or was used there before. */
fun Credential.matches(target: FillTarget): Boolean =
    when (target) {
        is FillTarget.Website -> {
            val saved = (this.target as? EntryTarget.Website)?.let { hostOf(it.address) }
            (saved != null && isSameSite(saved, target.host)) || LoginLink.Website(target.host) in links
        }

        is FillTarget.App -> {
            links.any {
                it is LoginLink.App &&
                    it.packageName == target.packageName &&
                    it.claimedHost == target.claimedHost &&
                    target.signature != null &&
                    it.certificate in target.signature.accepted
            }
        }
    }

/** What to remember so that a login matches [this] next time. Null if it cannot be recognised safely. */
fun FillTarget.toLink(): LoginLink? =
    when (this) {
        is FillTarget.Website -> LoginLink.Website(host)
        is FillTarget.App -> signature?.let { LoginLink.App(packageName, it.current, claimedHost) }
    }

/** True for the saved host itself and anything under it. Not the other way round, and not for look-alikes. */
private fun isSameSite(
    saved: String,
    host: String,
): Boolean = host == saved || ('.' in saved && !saved.isIpAddress() && host.endsWith(".$saved"))

private fun String.isIpAddress() = ':' in this || all { it.isDigit() || it == '.' }

/** The host in a typed address such as `https://www.example.com/login`, or null if there is none. */
fun hostOf(address: String): String? {
    val authority =
        address
            .trim()
            .substringAfter("://")
            .takeWhile { it !in "/?#\\" }
            .substringAfterLast('@')
    // An address like [::1] has colons of its own.
    val host = if (authority.startsWith("[")) authority.substringBefore("]") + "]" else authority.substringBefore(':')
    val ascii =
        try {
            IDN.toASCII(host).lowercase()
        } catch (_: IllegalArgumentException) {
            return null
        }
    return ascii
        .trimEnd('.')
        .removePrefix("www.")
        .takeIf { it.isNotEmpty() && it.none(Char::isWhitespace) }
}
