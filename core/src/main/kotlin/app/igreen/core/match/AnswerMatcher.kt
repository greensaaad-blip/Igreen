package app.igreen.core.match

import app.igreen.core.content.Turn

enum class Verdict { GOOD, CLOSE, WRONG, EMPTY }

data class MatchResult(val verdict: Verdict, val score: Double, val missingGroups: List<Int>)

object AnswerMatcher {
    fun match(heard: String, turn: Turn): MatchResult {
        val words = Normalizer.normalize(heard)
        if (words.isEmpty()) return MatchResult(Verdict.EMPTY, 0.0, turn.keywords.indices.toList())

        val missing = turn.keywords.indices.filter { g ->
            turn.keywords[g].none { syn -> containsSeq(words, Normalizer.normalize(syn)) }
        }
        val coverage = 1.0 - missing.size.toDouble() / turn.keywords.size
        val similarity = turn.accepted.maxOf { similarity(words, Normalizer.normalize(it)) }
        val score = 0.6 * coverage + 0.4 * similarity
        val verdict = when {
            missing.isEmpty() -> Verdict.GOOD
            score >= 0.5 -> Verdict.CLOSE
            else -> Verdict.WRONG
        }
        return MatchResult(verdict, score, missing)
    }

    private fun containsSeq(words: List<String>, seq: List<String>): Boolean {
        if (seq.isEmpty() || seq.size > words.size) return false
        return (0..words.size - seq.size).any { i -> seq.indices.all { words[i + it] == seq[it] } }
    }

    private fun similarity(a: List<String>, b: List<String>): Double {
        val max = maxOf(a.size, b.size)
        if (max == 0) return 1.0
        val d = Array(a.size + 1) { IntArray(b.size + 1) }
        for (i in 0..a.size) d[i][0] = i
        for (j in 0..b.size) d[0][j] = j
        for (i in 1..a.size) for (j in 1..b.size) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
        }
        return 1.0 - d[a.size][b.size].toDouble() / max
    }
}
