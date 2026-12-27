package com.keyfather.app.vault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordGeneratorTest {
    @Test
    fun hasTheExpectedLengthAndEveryKindOfCharacter() {
        repeat(200) {
            val password = generatePassword()
            assertEquals(GENERATED_PASSWORD_LENGTH, password.length)
            assertTrue(PASSWORD_CHARACTER_SETS.all { set -> password.any { it in set } })
        }
    }

    @Test
    fun differsEachTime() {
        assertNotEquals(generatePassword(), generatePassword())
    }
}
