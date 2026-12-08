package app.igreen.core.progress

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GateTest {
    private fun s(n: Int, passed: Boolean = false, manual: Boolean = false) = LevelState(n, passed, manual)

    @Test fun level_one_always_open() = assertTrue(Gate.isUnlocked(1, emptyList(), skipBasics = false))

    @Test fun next_level_opens_after_long_dialogue() {
        assertFalse(Gate.isUnlocked(2, listOf(s(1)), skipBasics = false))
        assertTrue(Gate.isUnlocked(2, listOf(s(1, passed = true)), skipBasics = false))
    }

    @Test fun manual_unlock_opens_only_the_next_level() {
        val states = listOf(s(1, true), s(2, true), s(3, manual = true))
        assertTrue(Gate.isUnlocked(4, states, skipBasics = false))
        assertFalse(Gate.isUnlocked(5, states, skipBasics = false))
    }

    @Test fun skip_basics_opens_level_two_only() {
        assertTrue(Gate.isUnlocked(2, emptyList(), skipBasics = true))
        assertFalse(Gate.isUnlocked(3, emptyList(), skipBasics = true))
    }

    @Test fun typing_offered_from_third_failure() {
        assertFalse(Gate.offerTyping(2))
        assertTrue(Gate.offerTyping(3))
    }
}
