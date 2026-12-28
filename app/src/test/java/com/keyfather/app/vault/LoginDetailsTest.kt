package com.keyfather.app.vault

import org.junit.Assert.assertEquals
import org.junit.Test

class LoginDetailsTest {
    private val login = Credential(0, EntryTarget.Website("https://www.shrine.com/login"), "alex", "secret", note = "private")

    @Test
    fun sharingSendsTheLoginWithoutItsNote() {
        assertEquals("shrine.com/login\nAccount ID: alex\nPassword: secret", shareText(login))
        assertEquals("shrine.com/login\nPassword: secret", shareText(login.copy(username = "")))
    }

    @Test
    fun websitesAreTheSavedOneAndThoseWhereItWasUsed() {
        val links = listOf(LoginLink.Website("m.shrine.com"), LoginLink.Website("shrine.com"), LoginLink.App("com.app", "aa"))
        val group = groupByTarget(listOf(login.copy(links = links), login.copy(id = 1))).single()
        assertEquals(listOf("shrine.com", "m.shrine.com"), websitesOf(group))
    }
}
