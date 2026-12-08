package app.igreen.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory stand-in for the Room DAO (Robolectric jars are rate-limited on Maven Central). */
class FakeProgressDao : ProgressDao {
    private val placement = MutableStateFlow<PlacementRow?>(null)
    private val done = MutableStateFlow<Set<ItemDoneRow>>(emptySet())
    private val attempts = mutableMapOf<String, Int>()
    private val levels = MutableStateFlow<Map<Int, LevelRow>>(emptyMap())
    private val cards = mutableMapOf<String, CardRow>()

    override suspend fun putPlacement(r: PlacementRow) { placement.value = r }
    override fun placement(): Flow<PlacementRow?> = placement
    override suspend fun putDone(r: ItemDoneRow) { done.value = done.value + r }
    override fun done(levelId: String): Flow<List<String>> = done.map { s -> s.filter { it.levelId == levelId }.map { it.itemId } }
    override suspend fun failed(key: String): Int? = attempts[key]
    override suspend fun putAttempt(r: AttemptRow) { attempts[r.turnKey] = r.failed }
    override suspend fun clearAttempt(key: String) { attempts.remove(key) }
    override suspend fun level(n: Int): LevelRow? = levels.value[n]
    override suspend fun putLevel(r: LevelRow) { levels.value = levels.value + (r.number to r) }
    override fun levels(): Flow<List<LevelRow>> = levels.map { it.values.sortedBy { r -> r.number } }
    override suspend fun putCard(r: CardRow) { cards[r.itemId] = r }
    override suspend fun due(today: Long): List<CardRow> = cards.values.filter { it.dueEpochDay <= today }.sortedBy { it.dueEpochDay }
    override suspend fun card(id: String): CardRow? = cards[id]
}
