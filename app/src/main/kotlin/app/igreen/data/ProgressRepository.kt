package app.igreen.data

import app.igreen.core.match.Verdict
import app.igreen.core.placement.PlacementResult
import app.igreen.core.placement.Tier
import app.igreen.core.progress.LevelState
import app.igreen.core.review.Card
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressRepository(private val dao: ProgressDao) {
    constructor(db: IgreenDb) : this(db.progress())

    suspend fun savePlacement(r: PlacementResult) = dao.putPlacement(PlacementRow(tier = r.tier.name, skipBasics = r.skipBasics))
    fun placement(): Flow<PlacementResult?> =
        dao.placement().map { it?.let { r -> PlacementResult(Tier.valueOf(r.tier), r.skipBasics) } }

    suspend fun markItemDone(levelId: String, itemId: String) = dao.putDone(ItemDoneRow(levelId, itemId))
    fun doneItems(levelId: String): Flow<Set<String>> = dao.done(levelId).map { it.toSet() }

    /** Returns failed attempts so far for this turn. EMPTY counts as failed. */
    suspend fun recordAttempt(turnKey: String, verdict: Verdict): Int {
        val before = dao.failed(turnKey) ?: 0
        if (verdict == Verdict.GOOD) return before
        val now = before + 1
        dao.putAttempt(AttemptRow(turnKey, now))
        return now
    }

    suspend fun failedAttempts(turnKey: String): Int = dao.failed(turnKey) ?: 0

    suspend fun resetAttempts(turnKey: String) = dao.clearAttempt(turnKey)

    suspend fun passLongDialogue(level: Int) {
        val old = dao.level(level)
        dao.putLevel(LevelRow(level, longPassed = true, manual = old?.manual ?: false))
    }

    suspend fun manualUnlock(level: Int) {
        val old = dao.level(level)
        dao.putLevel(LevelRow(level, longPassed = old?.longPassed ?: false, manual = true))
    }

    fun levelStates(): Flow<List<LevelState>> =
        dao.levels().map { rows -> rows.map { LevelState(it.number, it.longPassed, it.manual) } }

    suspend fun upsertCard(c: Card) = dao.putCard(CardRow(c.itemId, c.ease, c.intervalDays, c.reps, c.dueEpochDay))
    suspend fun card(itemId: String): Card? = dao.card(itemId)?.toCard()
    suspend fun dueCards(today: Long): List<Card> = dao.due(today).map { it.toCard() }

    private fun CardRow.toCard() = Card(itemId, ease, intervalDays, reps, dueEpochDay)
}
