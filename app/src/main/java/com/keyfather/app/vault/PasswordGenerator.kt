package com.keyfather.app.vault

import java.security.SecureRandom

enum class CharacterType(
    val label: String,
    val characters: String,
) {
    LOWERCASE("Lowercase letters", "abcdefghijklmnopqrstuvwxyz"),
    UPPERCASE("Uppercase letters", "ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
    NUMBERS("Numbers", "0123456789"),
    SYMBOLS("Symbols", "!@#$%^&*-_=+?"),
}

/** What generated passwords look like. There is always at least one type. */
data class PasswordRules(
    val length: Int = 16,
    val types: Set<CharacterType> = CharacterType.entries.toSet(),
) {
    init {
        require(length in LENGTHS && types.isNotEmpty())
    }

    companion object {
        val LENGTHS = 8..32

        /** Reads stored values. Anything missing or not allowed gets the default. */
        fun fromStored(
            length: Int?,
            typeNames: Set<String>?,
        ): PasswordRules {
            val defaults = PasswordRules()
            val types = CharacterType.entries.filter { typeNames != null && it.name in typeNames }.toSet()
            return PasswordRules(
                length = length?.takeIf { it in LENGTHS } ?: defaults.length,
                types = types.ifEmpty { defaults.types },
            )
        }
    }
}

/** A random password with at least one character of each chosen type. */
fun generatePassword(
    rules: PasswordRules,
    random: SecureRandom = SecureRandom(),
): String {
    fun pick(from: String) = from[random.nextInt(from.length)]
    val all = rules.types.joinToString("") { it.characters }
    val required = rules.types.map { pick(it.characters) }
    val rest = List(rules.length - required.size) { pick(all) }
    // Shuffled so the required characters are not always at the start.
    return (required + rest).shuffled(random).joinToString("")
}
