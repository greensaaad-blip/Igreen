package app.igreen.core.progress

/** manuallyUnlocked on level N means the learner chose to move past N without passing it. */
data class LevelState(val number: Int, val longDialoguePassed: Boolean, val manuallyUnlocked: Boolean)

object Gate {
    const val TYPING_AFTER_FAILURES = 3

    fun isUnlocked(number: Int, states: List<LevelState>, skipBasics: Boolean): Boolean {
        if (number <= 1) return true
        if (number == 2 && skipBasics) return true
        val previous = states.firstOrNull { it.number == number - 1 } ?: return false
        return previous.longDialoguePassed || previous.manuallyUnlocked
    }

    fun offerTyping(failedAttempts: Int): Boolean = failedAttempts >= TYPING_AFTER_FAILURES
}
