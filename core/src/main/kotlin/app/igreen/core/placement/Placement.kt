package app.igreen.core.placement

import app.igreen.core.content.Turn
import app.igreen.core.match.Verdict
import kotlinx.serialization.Serializable

/** hintCount: how many hints to show, counted from the weakest (end of the list). */
enum class Tier(val speed: Float, val hintCount: Int) {
    SUPPORTED(0.8f, Int.MAX_VALUE),
    STANDARD(0.9f, 1),
    CHALLENGE(1.0f, 0);

    fun visibleHints(hints: List<String>): List<String> = hints.takeLast(minOf(hintCount, hints.size))
}

/** kind: "listen" | "speak" | "meaning" */
@Serializable
data class PlacementItem(val id: String, val kind: String, val turn: Turn)

data class PlacementResult(val tier: Tier, val skipBasics: Boolean)

object Placement {
    const val BASICS = 4

    fun evaluate(results: List<Verdict>): PlacementResult {
        val points = results.sumOf { points(it) }
        val tier = when {
            points < 10 -> Tier.SUPPORTED
            points < 18 -> Tier.STANDARD
            else -> Tier.CHALLENGE
        }
        val skip = results.size >= BASICS && results.take(BASICS).all { it == Verdict.GOOD }
        return PlacementResult(tier, skip)
    }

    private fun points(v: Verdict) = when (v) {
        Verdict.GOOD -> 2
        Verdict.CLOSE -> 1
        else -> 0
    }
}
