package app.igreen.core.placement

import app.igreen.core.match.Verdict
import app.igreen.core.match.Verdict.CLOSE
import app.igreen.core.match.Verdict.GOOD
import app.igreen.core.match.Verdict.WRONG
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PlacementTest {
    /** basics (first 4) all WRONG, then enough GOOD/CLOSE to reach [points] */
    private fun withPoints(points: Int, basics: List<Verdict> = List(4) { WRONG }): List<Verdict> {
        var left: Int = points - basics.map { if (it == GOOD) 2 else if (it == CLOSE) 1 else 0 }.sum()
        val rest = List(8) {
            when {
                left >= 2 -> { left -= 2; GOOD }
                left == 1 -> { left -= 1; CLOSE }
                else -> WRONG
            }
        }
        return basics + rest
    }

    @Test fun nine_points_is_supported() = assertEquals(Tier.SUPPORTED, Placement.evaluate(withPoints(9)).tier)
    @Test fun ten_points_is_standard() = assertEquals(Tier.STANDARD, Placement.evaluate(withPoints(10)).tier)
    @Test fun seventeen_points_is_standard() =
        assertEquals(Tier.STANDARD, Placement.evaluate(withPoints(17, List(4) { CLOSE })).tier)
    @Test fun eighteen_points_is_challenge() =
        assertEquals(Tier.CHALLENGE, Placement.evaluate(withPoints(18, List(4) { CLOSE })).tier)

    @Test fun skip_basics_only_when_first_four_good() {
        assertTrue(Placement.evaluate(withPoints(8, List(4) { GOOD })).skipBasics)
        assertFalse(Placement.evaluate(withPoints(23, listOf(GOOD, GOOD, GOOD, CLOSE))).skipBasics)
    }

    @Test fun tier_settings() {
        assertEquals(0.8f, Tier.SUPPORTED.speed)
        assertEquals(1.0f, Tier.CHALLENGE.speed)
        assertEquals(0, Tier.CHALLENGE.hintCount)
    }
}
