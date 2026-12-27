package com.keyfather.app.vault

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
}
