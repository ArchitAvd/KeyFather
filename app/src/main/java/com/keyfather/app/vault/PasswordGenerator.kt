package com.keyfather.app.vault

import java.security.SecureRandom

const val GENERATED_PASSWORD_LENGTH = 16

val PASSWORD_CHARACTER_SETS =
    listOf(
        "abcdefghijklmnopqrstuvwxyz",
        "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
        "0123456789",
        "!@#$%^&*-_=+?",
    )

/** A random password with at least one character from each set. */
fun generatePassword(random: SecureRandom = SecureRandom()): String {
    fun pick(from: String) = from[random.nextInt(from.length)]
    val all = PASSWORD_CHARACTER_SETS.joinToString("")
    val required = PASSWORD_CHARACTER_SETS.map(::pick)
    val rest = List(GENERATED_PASSWORD_LENGTH - required.size) { pick(all) }
    // Shuffled so the required characters are not always at the start.
    return (required + rest).shuffled(random).joinToString("")
}
