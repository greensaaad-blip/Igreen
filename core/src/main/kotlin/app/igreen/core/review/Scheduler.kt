package app.igreen.core.review

import kotlin.math.max
import kotlin.math.roundToInt

data class Card(
    val itemId: String,
    val ease: Double = 2.5,
    val intervalDays: Int = 0,
    val reps: Int = 0,
    val dueEpochDay: Long,
)

/** SM-2. quality: 0..5 */
object Scheduler {
    fun review(card: Card, quality: Int, todayEpochDay: Long): Card {
        val q = quality.coerceIn(0, 5)
        val ease = max(1.3, card.ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val (reps, interval) = if (q < 3) {
            0 to 1
        } else when (card.reps) {
            0 -> 1 to 1
            1 -> 2 to 6
            else -> (card.reps + 1) to (card.intervalDays * ease).roundToInt()
        }
        return card.copy(ease = ease, intervalDays = interval, reps = reps, dueEpochDay = todayEpochDay + interval)
    }
}
