package app.igreen.core.match

import app.igreen.core.content.Turn

/**
 * The words the recognizer should listen for in a turn, one per line in upper case.
 * Only letters, spaces and apostrophes: the recognizer's word pieces have no digits or symbols.
 */
object Hotwords {
    fun of(turn: Turn): String =
        turn.keywords.flatten()
            .map { it.uppercase().replace(Regex("[^A-Z' ]"), " ").replace(Regex("\\s+"), " ").trim() }
            .filter { w -> w.any { it.isLetter() } }
            .distinct()
            .joinToString("\n")
}
