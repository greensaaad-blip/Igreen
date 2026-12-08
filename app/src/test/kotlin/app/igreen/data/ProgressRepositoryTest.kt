package app.igreen.data

import app.igreen.core.match.Verdict
import app.igreen.core.review.Card
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressRepositoryTest {
    private val db = FakeProgressDao()

    @Test fun done_items_survive_a_new_repository() = runTest {
        ProgressRepository(db).markItemDone("basics", "p01")
        assertTrue(ProgressRepository(db).doneItems("basics").first().contains("p01"))
    }

    @Test fun failed_attempts_count_and_reset() = runTest {
        val repo = ProgressRepository(db)
        repo.recordAttempt("basics/d1/0", Verdict.WRONG)
        repo.recordAttempt("basics/d1/0", Verdict.EMPTY)
        assertEquals(3, repo.recordAttempt("basics/d1/0", Verdict.WRONG))
        repo.resetAttempts("basics/d1/0")
        assertEquals(0, repo.recordAttempt("basics/d1/0", Verdict.GOOD))
    }

    @Test fun failed_attempts_can_be_read_back() = runTest {
        val repo = ProgressRepository(db)
        repo.recordAttempt("k", Verdict.WRONG)
        repo.recordAttempt("k", Verdict.WRONG)
        assertEquals(2, ProgressRepository(db).failedAttempts("k"))
        assertEquals(0, repo.failedAttempts("other"))
    }

    @Test fun due_cards_only_up_to_today() = runTest {
        val repo = ProgressRepository(db)
        repo.upsertCard(Card("a", dueEpochDay = 10))
        repo.upsertCard(Card("b", dueEpochDay = 11))
        assertEquals(listOf("a"), repo.dueCards(10).map { it.itemId })
    }

    @Test fun level_states_reflect_pass_and_manual_unlock() = runTest {
        val repo = ProgressRepository(db)
        repo.passLongDialogue(1)
        repo.manualUnlock(2)
        val states = repo.levelStates().first().associateBy { it.number }
        assertTrue(states.getValue(1).longDialoguePassed)
        assertTrue(states.getValue(2).manuallyUnlocked)
    }
}
