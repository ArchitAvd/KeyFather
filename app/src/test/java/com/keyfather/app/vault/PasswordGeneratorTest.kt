package com.keyfather.app.vault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordGeneratorTest {
    /** Every combination of types, except none. */
    private val typeChoices =
        (1 until (1 shl CharacterType.entries.size)).map { bits ->
            CharacterType.entries.filter { bits and (1 shl it.ordinal) != 0 }.toSet()
        }

    @Test
    fun followsEveryLengthAndChoiceOfTypes() {
        for (length in PasswordRules.LENGTHS) {
            for (types in typeChoices) {
                val password = generatePassword(PasswordRules(length, types))
                assertEquals(length, password.length)
                assertEquals(types, CharacterType.entries.filter { type -> password.any { it in type.characters } }.toSet())
                assertTrue(password.all { char -> types.any { char in it.characters } })
            }
        }
    }

    @Test
    fun differsEachTime() {
        assertNotEquals(generatePassword(PasswordRules()), generatePassword(PasswordRules()))
    }

    @Test
    fun storedRulesThatAreNotAllowedGetTheDefault() {
        val defaults = PasswordRules(16, CharacterType.entries.toSet())
        assertEquals(defaults, PasswordRules.fromStored(null, null))
        assertEquals(defaults, PasswordRules.fromStored(7, emptySet()))
        assertEquals(defaults, PasswordRules.fromStored(33, setOf("EMOJI")))
        assertEquals(
            PasswordRules(20, setOf(CharacterType.NUMBERS)),
            PasswordRules.fromStored(20, setOf("NUMBERS", "EMOJI")),
        )
    }
}
