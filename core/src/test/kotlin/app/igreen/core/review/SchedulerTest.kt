package app.igreen.core.review

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.roundToInt

class SchedulerTest {
    private val today = 20_000L

    @Test fun good_answers_grow_interval_1_6_then_times_ease() {
        val c1 = Scheduler.review(Card("x", dueEpochDay = today), 5, today)
        assertEquals(1, c1.intervalDays)
        val c2 = Scheduler.review(c1, 5, today)
        assertEquals(6, c2.intervalDays)
        val c3 = Scheduler.review(c2, 5, today)
        assertEquals((6 * c3.ease).roundToInt(), c3.intervalDays)
    }

    @Test fun poor_answer_resets() {
        val strong = Card("x", ease = 2.5, intervalDays = 15, reps = 4, dueEpochDay = today)
        val c = Scheduler.review(strong, 2, today)
        assertEquals(0, c.reps)
        assertEquals(1, c.intervalDays)
    }

    @Test fun ease_never_below_1_3() {
        var c = Card("x", dueEpochDay = today)
        repeat(20) { c = Scheduler.review(c, 0, today) }
        assertTrue(c.ease >= 1.3)
    }

    @Test fun due_is_today_plus_interval() {
        val c = Scheduler.review(Card("x", dueEpochDay = today), 4, today)
        assertEquals(today + c.intervalDays, c.dueEpochDay)
    }
}
