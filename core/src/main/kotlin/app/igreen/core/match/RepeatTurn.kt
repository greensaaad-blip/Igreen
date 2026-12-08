package app.igreen.core.match

import app.igreen.core.content.Turn

/** Builds a turn for "listen and repeat": every content word must be heard, small words may be dropped. */
object RepeatTurn {
    private val small = setOf(
        "a", "an", "the", "is", "am", "are", "was", "be", "to", "of", "in", "on", "at", "for", "and", "or",
        "it", "this", "that", "i", "we", "you", "me", "my", "our", "your", "do", "does", "can", "could",
        "will", "would", "please", "what", "how", "so", "with", "from", "us", "let", "have", "has",
    )

    fun of(english: String, arabic: String): Turn {
        val words = Normalizer.normalize(english)
        val content = words.filter { it !in small }.distinct()
        val keys = content.ifEmpty { listOf(words.maxByOrNull { it.length } ?: english) }
        return Turn(
            supplier = english,
            cueAr = arabic,
            accepted = listOf(english),
            keywords = keys.map { listOf(it) },
            hints = listOf(english),
        )
    }
}
