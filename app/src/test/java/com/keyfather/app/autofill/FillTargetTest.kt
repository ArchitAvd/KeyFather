package com.keyfather.app.autofill

import com.keyfather.app.vault.Credential
import com.keyfather.app.vault.EntryTarget
import com.keyfather.app.vault.LoginLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FillTargetTest {
    private val signature = AppSignature("aa")
    private val browsers = TrustedBrowsers(sequenceOf("com.browser aa", ""))

    private fun saved(
        address: String,
        vararg links: LoginLink,
    ) = Credential(0, EntryTarget.Website(address), "alex", "secret", links.toList())

    private fun matches(
        address: String,
        host: String,
    ) = saved(address).matches(FillTarget.Website(host))

    @Test
    fun websitesMatchTheirOwnHostAndWhatIsUnderIt() {
        assertTrue(matches("github.com", "github.com"))
        assertTrue(matches("https://www.GitHub.com/login?a=b", "github.com"))
        assertTrue(matches("https://user@github.com:443/", "gist.github.com"))
    }

    @Test
    fun lookAlikesDoNotMatch() {
        listOf("evil-github.com", "github.com.evil.com", "github.co", "evilgithub.com", "com").forEach {
            assertFalse(it, matches("github.com", it))
        }
        // A login for one part of a site is not offered on the whole of it.
        assertFalse(matches("gist.github.com", "github.com"))
        assertFalse(matches("com", "github.com"))
        assertFalse(matches("", "github.com"))
        assertFalse(matches("0.0.1", "127.0.0.1"))
        assertFalse(matches("https://github.com\\@evil.com", "evil.com"))
    }

    @Test
    fun lettersFromOtherAlphabetsAreNotConfused() {
        // The first letter is Cyrillic.
        assertFalse(matches("apple.com", hostOf("\u0430pple.com")!!))
        assertTrue(matches("bücher.example", "xn--bcher-kva.example"))
    }

    @Test
    fun onlyKnownBrowsersAreBelievedAboutTheAddress() {
        val site = WebSite("https", "www.github.com")
        assertEquals(FillTarget.Website("github.com"), fillTarget("com.browser", signature, site, browsers))
        val impostor = AppSignature("bb")
        assertEquals(
            FillTarget.App("com.browser", impostor, "github.com"),
            fillTarget("com.browser", impostor, site, browsers),
        )
        assertEquals(FillTarget.App("com.app", signature, "github.com"), fillTarget("com.app", signature, site, browsers))
        assertFalse(saved("github.com").matches(FillTarget.App("com.app", signature, "github.com")))
    }

    @Test
    fun browsersGetNothingWithoutEncryptionOrAPage() {
        assertNull(fillTarget("com.browser", signature, WebSite("http", "github.com"), browsers))
        assertNull(fillTarget("com.browser", signature, WebSite(null, "github.com"), browsers))
        assertNull(fillTarget("com.browser", signature, null, browsers))
    }

    @Test
    fun anAppIsRememberedBySignatureAndPage() {
        val target = FillTarget.App("com.app", signature, "github.com")
        val login = saved("example.com", target.toLink()!!)
        assertTrue(login.matches(target))
        assertFalse(login.matches(target.copy(signature = AppSignature("bb"))))
        assertFalse(login.matches(target.copy(signature = null)))
        assertFalse(login.matches(target.copy(packageName = "com.other")))
        assertFalse(login.matches(target.copy(claimedHost = "evil.com")))
        assertFalse(login.matches(target.copy(claimedHost = null)))
        // The app has a new certificate, and Android checked that it comes from the same maker.
        assertTrue(login.matches(target.copy(signature = AppSignature("cc", setOf("aa", "cc")))))
    }

    @Test
    fun anAppThatCannotBeRecognisedIsNotRemembered() {
        assertNull(FillTarget.App("com.app", null, null).toLink())
    }

    @Test
    fun aWebsiteChosenByHandIsRemembered() {
        val target = FillTarget.Website("accounts.example.net")
        assertFalse(saved("example.com").matches(target))
        assertTrue(saved("example.com", target.toLink()!!).matches(target))
    }

    @Test
    fun theBrowserListIsComplete() {
        // Unit tests run from the app module's folder.
        val lines = File("src/main/res/raw/browsers.txt").readLines()
        assertTrue(lines.size > 50)
        lines.forEach { assertTrue(it, Regex("""[\w.]+ [0-9a-f]{64}""").matches(it)) }
        listOf("com.android.chrome", "org.mozilla.firefox", "com.sec.android.app.sbrowser").forEach { browser ->
            assertTrue(browser, lines.any { it.startsWith("$browser ") })
        }
        // These are on Google's list too, but show pages for others rather than being browsers.
        assertTrue(lines.none { it.startsWith("com.google.android.gms ") })
    }
}
