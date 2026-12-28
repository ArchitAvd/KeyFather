package com.keyfather.app.vault

import com.keyfather.app.theme.brandColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCatalogTest {
    @Test
    fun idsAreUnique() {
        assertEquals(AppCatalog.apps.size, AppCatalog.apps.distinctBy { it.id }.size)
    }

    @Test
    fun appsAreSortedByName() {
        val names = AppCatalog.apps.map { it.label.lowercase() }
        assertEquals(names.sorted(), names)
    }

    @Test
    fun searchIgnoresCaseAndSpaces() {
        assertEquals(listOf("GitHub"), AppCatalog.search(" GITH ").map { it.label })
        assertTrue(AppCatalog.search("no such app").isEmpty())
    }

    @Test
    fun blankSearchShowsOnlyThePopularApps() {
        assertEquals(AppCatalog.popular, AppCatalog.search("  "))
        assertTrue(AppCatalog.popular.size in 10..15)
    }

    @Test
    fun searchReachesAppsOutsideThePopularOnes() {
        assertEquals(listOf("Zomato"), AppCatalog.search("zomato").map { it.label })
    }

    @Test
    fun unknownIdIsNotFound() {
        assertNull(AppCatalog.find("nope"))
        assertNull(AppCatalog.find(null))
    }

    @Test
    fun everyAppHasABrandColour() {
        assertEquals(emptyList<String>(), AppCatalog.apps.map { it.id }.filter { brandColors(it) == null })
    }

    @Test
    fun websitesBelongToKnownAppsAndOnlyOnce() {
        assertEquals(emptyList<String>(), websitesByAppId.keys.filter { AppCatalog.find(it) == null })
        val hosts = websitesByAppId.values.flatten()
        assertEquals(hosts.distinct(), hosts)
    }

    @Test
    fun savedWebsitesGetTheLogoOfTheirApp() {
        fun logoOf(address: String) = EntryTarget.Website(address).catalogApp()?.id
        assertEquals("amazon", logoOf("https://www.Amazon.com/login"))
        assertEquals("github", logoOf("gist.github.com"))
        assertEquals("gmail", logoOf("mail.google.com"))
        assertEquals("google", logoOf("accounts.google.com"))
        assertNull(logoOf("chase.com"))
    }

    @Test
    fun lookAlikeWebsitesGetNoLogo() {
        listOf("amazon.com.example.net", "myamazon.com", "com", "").forEach {
            assertNull(it, EntryTarget.Website(it).catalogApp())
        }
    }
}
