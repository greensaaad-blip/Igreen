package app.igreen.core.content

import app.igreen.core.match.AnswerMatcher
import app.igreen.core.match.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class ShippedContentTest {
    private val dir = File("../app/src/main/assets/content")
    private val arabic = Regex("[\\u0600-\\u06FF]")
    private val dashes = listOf("—", "–")

    private fun levels() = listOf("level1.json", "level2.json").map { ContentLoader.parseLevel(File(dir, it).readText()) }

    private fun checkTurn(t: Turn, where: String) {
        assertTrue(t.accepted.size >= 2, "$where needs 2 accepted answers")
        assertTrue(t.keywords.isNotEmpty(), "$where needs keywords")
        assertEquals(3, t.hints.size, "$where needs 3 hints")
        assertTrue(arabic.containsMatchIn(t.cueAr), "$where cueAr must be Arabic")
        t.accepted.forEach { a ->
            assertEquals(Verdict.GOOD, AnswerMatcher.match(a, t).verdict, "$where accepted '$a' must match itself")
        }
    }

    @Test fun levels_have_required_amounts() {
        levels().forEachIndexed { i, l ->
            assertEquals(i + 1, l.number)
            assertTrue(l.terms.size >= 20, "${l.id} terms ${l.terms.size}")
            assertTrue(l.phrases.size >= 30, "${l.id} phrases ${l.phrases.size}")
            assertTrue(l.dialogues.count { !it.long } >= 3, "${l.id} short dialogues")
            val long = l.dialogues.filter { it.long }
            assertTrue(long.size >= 1 && long.all { it.turns.size >= 8 }, "${l.id} long dialogue")
        }
    }

    @Test fun every_turn_is_answerable() {
        levels().forEach { l -> l.dialogues.forEach { d -> d.turns.forEachIndexed { i, t -> checkTurn(t, "${l.id}/${d.id}[$i]") } } }
    }

    @Test fun arabic_fields_are_arabic() {
        levels().forEach { l ->
            assertTrue(arabic.containsMatchIn(l.titleAr))
            l.terms.forEach { assertTrue(arabic.containsMatchIn(it.ar), it.id) }
            l.phrases.forEach { assertTrue(arabic.containsMatchIn(it.ar), it.id) }
            l.dialogues.forEach { assertTrue(arabic.containsMatchIn(it.titleAr), it.id) }
        }
    }

    @Test fun no_long_dashes_anywhere() {
        dir.listFiles()!!.forEach { f -> dashes.forEach { d -> assertTrue(d !in f.readText(), "${f.name} has $d") } }
    }

    @Test fun placement_has_twelve_answerable_items() {
        val items = ContentLoader.parsePlacement(File(dir, "placement.json").readText())
        assertEquals(12, items.size)
        items.forEach { checkTurn(it.turn, "placement/${it.id}") }
    }

    private fun turn(file: String, dialogue: String, index: Int) =
        ContentLoader.parseLevel(File(dir, file).readText()).dialogues.first { it.id == dialogue }.turns[index]

    @Test fun any_name_is_accepted_when_introducing_yourself() {
        assertEquals(Verdict.GOOD, AnswerMatcher.match("nice to meet you too my name is ahmed", turn("level1.json", "d1", 0)).verdict)
        assertEquals(Verdict.GOOD, AnswerMatcher.match("i'm ahmed the owner of the company", turn("level1.json", "d4", 1)).verdict)
        val b1 = ContentLoader.parsePlacement(File(dir, "placement.json").readText()).first { it.id == "b1" }.turn
        assertEquals(Verdict.GOOD, AnswerMatcher.match("my name is ahmed", b1).verdict)
    }

    @Test fun recognizer_spellings_are_accepted() {
        assertEquals(Verdict.GOOD, AnswerMatcher.match("thank you i'll message you on whats app", turn("level1.json", "d4", 7)).verdict)
        assertEquals(Verdict.GOOD, AnswerMatcher.match("is it an s c", turn("level2.json", "d1", 2)).verdict)
        assertEquals(Verdict.GOOD, AnswerMatcher.match("what's the concentration of it", turn("level2.json", "d4", 1)).verdict)
    }
}
